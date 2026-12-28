package me.phantomx.fjetpack.two.reloaded.fjetpack2reloaded.infrastructure.hook;

import jakarta.inject.Singleton;
import me.phantomx.fjetpack.two.reloaded.fjetpack2reloaded.application.port.BukkitListener;
import org.bukkit.Bukkit;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;

@Singleton
public class SuperiorSkyblockMenuInjector implements BukkitListener {


    private static final String ICON = "FEATHER";
    private static final String NAME = "&e&l[&bFJetpack2&6Reloaded&e&l]&r";
    private static final String DESC = "&7Allow using jetpacks on your island.";

    private final Plugin plugin;
    private final String key;

    public SuperiorSkyblockMenuInjector(Plugin plugin) {
        this.plugin = plugin;
        this.key = SuperiorSkyblock.FLAG_PRIVILEGE.toLowerCase(Locale.ROOT);
    }

    public boolean inject() {
        boolean settings = edit("settings.yml", "settings", this::writeSetting);
        boolean permissions = edit("permissions.yml", "permissions", this::writePermission);
        return settings || permissions;
    }

    @EventHandler
    public void onServerLoad(ServerLoadEvent event) {
        if (Bukkit.getPluginManager().isPluginEnabled("SuperiorSkyblock2") && inject()) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "is admin reload");
        }
    }

    private interface Writer {
        void write(YamlConfiguration yml, String path);
    }

    private boolean edit(String fileName, String root, Writer writer) {
        File file = new File(plugin.getDataFolder().getParentFile(),
                "SuperiorSkyblock2/menus/" + fileName);
        if (!file.isFile()) return false;

        YamlConfiguration yml = new YamlConfiguration();
        try {
            yml.load(file);
            String path = root + "." + key;
            if (!yml.isConfigurationSection(root) || yml.contains(path)) return false;

            Files.copy(file.toPath(), new File(file.getPath() + ".bak").toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
            yml.set(path + ".display-menu", true);
            writer.write(yml, path);
            yml.save(file);
            return true;
        } catch (IOException | InvalidConfigurationException e) {
            plugin.getLogger().log(Level.WARNING, "Error can't change " + fileName, e);
            return false;
        }
    }

    private void writeSetting(YamlConfiguration yml, String path) {
        item(yml, path + ".settings-enabled", DESC, "&7Currently &aENABLED&7.");
        item(yml, path + ".settings-disabled", DESC, "&7Currently &cDISABLED&7.");
        sound(yml, path + ".sound", "ENTITY_EXPERIENCE_ORB_PICKUP");
    }

    private void writePermission(YamlConfiguration yml, String path) {
        item(yml, path + ".permission-enabled", DESC, "&7Currently &aENABLED&7.");
        item(yml, path + ".permission-disabled", DESC, "&7Currently &cDISABLED&7.");
        item(yml, path + ".role-permission", DESC, "&7Role: &e{}&7.", "", "{0}");
        sound(yml, path + ".has-access.sound", "ENTITY_EXPERIENCE_ORB_PICKUP");
        sound(yml, path + ".no-access.sound", "BLOCK_ANVIL_PLACE");
    }

    private void item(YamlConfiguration yml, String path, String... lore) {
        yml.set(path + ".type", ICON);
        yml.set(path + ".name", NAME);
        yml.set(path + ".lore", List.of(lore));
    }

    private void sound(YamlConfiguration yml, String path, String type) {
        yml.set(path + ".type", type);
        yml.set(path + ".volume", 0.2);
        yml.set(path + ".pitch", 0.2);
    }

}
