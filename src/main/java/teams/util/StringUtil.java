package teams.util;

import teams.Main;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class StringUtil {
	private StringUtil() {
	}

	public static final String[] EMPTY_STRING_ARRAY = new String[0];

	public static @NotNull String setPlaceholders(Player player, String text) {
		if (text == null || text.isEmpty()) {
			return "";
		}

		if (player == null || !Main.placeholderAPI) {
			return text;
		}

		return PlaceholderAPI.setPlaceholders((OfflinePlayer) player, text);
	}


	public static @NotNull String setPlaceholders(OfflinePlayer player, String text, Object... replacements) {
		if (text == null || text.isEmpty()) {
			return "";
		}

		if (player != null && Main.placeholderAPI) {
			text = PlaceholderAPI.setPlaceholders(player, text);
		}

		if (replacements.length != 0) {
			text = setPlaceholders(text, replacements);
		}

		return text;
	}

	/**
	 * Replaces indexed placeholders in the provided text with the corresponding replacement values.
	 * <p>
	 * Each placeholder in the text should follow the format {n}, where {@code n} is the zero-based index
	 * of the replacement value to insert. For example, "Hello, {0}!" with {@code "world"} as the first
	 * replacement will result in {@code "Hello, world!"}.
	 * <p>
	 * If the {@code text} is {@code null} or empty, an empty string is returned. If no replacements are provided,
	 * the original text is returned unmodified.
	 * <p>
	 * {@code null} values in the replacement array are treated as empty strings.
	 *
	 * @param text         the text containing indexed placeholders like {0}, {1}, etc.
	 * @param replacements the values to insert into the placeholders
	 * @return a new string with all placeholders replaced by their corresponding values
	 */
	public static @NotNull String setPlaceholders(String text, Object... replacements) {
		if (text == null || text.isEmpty()) {
			return "";
		}

		if (replacements == null || replacements.length == 0) {
			return text;
		}

		// Single pass: replacement values are never re-scanned, so a value that itself contains
		// "{0}" (e.g. a team description) can neither loop forever nor inject other placeholders.
		int length = text.length();
		StringBuilder formatted = new StringBuilder(length + 16);
		int i = 0;
		while (i < length) {
			char c = text.charAt(i);
			if (c == '{') {
				int close = text.indexOf('}', i + 1);
				if (close > i + 1 && close - i <= 10) {
					int index = parseIndex(text, i + 1, close);
					if (index >= 0 && index < replacements.length) {
						Object value = replacements[index];
						if (value != null) {
							formatted.append(value);
						}
						i = close + 1;
						continue;
					}
				}
			}
			formatted.append(c);
			i++;
		}
		return formatted.toString();
	}

	private static int parseIndex(String text, int from, int to) {
		int result = 0;
		for (int j = from; j < to; j++) {
			char d = text.charAt(j);
			if (d < '0' || d > '9') {
				return -1;
			}
			result = result * 10 + (d - '0');
		}
		return result;
	}

}
