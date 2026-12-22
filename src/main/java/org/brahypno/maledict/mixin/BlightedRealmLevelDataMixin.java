package org.brahypno.maledict.mixin;

import java.util.List;
import java.util.concurrent.Executor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.world.RandomSequences;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.ServerLevelData;
import org.brahypno.maledict.common.realm.BlightedRealm;
import org.brahypno.maledict.common.realm.BlightedRealmLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// Level load events fire after ServerLevel reads its initial weather. DerivedLevelData ignores weather writes.
@Mixin(MinecraftServer.class)
abstract class BlightedRealmLevelDataMixin {
    @ModifyArg(method = "createLevels", index = 3, at = @At(value = "INVOKE", target =
            "Lnet/minecraft/server/level/ServerLevel;<init>(Lnet/minecraft/server/MinecraftServer;Ljava/util/concurrent/Executor;"
                    + "Lnet/minecraft/world/level/storage/LevelStorageSource$LevelStorageAccess;"
                    + "Lnet/minecraft/world/level/storage/ServerLevelData;Lnet/minecraft/resources/ResourceKey;"
                    + "Lnet/minecraft/world/level/dimension/LevelStem;Lnet/minecraft/server/level/progress/ChunkProgressListener;ZJ"
                    + "Ljava/util/List;ZLnet/minecraft/world/RandomSequences;)V"))
    private ServerLevelData maledict$useBlightedRealmLevelData(MinecraftServer server, Executor executor,
            LevelStorageSource.LevelStorageAccess storage, ServerLevelData data, ResourceKey<Level> dimension,
            LevelStem stem, ChunkProgressListener progress, boolean debug, long biomeSeed,
            List<CustomSpawner> spawners, boolean tickTime, RandomSequences randomSequences) {
        return BlightedRealm.LEVEL.equals(dimension) ? new BlightedRealmLevelData(server, data) : data;
    }
}
