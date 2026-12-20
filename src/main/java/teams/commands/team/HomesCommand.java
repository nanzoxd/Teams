package teams.commands.team;

import java.util.List;

import org.bukkit.command.CommandSender;

import teams.CommandResponse;
import teams.PlayerRank;
import teams.Team;
import teams.TeamPlayer;
import teams.commands.presets.TeamSubCommand;
import teams.message.ReferencedFormatMessage;

/**
 * /team homes: the list of the team homes, like /team warps
 */
public class HomesCommand extends TeamSubCommand {

	@Override
	public CommandResponse onCommand(TeamPlayer player, String label, String[] args, Team team) {
		List<String> names = team.getHomeNames();
		if (names.isEmpty()) {
			return new CommandResponse("homes.none");
		}
		int max = team.getMaxHomes();
		return new CommandResponse(new ReferencedFormatMessage("homes.syntax", String.join(", ", names),
				team.getHomeCount() + "/" + (max == -1 ? "\u221E" : String.valueOf(max))));
	}

	@Override
	public String getCommand() {
		return "homes";
	}

	@Override
	public String getNode() {
		return "homes";
	}

	@Override
	public String getHelp() {
		return "View a list of your teams homes";
	}

	@Override
	public String getArguments() {
		return "";
	}

	@Override
	public int getMinimumArguments() {
		return 0;
	}

	@Override
	public int getMaximumArguments() {
		return 0;
	}

	@Override
	public void onTabComplete(List<String> options, CommandSender sender, String label, String[] args) {
	}

	@Override
	public PlayerRank getDefaultRank() {
		return PlayerRank.DEFAULT;
	}

}
