package teams.commands.team;

import teams.*;
import teams.commands.presets.TeamSubCommand;
import org.bukkit.command.CommandSender;

import java.util.List;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import teams.message.ReferencedFormatMessage;

public class HomeCommand extends TeamSubCommand {

	@Override
	public CommandResponse onCommand(TeamPlayer player, String label, String[] args, Team team) {

		String name = args.length > 0 ? args[0] : null;
		Location target;

		if (name == null || name.equalsIgnoreCase("home")) {
			target = team.getTeamHome();
			if (target == null && name == null && !team.getHomes().get().isEmpty()) {
				return new CommandResponse(new ReferencedFormatMessage("home.choose", String.join(", ", team.getHomeNames())));
			}
		} else {
			Warp home = team.getHome(name);
			if (home == null) {
				return new CommandResponse(new ReferencedFormatMessage("home.unknown", name, String.join(", ", team.getHomeNames())));
			}
			target = home.getLocation();
		}

		if (target != null) {
			try {
				new PlayerTeleport(player.getPlayer().getPlayer(), target, "home.success");
			} catch (Exception e) {
				e.printStackTrace();
				return new CommandResponse("home.world");
			}
			return new CommandResponse(true);
		}

		return new CommandResponse("home.noHome");
	}

	@Override
	public String getCommand() {
		return "home";
	}

	@Override
	public int getMinimumArguments() {
		return 0;
	}

	@Override
	public String getNode() {
		return "home";
	}

	@Override
	public String getHelp() {
		return "Teleports you to your team's home";
	}

	@Override
	public String getArguments() {
		return "[name]";
	}

	@Override
	public int getMaximumArguments() {
		return 1;
	}

	@Override
	public void onTabComplete(List<String> options, CommandSender sender, String label, String[] args) {
		if (args.length == 1 && sender instanceof Player) {
			Team team = Team.getTeam((Player) sender);
			if (team != null) {
				options.addAll(team.getHomeNames());
			}
		}
	}

	@Override
	public PlayerRank getDefaultRank() {
		return PlayerRank.DEFAULT;
	}

}
