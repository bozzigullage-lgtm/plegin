package oorg.example.timerlive;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public final class TimerLive extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);


    }

    @EventHandler
    private void Death(PlayerDeathEvent deathEvent) {
        Player player = deathEvent.getEntity().getPlayer();
        Location loc = deathEvent.getEntity().getLocation();

        int time = getConfig().getInt("spectator-time", 60);
        getServer().getScheduler().runTaskLater(this, () -> {
            player.spigot().respawn();
            player.setGameMode(GameMode.SPECTATOR);
            player.teleport(loc);

            new BukkitRunnable() {
                int seconds = time;

                @Override
                public void run() {
                    if (!player.isOnline()) {
                        cancel();
                        return;
                    }
                    if (seconds > 0) {
                        player.sendActionBar("§cВозродишься через:" + seconds + " секунд");
                        seconds--;
                    } else {
                        player.setGameMode(GameMode.SURVIVAL);
                        player.teleport(loc);
                        player.sendActionBar("§aТы возрадился");
                        cancel();
                    }

                }
            }.runTaskTimer(this, 0L, 20L);
        }, 1L);
    }
}