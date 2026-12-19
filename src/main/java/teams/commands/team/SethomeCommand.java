package teams.commands.team;

import teams.CommandResponse;
import teams.PlayerRank;
import teams.Team;
import teams.TeamPlayer;
import teams.Warp;
import teams.message.ReferencedFormatMessage;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import teams.commands.presets.TeamSubCommand;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.Objects;

public class SethomeCommand extends TeamSubCommand {

	@Override
	public CommandResponse onCommand(TeamPlayer player, String label, String[] args, Team team) {

		Location location = Objects.requireNonNull(player.getPlayer().getPlayer()).getLocation();
		String name = args.length > 0 ? args[0] : "home";

		// the first home, no name needed
		if (name.equalsIgnoreCase("home")) {
			if (team.getTeamHome() == null && team.isHomeLimitReached()) {
				return new CommandResponse(new ReferencedFormatMessage("sethome.max", team.getMaxHomes()));
			}
			team.setTeamHome(location);
			return new CommandResponse(true, "sethome.success");
		}

		for (char c : name.toCharArray()) {
			if (!Character.isLetterOrDigit(c)) {
				return new CommandResponse("sethome.char");
			}
		}

		// moving a home that already exists never counts against the limit
		if (team.getHome(name) != null) {
			team.delHome(name);
		} else if (team.isHomeLimitReached()) {
			return new CommandResponse(new ReferencedFormatMessage("sethome.max", team.getMaxHomes()));
		}
		team.addHome(new Warp(name, location, ""));

		int max = team.getMaxHomes();
		return new CommandResponse(true, new ReferencedFormatMessage("sethome.named", name,
				team.getHomeCount() + "/" + (max == -1 ? "\u221E" : String.valueOf(max))));

	}

	@Override
	public String getCommand() {
		return "sethome";
	}

	@Override
	public int getMinimumArguments() {
		return 0;
	}

	@Override
	public String getNode() {
		return "sethome";
	}

	@Override
	public String getHelp() {
		return "Sets your team's home, or a named home if your team has more than one";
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
		if (args.length == 1) {
			options.add("[name]");
			if (sender instanceof Player) {
				Team team = Team.getTeam((Player) sender);
				if (team != null) {
					options.addAll(team.getHomeNames());
				}
			}
		}
	}

	@Override
	public PlayerRank getDefaultRank() {
		return PlayerRank.ADMIN;
	}

	@Override
	protected boolean runAsync(String[] args) {
		return false;
	}

}
