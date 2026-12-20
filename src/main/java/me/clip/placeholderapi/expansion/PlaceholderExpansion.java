package me.clip.placeholderapi.expansion;

import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * COMPILE-ONLY stand-in for PlaceholderAPI's class of the same name, so the plugin builds
 * without downloading PlaceholderAPI. It is NOT put in the jar (see maven-jar-plugin in pom.xml);
 * on the server the real class comes from the PlaceholderAPI plugin.
 * The method signatures must stay the same as the real ones.
 */
public abstract class PlaceholderExpansion {

	public abstract @NotNull String getIdentifier();

	public abstract @NotNull String getAuthor();

	public abstract @NotNull String getVersion();

	public boolean persist() {
		return false;
	}

	public @Nullable String onRequest(OfflinePlayer player, @NotNull String params) {
		return null;
	}

	public boolean register() {
		return false;
	}

	public boolean unregister() {
		return false;
	}
}
