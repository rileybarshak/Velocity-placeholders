package com.rileybarshak.velocityplaceholders;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.jetbrains.annotations.NotNull;

import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class VelocityPlaceholdersPlugin extends JavaPlugin implements PluginMessageListener {

    private final Map<String, Integer> playerCounts = new ConcurrentHashMap<>();
    private List<String> servers;
    private int totalPlayers = 0;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        servers = getConfig().getStringList("servers");

        Bukkit.getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
        Bukkit.getMessenger().registerIncomingPluginChannel(this, "BungeeCord", this);

        new VelocityExpansion(this).register();

        int intervalSeconds = getConfig().getInt("update-interval-seconds", 2);
        long intervalTicks = intervalSeconds * 20L;

        Bukkit.getScheduler().runTaskTimer(this, this::requestAllCounts, 20L, intervalTicks);

        getLogger().info("Velocity-placeholders enabled.");
    }

    @Override
    public void onDisable() {
        Bukkit.getMessenger().unregisterOutgoingPluginChannel(this);
        Bukkit.getMessenger().unregisterIncomingPluginChannel(this);
    }

    public int getPlayerCount(String server) {
        return playerCounts.getOrDefault(server.toLowerCase(Locale.ROOT), 0);
    }

    public int getTotalPlayers() {
        return totalPlayers;
    }

    private void requestAllCounts() {
        Optional<? extends Player> optionalPlayer = Bukkit.getOnlinePlayers().stream().findFirst();

        if (optionalPlayer.isEmpty()) {
            return;
        }

        Player player = optionalPlayer.get();

        requestPlayerCount(player, "ALL");

        for (String server : servers) {
            requestPlayerCount(player, server);
        }
    }

    private void requestPlayerCount(Player player, String server) {
        try {
            ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(byteStream);

            out.writeUTF("PlayerCount");
            out.writeUTF(server);

            player.sendPluginMessage(this, "BungeeCord", byteStream.toByteArray());
        } catch (IOException exception) {
            getLogger().warning("Failed to request player count for " + server);
            exception.printStackTrace();
        }
    }

    @Override
    public void onPluginMessageReceived(
            @NotNull String channel,
            @NotNull Player player,
            byte @NotNull [] message
    ) {
        if (!channel.equals("BungeeCord")) {
            return;
        }

        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(message));

            String subChannel = in.readUTF();

            if (!subChannel.equals("PlayerCount")) {
                return;
            }

            String server = in.readUTF();
            int count = in.readInt();

            if (server.equalsIgnoreCase("ALL")) {
                totalPlayers = count;
            } else {
                playerCounts.put(server.toLowerCase(Locale.ROOT), count);
            }

        } catch (IOException exception) {
            getLogger().warning("Failed to read Velocity player count response.");
            exception.printStackTrace();
        }
    }
}