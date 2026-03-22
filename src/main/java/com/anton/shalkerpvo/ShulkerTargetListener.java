package com.anton.shalkerpvo;

import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Phantom;
import org.bukkit.entity.Shulker;
import org.bukkit.entity.ShulkerBullet;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.entity.EntityTeleportEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ShulkerTargetListener implements Listener {

    private final ShalkerPVO plugin;
    private static final double BULLET_SPEED = 0.8;
    private static final int LAUNCH_TICKS = 10;
    private static final double LAUNCH_SPEED = 0.6;
    private final Map<UUID, Integer> bulletAge = new HashMap<>();

    public ShulkerTargetListener(ShalkerPVO plugin) {
        this.plugin = plugin;
        startPhantomTargetingTask();
        startBulletBoostTask();
    }

    @EventHandler
    public void onEntityTarget(EntityTargetLivingEntityEvent event) {
        if (!(event.getEntity() instanceof Shulker shulker)) return;
        if (!shulker.getScoreboardTags().contains("pvo_shulker")) return;

        if (!(event.getTarget() instanceof Phantom)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof ShulkerBullet bullet)) return;
        if (!(bullet.getShooter() instanceof Shulker shulker)) return;
        if (!shulker.getScoreboardTags().contains("pvo_shulker")) return;

        Phantom nearest = findNearestPhantom(shulker);
        if (nearest == null) {
            event.setCancelled(true);
            return;
        }

        bullet.setTarget(null);
        bullet.setVelocity(new Vector(0, LAUNCH_SPEED, 0));
        bulletAge.put(bullet.getUniqueId(), 0);
    }

    @EventHandler
    public void onEntityTeleport(EntityTeleportEvent event) {
        if (!(event.getEntity() instanceof Shulker shulker)) return;
        if (!shulker.getScoreboardTags().contains("pvo_shulker")) return;

        event.setCancelled(true);
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof Shulker shulker)) return;
        if (!shulker.getScoreboardTags().contains("pvo_shulker")) return;

        event.getDrops().clear();
        event.setDroppedExp(0);
    }

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof ShulkerBullet bullet)) return;
        if (!(bullet.getShooter() instanceof Shulker shulker)) return;
        if (!shulker.getScoreboardTags().contains("pvo_shulker")) return;

        if (!(event.getEntity() instanceof Phantom)) {
            event.setCancelled(true);
            return;
        }

        spawnRedFirework(event.getEntity().getLocation());
    }

    private void spawnRedFirework(Location location) {
        Firework firework = (Firework) location.getWorld().spawnEntity(location, EntityType.FIREWORK_ROCKET);
        FireworkMeta meta = firework.getFireworkMeta();

        FireworkEffect effect = FireworkEffect.builder()
                .withColor(Color.RED)
                .with(FireworkEffect.Type.BALL_LARGE)
                .withFlicker()
                .build();

        meta.addEffect(effect);
        meta.setPower(0);
        firework.setFireworkMeta(meta);
        firework.setSilent(true);
        firework.detonate();
    }

    private void startBulletBoostTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (var world : plugin.getServer().getWorlds()) {
                    for (ShulkerBullet bullet : world.getEntitiesByClass(ShulkerBullet.class)) {
                        if (!(bullet.getShooter() instanceof Shulker shulker)) continue;
                        if (!shulker.getScoreboardTags().contains("pvo_shulker")) continue;

                        bullet.setSilent(true);
                        UUID id = bullet.getUniqueId();
                        int age = bulletAge.getOrDefault(id, LAUNCH_TICKS);

                        if (age < LAUNCH_TICKS) {
                            bullet.setTarget(null);
                            bullet.setVelocity(new Vector(0, LAUNCH_SPEED, 0));
                            bulletAge.put(id, age + 1);
                            continue;
                        }

                        bulletAge.remove(id);

                        if (!(bullet.getTarget() instanceof Phantom)) {
                            Phantom nearest = findNearestPhantom(shulker);
                            if (nearest != null) {
                                bullet.setTarget(nearest);
                            } else {
                                bullet.remove();
                                continue;
                            }
                        }

                        Entity target = bullet.getTarget();
                        Vector dir = target.getLocation().toVector()
                                .subtract(bullet.getLocation().toVector());
                        if (dir.lengthSquared() > 0.01) {
                            bullet.setVelocity(dir.normalize().multiply(BULLET_SPEED));
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    private void startPhantomTargetingTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (var world : plugin.getServer().getWorlds()) {
                    for (Shulker shulker : world.getEntitiesByClass(Shulker.class)) {
                        if (!shulker.getScoreboardTags().contains("pvo_shulker")) continue;
                        if (!shulker.isValid()) continue;

                        Phantom nearest = findNearestPhantom(shulker);
                        if (nearest != null) {
                            shulker.setTarget(nearest);

                            ShulkerBullet bullet = (ShulkerBullet) world.spawnEntity(
                                    shulker.getLocation().add(0, 1, 0), EntityType.SHULKER_BULLET);
                            bullet.setShooter(shulker);
                            bullet.setTarget(null);
                            bullet.setSilent(true);
                            bullet.setVelocity(new Vector(0, LAUNCH_SPEED, 0));
                            bulletAge.put(bullet.getUniqueId(), 0);
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }

    private Phantom findNearestPhantom(Entity origin) {
        Phantom nearest = null;
        double nearestDist = 96 * 96;
        for (Phantom phantom : origin.getWorld().getEntitiesByClass(Phantom.class)) {
            double dist = phantom.getLocation().distanceSquared(origin.getLocation());
            if (dist < nearestDist) {
                nearestDist = dist;
                nearest = phantom;
            }
        }
        return nearest;
    }
}
