package teams.commands.teama;

import teams.CommandResponse;
import teams.Main;
import teams.Team;
import teams.commands.SubCommand;
import teams.message.MessageManager;
import teams.message.ReferencedFormatMessage;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import java.util.List;

public class VersionTeama extends SubCommand {

	private final String command;

	public VersionTeama(String command) {
		this.command = command;
	}

	@Override
	public CommandResponse onCommand(CommandSender sender, String label, String[] args) {
		MessageManager.sendMessage(sender, "admin.versionstorage", Team.getTeamManager().getClass().getName());
		MessageManager.sendMessage(sender, "admin.versionversion", Main.plugin.getServer().getVersion());
		MessageManager.sendMessage(sender, "admin.versionlanguage", MessageManager.getLanguage());
		MessageManager.sendMessage(sender, "admin.versiononline", Boolean.toString(Bukkit.getOnlineMode()));
		MessageManager.sendMessage(sender, "admin.versionplayers", Integer.toString(Bukkit.getOnlinePlayers().size()));
		MessageManager.sendMessage(sender, "admin.versionplugins", getPluginIntegrations());
		MessageManager.sendMessage(sender, "admin.versionconflicts", getConflictingPlugins());
		return new CommandResponse(true,
				new ReferencedFormatMessage("admin.version", Main.plugin.getDescription().getVersion()));


	}

	@Override
	public String getCommand() {
		return command;
	}

	@Override
	public String getNode() {
		return "admin.version";
	}

	@Override
	public String getHelp() {
		return "Check the plugin version";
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

	private String getPluginIntegrations() {
		return "-";
	}

	private String getConflictingPlugins() {
		String plugins = "";

		if (Bukkit.getPluginManager().isPluginEnabled("Geyser-Spigot")) {
			plugins = plugins + "Geyser-Spigot ";
		}

		if (plugins.isEmpty()) {
			return MessageManager.getMessage("admin.versionnoconflicts");
		}

		return plugins;
	}

}
