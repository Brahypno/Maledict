package org.brahypno.maledict.common.realm;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DerivedLevelData;
import net.minecraft.world.level.storage.ServerLevelData;

public final class BlightedRealmLevelData extends DerivedLevelData {
    private final Weather weather;

    public BlightedRealmLevelData(MinecraftServer server, ServerLevelData derivedData) {
        super(server.getWorldData(), derivedData);
        weather = server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Weather::new, (tag, provider) -> Weather.load(tag)), "maledict_blighted_weather");
    }

    @Override
    public int getClearWeatherTime() {
        return weather.clearTime;
    }

    @Override
    public void setClearWeatherTime(int ticks) {
        if (weather.clearTime != ticks) {
            weather.clearTime = ticks;
            weather.setDirty();
        }
    }

    @Override
    public int getRainTime() {
        return weather.rainTime;
    }

    @Override
    public void setRainTime(int ticks) {
        if (weather.rainTime != ticks) {
            weather.rainTime = ticks;
            weather.setDirty();
        }
    }

    @Override
    public int getThunderTime() {
        return weather.thunderTime;
    }

    @Override
    public void setThunderTime(int ticks) {
        if (weather.thunderTime != ticks) {
            weather.thunderTime = ticks;
            weather.setDirty();
        }
    }

    @Override
    public boolean isRaining() {
        return weather.raining;
    }

    @Override
    public void setRaining(boolean raining) {
        if (weather.raining != raining) {
            weather.raining = raining;
            weather.setDirty();
        }
    }

    @Override
    public boolean isThundering() {
        return weather.thundering;
    }

    @Override
    public void setThundering(boolean thundering) {
        if (weather.thundering != thundering) {
            weather.thundering = thundering;
            weather.setDirty();
        }
    }

    private static final class Weather extends SavedData {
        private int clearTime;
        private int rainTime;
        private int thunderTime;
        private boolean raining;
        private boolean thundering;

        private static Weather load(CompoundTag tag) {
            var weather = new Weather();
            weather.clearTime = tag.getInt("clearTime");
            weather.rainTime = tag.getInt("rainTime");
            weather.thunderTime = tag.getInt("thunderTime");
            weather.raining = tag.getBoolean("raining");
            weather.thundering = tag.getBoolean("thundering");
            return weather;
        }

        @Override
        public CompoundTag save(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
            tag.putInt("clearTime", clearTime);
            tag.putInt("rainTime", rainTime);
            tag.putInt("thunderTime", thunderTime);
            tag.putBoolean("raining", raining);
            tag.putBoolean("thundering", thundering);
            return tag;
        }
    }
}
