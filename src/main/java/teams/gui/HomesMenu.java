package teams.gui;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import teams.Team;
import teams.Warp;

/**
 * The homes of the team (the first home is called "home")
 */
public class HomesMenu extends PagedMenu<String> {

	private final Team team;

	public HomesMenu(Player player, Team team) {
		super(player);
		this.team = team;
	}

	@Override
	protected String title() {
		return Theme.main() + "Team homes";
	}

	@Override
	protected List<String> items() {
		return team.getHomeNames();
	}

	private Location locationOf(String name) {
		if (name.equalsIgnoreCase("home")) {
			return team.getTeamHome();
		}
		Warp home = team.getHome(name);
		return home == null ? null : home.getLocation();
	}

	@Override
	protected ItemStack render(String name, int index) {
		Location l = locationOf(name);
		String where = l == null || l.getWorld() == null ? "Unknown place"
				: l.getWorld().getName() + " " + l.getBlockX() + " " + l.getBlockY() + " " + l.getBlockZ();
		return new ItemBuilder(Material.RED_BED)
				.name(Theme.main() + name)
				.lore(Theme.light() + where)
				.click("Left click", "Teleport")
				.click("Right click", "Delete (admins)").build();
	}

	@Override
	protected void onItemClick(String name, InventoryClickEvent event) {
		if (event.getClick() == ClickType.RIGHT) {
			new ConfirmMenu(player, "Delete home " + name + "?", "team delhome " + name,
					() -> new HomesMenu(player, team)).open();
		} else {
			runAndClose("team home " + name);
		}
	}

	@Override
	protected Menu previous() {
		return new MainMenu(player);
	}

	@Override
	protected void buildExtra() {
		int max = team.getMaxHomes();
		set(47, new ItemBuilder(Material.LIME_CONCRETE).name(Theme.good() + "New home here")
						.lore(Theme.light() + team.getHomeCount() + "/" + (max == -1 ? "\u221E" : String.valueOf(max)) + " used").build(),
				e -> GuiManager.getInstance().prompt(player, "the name of the new home",
						name -> runAndClose("team sethome " + name),
						() -> new HomesMenu(player, team).open()));
	}
}
