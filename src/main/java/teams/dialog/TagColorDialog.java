package teams.dialog;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import teams.Main;
import teams.Team;
import teams.TeamColor;
import teams.message.MessageManager;

/**
 * Pick the colour of the team tag shown in the tab list (display.tab.colors) or under the player name
 * (belowname.color), the same way /team color picks a team colour: one button per colour, written in that colour.
 * The colour is used for every team. "Team colours" lets every team use its own tag colour again.
 */
public final class TagColorDialog {

	static final String TAB = "display.tab.colors";
	private static final String GREY_GRADIENT = "#ACACAC:#E7E7E7:#ACACAC";

	private TagColorDialog() {
	}

	public static void open(Player player, String path) {
		try {
			boolean tab = TAB.equals(path);
			String current = Team.fixedColors(Main.plugin.getConfig().getString(path, "team"));
			List<ActionButton> buttons = new ArrayList<>();

			buttons.add(Ui.button(Ui.c((current == null ? Ui.on() + "§l" + Ui.TICK + "§r " : "") + Ui.text() + "Team colours"),
					Ui.c(Ui.label() + "Every team uses its own tag colour"), Ui.BUTTON, (p, v) -> choose(p, path, "team")));
			if (tab) {
				buttons.add(Ui.button(Ui.c((GREY_GRADIENT.equals(current) ? Ui.on() + "§l" + Ui.TICK + "§r " : "") + "§x§A§C§A§C§A§CGrey §x§E§7§E§7§E§7gradient"),
						Ui.c(Ui.label() + GREY_GRADIENT), Ui.BUTTON, (p, v) -> choose(p, path, GREY_GRADIENT)));
			}
			for (TeamColor color : TeamColor.values()) {
				String name = color.toLegacy() + color.getDisplayName();
				boolean on = color.getHexWithHash().equalsIgnoreCase(current);
				Component label = Ui.c(on ? Ui.on() + "§l" + Ui.TICK + "§r " + name : name);
				Component tip = Ui.lines(
						Ui.c(name),
						Ui.c(Ui.label() + color.getHexWithHash()),
						Ui.c(Ui.text() + "Click to use this colour for every team"));
				buttons.add(Ui.button(label, tip, Ui.BUTTON, (p, v) -> choose(p, path, color.getHexWithHash())));
			}
			buttons.add(Ui.button(Ui.back("Back"), null, Ui.BUTTON, (p, v) -> ConfigDialog.open(p)));
			buttons.add(Ui.button(Ui.close(), null, Ui.BUTTON, (p, v) -> p.closeInventory()));

			String title = tab ? "Tablist tag colour" : "Below name tag colour";
			String now = current == null ? "Team colours" : current;
			List<DialogBody> body = List.of(DialogBody.plainMessage(
					Ui.header(null, Ui.text() + "Now: " + now, "Pick a colour for " + title.toLowerCase()), 300));
			Dialog dialog = Dialog.create(b -> b.empty()
					.base(DialogBase.builder(Ui.title(title)).body(body).build())
					.type(DialogType.multiAction(buttons, null, 2)));
			player.showDialog(dialog);
		} catch (Throwable e) {
			Main.plugin.getLogger().warning("Could not open the tag colour dialog: " + e);
		}
	}

	/** A colour button was clicked (main thread): check the permission again, then write it to config.yml */
	private static void choose(Player player, String path, String value) {
		try {
			if (!player.hasPermission("teams.admin")) {
				MessageManager.sendMessage(player, "noPerm");
				player.closeInventory();
				return;
			}
			Main.plugin.getConfig().set(path, value);
			Main.plugin.saveConfig();
			if (Main.plugin.getTeamCommand() != null) {
				Main.plugin.getTeamCommand().refreshLive();
			}
			open(player, path);
		} catch (Throwable e) {
			Main.plugin.getLogger().warning("Could not change the tag colour: " + e);
		}
	}
}
