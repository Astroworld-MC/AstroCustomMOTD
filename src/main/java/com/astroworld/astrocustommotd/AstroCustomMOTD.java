package com.astroworld.astrocustommotd;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerListPingEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AstroCustomMOTD - Custom server list MOTD with random rotation.
 * Supports hex colors, & color codes, placeholders, and maintenance mode.
 */
public class AstroCustomMOTD extends JavaPlugin implements Listener {

    /** Pattern for matching hex color codes like &#RRGGBB */
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");

    private final Random random = new Random();

    // Config values
    private List<String> motdList;
    private String maintenanceMotd;
    private boolean maintenanceEnabled;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadConfigValues();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("AstroCustomMOTD enabled! Loaded " + motdList.size() + " MOTDs.");
    }

    @Override
    public void onDisable() {
        getLogger().info("AstroCustomMOTD disabled.");
    }

    /**
     * Load configuration values from config.yml.
     */
    private void loadConfigValues() {
        reloadConfig();
        motdList = getConfig().getStringList("motds");
        maintenanceMotd = getConfig().getString("maintenance-motd",
                "&c&lMAINTENANCE\n&7Server is under maintenance.");
        maintenanceEnabled = getConfig().getBoolean("maintenance-enabled", false);

        // Ensure at least one MOTD exists
        if (motdList.isEmpty()) {
            motdList = new ArrayList<>();
            motdList.add("&aWelcome to &bAstroworld!\n&7An economy survival server.");
        }
    }

    /**
     * Handle server list ping - set MOTD with random selection or maintenance mode.
     */
    @EventHandler
    public void onServerListPing(ServerListPingEvent event) {
        String motd;

        if (maintenanceEnabled) {
            motd = maintenanceMotd;
        } else {
            // Pick a random MOTD from the list
            motd = motdList.get(random.nextInt(motdList.size()));
        }

        // Apply placeholders
        motd = applyPlaceholders(motd, event);

        // Apply color codes (hex first, then & codes)
        motd = colorize(motd);

        event.setMotd(motd);
    }

    /**
     * Replace placeholders in the MOTD string.
     */
    private String applyPlaceholders(String motd, ServerListPingEvent event) {
        motd = motd.replace("%online%", String.valueOf(Bukkit.getOnlinePlayers().size()));
        motd = motd.replace("%max%", String.valueOf(event.getMaxPlayers()));
        return motd;
    }

    /**
     * Convert hex color codes (&#RRGGBB) and & color codes to Minecraft formatting.
     */
    private String colorize(String message) {
        // Process hex colors first (&#RRGGBB -> ChatColor)
        Matcher matcher = HEX_PATTERN.matcher(message);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String hex = matcher.group(1);
            StringBuilder replacement = new StringBuilder("§x");
            for (char c : hex.toCharArray()) {
                replacement.append("§").append(c);
            }
            matcher.appendReplacement(sb, replacement.toString());
        }
        matcher.appendTail(sb);

        // Then process standard & color codes
        return ChatColor.translateAlternateColorCodes('&', sb.toString());
    }

    // ---- Commands ----

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("motd")) {
            return false;
        }

        if (args.length == 0) {
            sender.sendMessage(ChatColor.YELLOW + "Usage: /motd reload | /motd maintenance");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                if (!sender.hasPermission("astromotd.reload")) {
                    sender.sendMessage(ChatColor.RED + "No permission.");
                    return true;
                }
                loadConfigValues();
                sender.sendMessage(ChatColor.GREEN + "AstroCustomMOTD reloaded! Loaded "
                        + motdList.size() + " MOTDs.");
            }
            case "maintenance" -> {
                if (!sender.hasPermission("astromotd.maintenance")) {
                    sender.sendMessage(ChatColor.RED + "No permission.");
                    return true;
                }
                maintenanceEnabled = !maintenanceEnabled;
                getConfig().set("maintenance-enabled", maintenanceEnabled);
                saveConfig();
                String status = maintenanceEnabled ? ChatColor.RED + "ENABLED" : ChatColor.GREEN + "DISABLED";
                sender.sendMessage(ChatColor.YELLOW + "Maintenance mode: " + status);
            }
            default -> sender.sendMessage(ChatColor.YELLOW + "Usage: /motd reload | /motd maintenance");
        }
        return true;
    }
}
