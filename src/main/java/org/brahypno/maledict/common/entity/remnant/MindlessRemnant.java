package org.brahypno.maledict.common.entity.remnant;

import com.sammy.malum.registry.common.block.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import org.brahypno.maledict.common.realm.court.CourtGuard;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import org.brahypno.maledict.common.entity.vicissitude.VicissitudeBossEntity;
import org.brahypno.maledict.registry.MaledictSounds;

import javax.annotation.Nullable;

public final class MindlessRemnant extends CourtGuard {
    public MindlessRemnant(EntityType<? extends MindlessRemnant> type, Level level) {
        super(type, level);
        xpReward = 5;
    }

    public static AttributeSupplier.Builder attributes() {
        return createMonsterAttributes().add(Attributes.MAX_HEALTH, 60)
                .add(Attributes.MOVEMENT_SPEED, 0.23).add(Attributes.ATTACK_DAMAGE, 13)
                .add(Attributes.ARMOR, 10).add(Attributes.FOLLOW_RANGE, 18);
    }

    public static boolean canSpawn(EntityType<MindlessRemnant> type, ServerLevelAccessor world, MobSpawnType reason,
                                   BlockPos pos, RandomSource random) {
        if (!checkMonsterSpawnRules(type, world, reason, pos, random)) return false;
        if (reason != MobSpawnType.NATURAL) return true;
        Boolean court = org.brahypno.maledict.common.realm.court.CourtSpawns.natural(type, world, pos);
        return court != null ? court : nearMasonry(world, pos);
    }

    // Well stations and abandoned digs are features, so they have no structure bounding box.
    public static boolean nearMasonry(LevelReader level, BlockPos pos) {
        int bricks = 0;
        for (BlockPos sample : BlockPos.betweenClosed(pos.offset(-5, -2, -5), pos.offset(5, 1, 5))) {
            if (!level.hasChunkAt(sample)) continue;
            var state = level.getBlockState(sample);
            if (state.is(BlockRegistry.TAINTED_ROCK_BRICKS.get())
                    || state.is(BlockRegistry.RUNIC_TAINTED_ROCK_BRICKS.get())) {
                // A dig has only the brick supporting its supply chest.
                if (++bricks == 2 || level.getBlockState(sample.above()).is(Blocks.CHEST)) return true;
            }
        }
        return false;
    }

    @Nullable
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty,
                                                   MobSpawnType reason, @Nullable SpawnGroupData group,
                                                   @Nullable CompoundTag tag) {
        var data = super.finalizeSpawn(world, difficulty, reason, group, tag);
        var pick = new ItemStack(Items.IRON_PICKAXE);
        pick.setDamageValue(pick.getMaxDamage() * 3 / 4);
        setItemSlot(EquipmentSlot.MAINHAND, pick);
        setDropChance(EquipmentSlot.MAINHAND, 0.05F);
        return data;
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.05, false));
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override public MobType getMobType() { return VicissitudeBossEntity.VICISSITUDE; }
    @Override protected SoundEvent getAmbientSound() { return MaledictSounds.REMNANT_AMBIENT.get(); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return MaledictSounds.REMNANT_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return MaledictSounds.REMNANT_DEATH.get(); }
}
