package teams.commands.team;

import teams.CommandResponse;
import teams.PlayerRank;
import teams.Team;
import teams.TeamPlayer;
import teams.commands.presets.TeamSubCommand;
import org.bukkit.command.CommandSender;

import java.util.List;
import org.bukkit.entity.Player;
import teams.message.ReferencedFormatMessage;

public class DelhomeCommand extends TeamSubCommand {

	@Override
	public CommandResponse onCommand(TeamPlayer player, String label, String[] args, Team team) {

		String name = args.length > 0 ? args[0] : "home";

		if (!name.equalsIgnoreCase("home")) {
			if (team.getHome(name) == null) {
				return new CommandResponse(new ReferencedFormatMessage("home.unknown", name, String.join(", ", team.getHomeNames())));
			}
			team.delHome(name);
			return new CommandResponse(true, new ReferencedFormatMessage("delhome.named", name));
		}

		if (team.getTeamHome() == null) {
			return new CommandResponse("delhome.noHome");
		}

		team.deleteTeamHome();

		return new CommandResponse(true, "delhome.success");
	}

	@Override
	public String getCommand() {
		return "delhome";
	}

	@Override
	public String getNode() {
		return "delhome";
	}

	@Override
	public String getHelp() {
		return "Delete your team's home, or a named home";
	}

	@Override
	public String getArguments() {
		return "[name]";
	}

	@Override
	public int getMinimumArguments() {
		return 0;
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
		return PlayerRank.ADMIN;
	}

	@Override
	protected boolean runAsync(String[] args) {
		return false;
	}

}
