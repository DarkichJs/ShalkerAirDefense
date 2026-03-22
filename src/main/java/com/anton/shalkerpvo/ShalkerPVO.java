package com.anton.shalkerpvo;

import org.bukkit.plugin.java.JavaPlugin;

public class ShalkerPVO extends JavaPlugin {

    @Override
    public void onEnable() {
        ShulkerCommand cmd = new ShulkerCommand(this);
        getCommand("shalkerpvo").setExecutor(cmd);
        getCommand("shalkerpvo").setTabCompleter(cmd);
        getServer().getPluginManager().registerEvents(new ShulkerTargetListener(this), this);
        getLogger().info("ShalkerPVO enabled! Anti-phantom Shulkers ready.");
    }

    @Override
    public void onDisable() {
        getLogger().info("ShalkerPVO disabled.");
    }
}
