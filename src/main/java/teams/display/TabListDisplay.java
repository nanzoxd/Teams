package teams.display;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;

import net.kyori.adventure.text.Component;
import teams.Main;
import teams.Team;
import teams.text.Formatter;
import teams.util.SmallCaps;

/**
 * The team tag in the tab list: [Niga] mrnanzo. Works without the TAB plugin.
 * The grouping (one team together, the owner on top) comes from the scoreboard teams, see Team#createBoardTeam.
 * Turn it off with display.tab.enabled, grouping with display.tab.group.
 */
public final class TabListDisplay implements Listener {

	private final Map<UUID, String> last = new HashMap<>();
	private BukkitTask task;

	public void enable() {
		Bukkit.getPluginManager().registerEvents(this, Main.plugin);
		task = Bukkit.getScheduler().runTaskTimer(Main.plugin, this::refreshAll, 20L, 20L);
		refreshAll();
	}

	public void disable() {
		HandlerList.unregisterAll(this);
		if (task != null) {
			task.cancel();
		}
		for (Player player : Bukkit.getOnlinePlayers()) {
			player.playerListName(null);
		}
		last.clear();
	}

	@EventHandler
	public void onJoin(PlayerJoinEvent event) {
		// one tick later, the team of the player is set up by then
		Bukkit.getScheduler().runTask(Main.plugin, () -> refresh(event.getPlayer()));
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent event) {
		last.remove(event.getPlayer().getUniqueId());
	}

	private void refreshAll() {
		for (Player player : Bukkit.getOnlinePlayers()) {
			refresh(player);
		}
	}

	private void refresh(Player player) {
		FileConfiguration c = Main.plugin.getConfig();
		Team team = Team.getTeam(player);
		String key;
		boolean prefixed = Main.plugin.teamManagement != null
				&& Main.plugin.teamManagement.getType() != teams.events.MCTeamManagement.BelowNameType.FALSE;
		if (!c.getBoolean("display.tab.enabled", true) || team == null || prefixed) {
			key = "";
		} else {
			boolean name = "name".equalsIgnoreCase(c.getString("display.tab.show", "tag"));
			boolean suffix = "suffix".equalsIgnoreCase(c.getString("display.tab.position", "suffix"));
			// display.tab.colors: one colour or a gradient chosen by the admin for every team, "team" = the team's own colour
			String fixed = Team.fixedColors(c.getString("display.tab.colors", "#ACACAC:#E7E7E7:#ACACAC"));
			String shown;
			if (fixed != null) {
				shown = name ? Team.paint(fixed, SmallCaps.apply(team.getName())) : team.getStyledHeadTag(fixed);
			} else {
				shown = team.getTagAmpersandHex() + (name ? SmallCaps.apply(team.getName()) : team.getHeadTag());
			}
			String tag = c.getString("display.tab.format", "<white>[</white>{tag}<white>]</white>")
					.replace("{tag}", shown);
			key = (suffix ? "s" : "p") + tag;
		}

		if (key.equals(last.get(player.getUniqueId()))) {
			return;
		}
		last.put(player.getUniqueId(), key);

		if (key.isEmpty()) {
			player.playerListName(null);
			return;
		}
		Component tag = Formatter.absolute().process(key.substring(1));
		Component line = key.charAt(0) == 's'
				? Component.empty().append(player.name()).append(Component.space()).append(tag)
				: Component.empty().append(tag).append(Component.space()).append(player.name());
		player.playerListName(line);
	}
}
