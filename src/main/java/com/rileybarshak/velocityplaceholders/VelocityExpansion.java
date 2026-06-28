package com.rileybarshak.velocityplaceholders;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VelocityExpansion extends PlaceholderExpansion {

    private final VelocityPlaceholdersPlugin plugin;

    public VelocityExpansion(VelocityPlaceholdersPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "velocity";
    }

    @Override
    public @NotNull String getAuthor() {
        return "com/rileybarshak/velocityplaceholders";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onPlaceholderRequest(Player player, @NotNull String params) {
        if (params.equalsIgnoreCase("total")) {
            return String.valueOf(plugin.getTotalPlayers());
        }

        if (params.endsWith("_players")) {
            String server = params.substring(0, params.length() - "_players".length());
            return String.valueOf(plugin.getPlayerCount(server));
        }

        return String.valueOf(plugin.getPlayerCount(params));
    }
}