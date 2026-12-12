package org.brahypno.maledict.test;

import com.electronwill.nightconfig.core.file.FileWatcher;
import java.nio.file.Path;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ConfigTracker;
import net.minecraftforge.fml.config.ModConfig;
import org.brahypno.maledict.Maledict;

@Mod.EventBusSubscriber(modid = Maledict.MODID)
public final class GameTestEnvironment {
    @SubscribeEvent
    public static void configure(ServerStartingEvent event) {
        if (!(event.getServer() instanceof GameTestServer server)) return;
        server.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
        server.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, server);

        // Forge autosaves ConfigValue.set. Reloading those intermediate writes can race a fixture's assertions.
        var configPath = ConfigTracker.INSTANCE.getConfigFileName(Maledict.MODID, ModConfig.Type.COMMON);
        FileWatcher.defaultInstance().removeWatch(Path.of(configPath));
    }

    private GameTestEnvironment() {}
}
