package teams.events;

import teams.Main;
import teams.Team;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;

import java.util.Collection;

/**
 * This class is used to ensure that members of the same team cannot hit each other
 *
 * @author booksaw
 */
public class DamageManagement implements Listener {

	private final boolean disablePotions;
	private final boolean disableSelf;

	public DamageManagement() {
		disablePotions = Main.plugin.getConfig().getBoolean("combat.disablePotions");
		disableSelf = Main.plugin.getConfig().getBoolean("combat.playerDamageSelf");
	}

	/**
	 * This is used to cancel any events which would cause 2 players of the same team to damage each
	 * other
	 *
	 * @param e the damage event
	 */
	@EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
	public void onDamage(EntityDamageByEntityEvent e) {

		if (!(e.getEntity() instanceof Player)) {
			return;
		}
		Team temp = Team.getTeam((Player) e.getEntity());
		if (temp == null) {
			return;
		}
		Entity damager = e.getDamager();
		if (damager instanceof Player player) {
			if (isBlocked(player, temp)) {
				// they are on the same team
				e.setCancelled(true);
			}
		} else if (damager instanceof ThrownPotion potion) {
			if (disablePotions && potion.getShooter() instanceof Player source && isBlocked(source, temp)) {
				e.setCancelled(true);
			}
		} else if (damager instanceof Projectile projectile) {
			if (projectile.getShooter() instanceof Player source && isBlocked(source, temp)) {
				if (!(disableSelf && source == e.getEntity())) {
					e.setCancelled(true);
				}
			}
		} else if (damager instanceof TNTPrimed explosive) {
			if (explosive.getSource() instanceof Player source && isBlocked(source, temp)) {
				if (!(disableSelf && source == e.getEntity())) {
					e.setCancelled(true);
				}
			}
		}
	}

	/** @return true if source is on a team that may not damage the victim's team (no exceptions thrown for team-less players) */
	private static boolean isBlocked(Player source, Team victimTeam) {
		Team sourceTeam = Team.getTeam(source);
		return sourceTeam != null && !sourceTeam.canDamage(victimTeam, source);
	}

	/**
	 * This method is used to detect if a negative potion is being thrown at members of the same team
	 *
	 * @param e the potion splash event
	 */
	@EventHandler(ignoreCancelled = true)
	public void onPotion(PotionSplashEvent e) {
		if (!(e.getEntity().getShooter() instanceof Player) || !disablePotions) {
			return;
		}
		Player thrower = (Player) e.getEntity().getShooter();
		Team team = Team.getTeam(thrower);
		// thrower is not in team
		if (team == null) {
			return;
		}

		Collection<PotionEffect> effects = e.getPotion().getEffects();
		boolean cancel = false;
		for (PotionEffect effect : effects) {
			PotionEffectType type = effect.getType();
			if (type.equals(PotionEffectType.BAD_OMEN) || type.equals(PotionEffectType.BLINDNESS)
					|| type.equals(PotionEffectType.NAUSEA) || type.equals(PotionEffectType.INSTANT_DAMAGE)
					|| type.equals(PotionEffectType.HUNGER)
					|| type.equals(PotionEffectType.MINING_FATIGUE)
					|| type.equals(PotionEffectType.UNLUCK)
					|| type.equals(PotionEffectType.WEAKNESS)
					|| type.equals(PotionEffectType.POISON)) {
				cancel = true;
				break;
			}
		}

		if (cancel) {
			Collection<LivingEntity> affectedEntities = e.getAffectedEntities();
			for (LivingEntity entity : affectedEntities) {
				if (entity instanceof Player target) {
					Team targetTeam = Team.getTeam(target);
					if (targetTeam != null && !targetTeam.canDamage(team, thrower)) {
						if (disableSelf && entity == thrower) {
							continue;
						}
						e.setIntensity(entity, 0);
					}
				}
			}
		}
	}
}
