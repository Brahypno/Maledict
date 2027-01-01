package org.brahypno.maledict.common.beacon;

import com.sammy.malum.registry.common.block.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import org.brahypno.maledict.common.realm.BlightedRealm;
import org.brahypno.maledict.registry.*;
import java.util.*;
import java.util.stream.Stream;

public final class BlightedBeacon extends BlockEntity {
    public enum Power { AFTERGLOW, ENDURANCE, GRIEF, DECAY, RESONANCE }
    private static final Map<Level, Set<BlightedBeacon>> LOADED = new WeakHashMap<>();
    final List<Power> selected = new ArrayList<>();
    Power target;
    int tier, boostedTicks;
    float grief, stored, capacity = 40;
    public int beam;
    private boolean fresh = true;
    public BlightedBeacon(BlockPos pos, BlockState state) { super(MaledictBlockEntities.BLIGHTED_BEACON.get(), pos, state); }

    @Override public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) LOADED.computeIfAbsent(level, key -> new HashSet<>()).add(this);
    }
    @Override public void setRemoved() {
        if (level != null && !level.isClientSide && LOADED.containsKey(level)) {
            var loaded = LOADED.get(level);
            loaded.remove(this);
            if (loaded.isEmpty()) LOADED.remove(level);
        }
        super.setRemoved();
    }
    static Set<BlightedBeacon> loaded(Entity entity) {
        return LOADED.getOrDefault(entity.level(), Set.of());
    }
    boolean covers(Entity entity) {
        return tier > 0 && entity.position().distanceToSqr(Vec3.atCenterOf(worldPosition)) <= Math.pow(8 + 8*tier, 2);
    }
    static Stream<BlightedBeacon> covering(Entity entity) {
        return loaded(entity).stream().filter(b -> b.covers(entity));
    }
    int slots() { return tier == 0 ? 0 : Math.max(1, tier - 1); }
    boolean active(Power power) {
        int index = selected.indexOf(power);
        return grief >= 80 && index >= 0 && index < slots();
    }
    boolean boosted(Power power) { return boostedTicks > 0 && target == power && active(Power.GRIEF); }
    void collect(float loss) {
        if (grief < 80) grief = Math.min(80, grief + loss);
        else if (active(Power.GRIEF)) stored = Math.min(160, stored + loss);
        else return;
        setChanged();
    }
    public static void tick(Level level, BlockPos pos, BlockState state, BlightedBeacon self) {
        long time = level.getGameTime();
        if (self.fresh || (time + pos.asLong()) % 20 == 0) {
            self.fresh = false;
            self.refreshTier();
            int height = 0;
            if (self.tier > 0 && self.grief >= 80) {
                while (pos.getY()+height+1 < level.getMaxBuildHeight() &&
                        level.getBlockState(pos.above(height+1)).getLightBlock(level,pos.above(height+1)) < 15) height++;
            } else if (self.tier > 0 && self.grief > 0 && level instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.REVERSE_PORTAL,pos.getX()+0.5,pos.getY()+0.5,pos.getZ()+0.5,
                        2+(int)(self.grief/10),0.55,0.55,0.55,0.03);
            }
            if (self.beam != height) {
                self.beam = height;
                level.sendBlockUpdated(pos,state,state,2);
            }
            if (self.active(Power.RESONANCE) && self.capacity < 40) {
                self.capacity = Math.min(40,self.capacity+1);
                self.setChanged();
            }
        }
        if (self.boostedTicks > 0) { self.boostedTicks--; self.setChanged(); }
        if (self.target != null && self.active(Power.GRIEF) && self.active(self.target) && self.boostedTicks == 0 && self.stored >= 4) {
            self.stored -= 4;
            self.boostedTicks = 100;
            self.setChanged();
        }
    }
    void refreshTier() { tier=inspect(); }

    private int inspect() {
        if (!BlightedRealm.is(level) && level.getBrightness(LightLayer.SKY,worldPosition) != 0) return 0;
        for (int depth=1; depth<=4; depth++) {
            for (int x=-depth;x<=depth;x++) for(int z=-depth;z<=depth;z++) {
                BlockPos cell = worldPosition.offset(x,-depth,z);
                if (!level.hasChunkAt(cell)) return depth-1;
                BlockState s = level.getBlockState(cell);
                boolean valid;
                if (x==0 && z==0) valid = s.is(BlockRegistry.BLOCK_OF_MALIGNANT_LEAD.get());
                else if (Math.abs(x)==depth || Math.abs(z)==depth)
                    valid = s.is(MaledictBlocks.CRYING_TAINTED_ROCK.get()) || s.is(MaledictBlocks.CRYING_TWISTED_ROCK.get());
                else valid = s.is(BlockRegistry.TAINTED_ROCK.get()) || s.is(BlockRegistry.TWISTED_ROCK.get());
                if (!valid) return depth-1;
            }
        }
        return 4;
    }
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putFloat("Grief",grief); tag.putFloat("Stored",stored); tag.putFloat("Capacity",capacity);
        tag.putInt("Boost",boostedTicks);
        tag.putIntArray("Powers",selected.stream().mapToInt(Enum::ordinal).toArray());
        tag.putInt("Target",target == null ? -1 : target.ordinal());
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Beam")) { beam=tag.getInt("Beam"); return; }
        grief=tag.getFloat("Grief"); stored=tag.getFloat("Stored"); capacity=tag.getFloat("Capacity");
        boostedTicks=tag.getInt("Boost"); selected.clear();
        for (int i:tag.getIntArray("Powers")) if (i>=0 && i<5 && !selected.contains(Power.values()[i])) selected.add(Power.values()[i]);
        int i=tag.getInt("Target");
        target=tag.contains("Target") && i>=0 && i<5 ? Power.values()[i] : null;
    }
    @Override public AABB getRenderBoundingBox() { return new AABB(worldPosition).expandTowards(0,beam,0); }
    @Override public CompoundTag getUpdateTag() { CompoundTag tag=new CompoundTag(); tag.putInt("Beam",beam); return tag; }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
