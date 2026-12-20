package teams;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import teams.commands.HelpCommand;
import teams.commands.ParentCommand;
import teams.commands.PermissionParentCommand;
import teams.commands.team.*;
import teams.commands.teama.*;
import teams.commands.teama.meta.MetaGetTeama;
import teams.commands.teama.meta.MetaRemoveTeama;
import teams.commands.teama.meta.MetaSetTeama;
import teams.commands.teama.score.AddScore;
import teams.commands.teama.score.RemoveScore;
import teams.commands.teama.score.SetScore;
import teams.cooldown.CooldownManager;
import teams.cost.CostManager;
import teams.customEvents.post.PostTeamsReloadEvent;
import teams.dialog.TeamConfigCommand;
import teams.events.*;
import teams.display.BelowNameDisplay;
import teams.display.TabListDisplay;
import teams.integrations.CelestCombatHook;
import teams.integrations.TeamsExpansion;
import teams.events.MCTeamManagement.BelowNameType;
import teams.gui.GuiManager;
import teams.message.BukkitAudiences;
import teams.message.MessageManager;
import teams.pull.PullCommand;
import teams.score.ScoreManagement;
import teams.settings.PlayerSettingsListener;
import teams.stats.TeamStatsListener;
import teams.team.level.LevelManager;
import teams.team.storage.StorageType;
import teams.team.storage.convert.Converter;
import teams.team.storage.storageManager.YamlStorageManager;
import teams.util.MessagesMigration;
import teams.util.ThemeMigration;

import java.io.File;
import java.util.Map;
import java.util.logging.Level;

/** Main class of the Teams plugin. */
public class Main extends JavaPlugin {

	public static Main plugin;

	public MCTeamManagement teamManagement;
	private BelowNameDisplay belowName;
	private TabListDisplay tabList;
	private TeamsExpansion placeholders;
	public ChatManagement chatManagement;

	@Getter private PermissionParentCommand teamCommand;
	@Getter private ParentCommand teamaCommand;
	@Getter private BooksawCommand teamBooksawCommand;
	@Getter private BukkitAudiences adventure;

	private ConfigManager configManager;
	private DamageManagement damageManagement;

	public boolean isAdventure() {
		return adventure != null;
	}

	@Override
	public @NotNull FileConfiguration getConfig() {
		return configManager.config;
	}

	// ───────────── lifecycle ─────────────

	@Override
	public void onLoad() {
		plugin = this;
		ThemeMigration.run(getDataFolder());
		configManager = new ConfigManager("config", true);
	}

	@Override
	public void onEnable() {
		try {
			adventure = BukkitAudiences.create(this);
		} catch (Exception e) {
			getLogger().severe("Failed to create BukkitAudiences: " + e.getMessage());
		}
		MessageManager.setupMessageSender(adventure);

		loadCustomConfigs();
		LevelManager.reload();
		setupStorage();
		ChatManagement.enable();

		setupCommands();
		setupListeners();
		setupPlaceholders();
	}

	/** %teams_name%, %teams_tag% ... when PlaceholderAPI is installed */
	private void setupPlaceholders() {
		if (placeholders != null) {
			placeholders.unregister();
			placeholders = null;
		}
		try {
			placeholders = TeamsExpansion.register(this);
		} catch (NoClassDefFoundError e) {
			// PlaceholderAPI is not installed
			placeholders = null;
		}
	}

	@Override
	public void onDisable() {
		for (Map.Entry<Player, Team> viewer : InventoryManagement.adminViewers.entrySet()) {
			viewer.getKey().closeInventory();
			viewer.getValue().saveEchest();
		}

		if (placeholders != null) {
			placeholders.unregister();
			placeholders = null;
		}
		if (belowName != null) {
			belowName.disable();
			belowName = null;
		}
		if (tabList != null) {
			tabList.disable();
			tabList = null;
		}
		if (teamManagement != null) {
			teamManagement.removeAll(false);
			teamManagement = null;
		}

		HandlerList.unregisterAll(this);
		Bukkit.getServer().getMessenger().unregisterIncomingPluginChannel(this);

		damageManagement = null;
		chatManagement = null;
		Team.disable();

		if (adventure != null) {
			adventure.close();
			adventure = null;
		}
		configManager = null;
	}

	public void reload() {
		getLogger().info("Reloading Teams...");
		onDisable();
		reloadConfig();
		configManager = new ConfigManager("config", true);
		onEnable();
		Bukkit.getPluginManager().callEvent(new PostTeamsReloadEvent());
		getLogger().info("Teams reloaded.");
	}

	// ───────────── configs and messages ─────────────

	public void loadCustomConfigs() {
		String language = getConfig().getString("language", "en");
		if (language.isEmpty() || language.equals("en")) {
			language = "messages";
		}

		try {
			if (!new File(getDataFolder(), language + ".yml").exists()) {
				saveResource(language + ".yml", false);
			}
		} catch (Exception e) {
			getLogger().warning("Could not load language '" + language + "', falling back to english");
			language = "messages";
			if (!new File(getDataFolder(), "messages.yml").exists()) {
				saveResource("messages.yml", false);
			}
		}

		if (language.equals("messages")) {
			MessagesMigration.run(new File(getDataFolder(), "messages.yml"));
		}
		MessageManager.addMessages(language);
		if (!language.equals("messages")) {
			MessageManager.addBackupMessages(new ConfigManager("messages", true).config);
		}

		if (getConfig().getBoolean("combat.disableCombat")) {
			if (damageManagement == null) {
				damageManagement = new DamageManagement();
				getServer().getPluginManager().registerEvents(damageManagement, this);
			}
		} else if (damageManagement != null) {
			getLogger().log(Level.WARNING, "Restart server for damage changes to apply");
		}

		HelpCommand.setupHelp();
	}

	// ───────────── commands ─────────────

	public void setupCommands() {
		TeamConfigCommand.register();
		PullCommand.register();

		teamCommand = new PermissionParentCommand(new CostManager("team"), new CooldownManager("team"), "team");
		teamCommand.addSubCommands(new CreateCommand(teamCommand), new LeaveCommand(), new DisbandCommand(),
				new InviteCommand(), new JoinCommand(), new NameCommand(), new OpenCommand(),
				new InfoCommand(teamCommand), new KickCommand(), new PromoteCommand(), new DemoteCommand(),
				new HomeCommand(), new SethomeCommand(), new BanCommand(), new UnbanCommand(),
				new ChatCommand(teamCommand), new ColorCommand(), new TopCommand(),
				new RankCommand(), new DelhomeCommand(), new AllyCommand(), new NeutralCommand(),
				new AllyChatCommand(teamCommand), new ListCommand(), new WarpCommand(), new SetWarpCommand(),
				new DelwarpCommand(), new WarpsCommand(), new HomesCommand(), new EchestCommand(), new RankupCommand(), new TagCommand(),
				new SettingsCommand());

		if (getConfig().getBoolean("combat.disableCombat")) {
			teamCommand.addSubCommand(new PvpCommand());
		}
		boolean singleOwner = getConfig().getBoolean("teams.singleOwner");
		if (singleOwner) {
			teamCommand.addSubCommand(new SetOwnerCommand());
		}
		teamBooksawCommand = new BooksawCommand("team", teamCommand, "teams.standard", "All commands for teams",
				getConfig().getStringList("command.team"));

		// admin commands
		teamaCommand = new ParentCommand("teamadmin");
		teamaCommand.addSubCommands(new ReloadTeama(), new ChatSpyTeama(), 
				new VersionTeama("version"), new VersionTeama("debug"), new HomeTeama(), new NameTeama(),
				new OpenTeama(), new InviteTeama(), new CreateTeama(), new JoinTeama(),
				new LeaveTeama(), new PromoteTeama(), new DemoteTeama(), new WarpTeama(), new SetwarpTeama(),
				new DelwarpTeama(), new PurgeTeama(), new DisbandTeama(), new ColorTeama(), new EchestTeama(),
				new SetrankTeama(teamaCommand), new TagTeama(), new TeleportTeama(teamaCommand), new AllyTeama(),
				new NeutralTeama(), new ImportmessagesTeama());

		if (singleOwner) {
			teamaCommand.addSubCommand(new SetOwnerTeama());
		}

		ParentCommand score = new ParentCommand("score");
		score.addSubCommands(new AddScore(), new SetScore(), new RemoveScore());
		teamaCommand.addSubCommand(score);

		ParentCommand meta = new ParentCommand("meta");
		meta.addSubCommands(new MetaSetTeama(), new MetaGetTeama(), new MetaRemoveTeama());
		teamaCommand.addSubCommand(meta);

		new BooksawCommand("teamadmin", teamaCommand, "teams.admin", "All admin commands for teams",
				getConfig().getStringList("command.teama"));
	}

	// ───────────── listeners ─────────────

	public void setupListeners() {
		// the line under the player name
		if (belowName != null) {
			belowName.disable();
			belowName = null;
		}
		boolean builtin = getConfig().getBoolean("belowname.builtin", true);
		if (builtin) {
			belowName = new BelowNameDisplay();
			belowName.enable();
		}

		// the team tag in the tab list
		if (tabList != null) {
			tabList.disable();
			tabList = null;
		}
		tabList = new TabListDisplay();
		tabList.enable();

		// vanilla scoreboard teams are only created when a setting needs them
		boolean tagInName = !builtin && getConfig().getBoolean("display.tab.enabled", false);
		BelowNameType type = tagInName
				? BelowNameType.getType(getConfig().getString("display.tab.position", "suffix"))
				: BelowNameType.FALSE;
		// grouping the tab list by team is done with scoreboard teams that have no prefix
		boolean groupTab = getConfig().getBoolean("display.tab.enabled", true)
				&& getConfig().getBoolean("display.tab.group", true);
		boolean needsScoreboardTeams = tagInName || groupTab
				|| !getConfig().getBoolean("teamOptions.collide", true)
				|| getConfig().getBoolean("teamOptions.privateDeath", false)
				|| getConfig().getBoolean("teamOptions.privateName", false)
				|| getConfig().getBoolean("teamOptions.canSeeFriendlyInvisibles", false);

		if (needsScoreboardTeams && teamManagement == null) {
			teamManagement = new MCTeamManagement(type);
			teamManagement.displayBelowNameForAll();
			getServer().getPluginManager().registerEvents(teamManagement, this);
		}

		var pm = getServer().getPluginManager();
		pm.registerEvents(chatManagement = new ChatManagement(), this);
		pm.registerEvents(new GuiManager(), this);
		pm.registerEvents(new ScoreManagement(), this);
		pm.registerEvents(new TeamStatsListener(), this);
		pm.registerEvents(new AllyManagement(), this);
		pm.registerEvents(new MessagesManagement(), this);
		pm.registerEvents(new PresenceManagement(), this);
		pm.registerEvents(new PlayerSettingsListener(), this);
		pm.registerEvents(new InventoryManagement(), this);
		pm.registerEvents(new RankupEvents(), this);
		CelestCombatHook.register();
	}

	// ───────────── storage ─────────────

	public void setupStorage() {
		File f = new File(getDataFolder(), YamlStorageManager.TEAMLISTSTORAGELOC + ".yml");
		if (!f.exists()) {
			saveResource("teams.yml", false);
		}

		StorageType from = StorageType.getStorageType(YamlConfiguration.loadConfiguration(f).getString("storageType", "FLATFILE"));
		StorageType to = StorageType.getStorageType(getConfig().getString("storageType", ""));

		if (from != to) {
			Converter converter = Converter.getConverter(from, to);
			if (converter == null) {
				getLogger().info("Cannot convert to " + to + ", continuing with " + from);
				to = from;
			} else {
				converter.convertStorage();
			}
		}

		Team.setupTeamManager(to);
		Team.getTeamManager().loadTeams();
	}
}
