package teams.integrations;

import java.util.Locale;

import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.FileConfiguration;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import teams.Main;
import teams.Team;
import teams.TeamPlayer;
import teams.stats.TeamStats;
import teams.util.SmallCaps;

/**
 * PlaceholderAPI expansion: %teams_name%, %teams_tag%, ...
 * Only loaded when PlaceholderAPI is installed (see {@link #register(Main)}).
 * <p>
 * Players without a team get the text from placeholders.noTeam ('-' by default),
 * numbers give 0 and yes/no placeholders give the words from placeholders.yes / placeholders.no.
 */
public final class TeamsExpansion extends PlaceholderExpansion {

	private final Main plugin;

	private TeamsExpansion(Main plugin) {
		this.plugin = plugin;
	}

	/** Registers the expansion when PlaceholderAPI is on the server. Safe to call when it is not. */
	public static TeamsExpansion register(Main plugin) {
		if (!plugin.getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
			return null;
		}
		TeamsExpansion expansion = new TeamsExpansion(plugin);
		expansion.register();
		return expansion;
	}

	@Override
	public @NotNull String getIdentifier() {
		return "teams";
	}

	@Override
	public @NotNull String getAuthor() {
		return String.join(", ", plugin.getPluginMeta().getAuthors());
	}

	@Override
	public @NotNull String getVersion() {
		return plugin.getPluginMeta().getVersion();
	}

	/** Stay registered when PlaceholderAPI reloads */
	@Override
	public boolean persist() {
		return true;
	}

	@Override
	public @Nullable String onRequest(@Nullable OfflinePlayer player, @NotNull String params) {
		if (player == null) {
			return "";
		}
		FileConfiguration c = plugin.getConfig();
		Team team = Team.getTeam(player);
		String key = params.toLowerCase(Locale.ROOT);

		if (key.equals("has_team")) {
			return yesNo(team != null);
		}
		if (team == null) {
			return switch (key) {
				case "members", "online_members", "max_members", "score", "position",
					 "allies", "homes", "warps", "kills", "deaths" -> "0";
				case "kdr" -> "0.00";
				case "open", "is_owner", "is_admin" -> yesNo(false);
				default -> c.getString("placeholders.noTeam", "-");
			};
		}

		return switch (key) {
			// the team
			case "name" -> team.getName();
			case "name_smallcaps" -> SmallCaps.apply(team.getName());
			// the tag, or the team name when the team has no tag
			case "tag" -> tagOrName(team);
			// the tag exactly as it was typed, empty when the team has none
			case "tag_raw" -> team.getOriginalTag();
			case "tag_smallcaps" -> team.getHeadTag();
			case "has_tag" -> yesNo(!team.getOriginalTag().isEmpty());
			case "description" -> team.getDescription() == null ? "" : team.getDescription();
			case "id" -> team.getID().toString();
			// colours: #RRGGBB, or &#RRGGBB for chat plugins
			case "colorhex" -> team.getColor().getHexWithHash();
			case "color" -> team.getColor().toLegacy();
			case "colorname" -> {
				String id = team.getColor().getId();
				yield id.substring(0, 1).toUpperCase(Locale.ROOT) + id.substring(1);
			}
			case "color_ampersand" -> team.getColor().toAmpersandHex();
			case "tag_color" -> team.getTagColorHex();
			case "tag_color_ampersand" -> team.getTagAmpersandHex();
			// what the config decides to show (display.chat.show, display.tab.show, belowname.show)
			case "display_chat" -> shown(team, c.getString("display.chat.show", "tag"));
			case "display_tab" -> shown(team, c.getString("display.tab.show", "tag"));
			case "display_belowname" -> shown(team, c.getString("belowname.show", "tag"));
			// [TAG] in the team colour, as shown under the player name (belowname.show decides name / tag)
			case "belowname" -> team.getColor().toLegacy() + "[" + SmallCaps.apply(shown(team, c.getString("belowname.show", "tag"))) + "]";
			// numbers
			case "members" -> String.valueOf(team.getMembers().size());
			case "online_members" -> String.valueOf(team.getOnlineMembers().size());
			case "max_members" -> String.valueOf(team.getTeamLimit());
			case "score" -> String.valueOf(team.getScore());
			case "position" -> String.valueOf(team.getTeamRank());
			case "allies" -> String.valueOf(team.getAllies().size());
			case "homes" -> String.valueOf(team.getHomeCount());
			case "warps" -> String.valueOf(team.getWarpCount());
			case "open" -> yesNo(team.isOpen());
			// stats
			case "kills" -> String.valueOf(TeamStats.getKills(team));
			case "deaths" -> String.valueOf(TeamStats.getDeaths(team));
			case "kdr" -> TeamStats.formatKdr(TeamStats.getKdr(team));
			case "playtime" -> TeamStats.formatDuration(TeamStats.getPlaytimeSeconds(team));
			// the player
			case "rank", "player_rank" -> rank(team, player);
			case "title", "player_title" -> {
				TeamPlayer tp = team.getTeamPlayer(player);
				yield tp == null || tp.getTitle() == null ? "" : tp.getTitle();
			}
			case "is_owner" -> yesNo("owner".equals(rank(team, player)));
			case "is_admin" -> yesNo("admin".equals(rank(team, player)) || "owner".equals(rank(team, player)));
			default -> null; // unknown placeholder, PlaceholderAPI leaves it as it is
		};
	}

	private static String tagOrName(Team team) {
		return team.getOriginalTag().isEmpty() ? team.getName() : team.getOriginalTag();
	}

	/** The team name or the tag, depending on a "name" / "tag" config value */
	private static String shown(Team team, String mode) {
		return "name".equalsIgnoreCase(mode == null ? "" : mode.trim()) ? team.getName() : tagOrName(team);
	}

	private static String rank(Team team, OfflinePlayer player) {
		TeamPlayer tp = team.getTeamPlayer(player);
		return tp == null || tp.getRank() == null ? "" : tp.getRank().name().toLowerCase(Locale.ROOT);
	}

	private String yesNo(boolean value) {
		FileConfiguration c = plugin.getConfig();
		return value ? c.getString("placeholders.yes", "yes") : c.getString("placeholders.no", "no");
	}
}
