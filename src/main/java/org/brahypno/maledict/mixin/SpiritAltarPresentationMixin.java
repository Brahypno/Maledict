package org.brahypno.maledict.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.sammy.malum.common.block.curiosities.spirit_altar.SpiritAltarBlockEntity;
import com.sammy.malum.common.block.storage.IMalumSpecialItemAccessPoint;
import com.sammy.malum.visual_effects.networked.ParticleEffectType;
import com.sammy.malum.visual_effects.networked.data.ColorEffectData;
import com.sammy.malum.visual_effects.networked.data.NBTEffectData;
import com.sammy.malum.visual_effects.networked.data.PositionEffectData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusAltarPresentation;
import org.brahypno.maledict.network.IncursusAltarPacket.Kind;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.lodestar.lodestone.systems.blockentity.LodestoneBlockEntityInventory;

import java.util.List;

@Mixin(value = SpiritAltarBlockEntity.class, remap = false)
public abstract class SpiritAltarPresentationMixin {
    @Unique private long maledict$session = -1;
    @Unique private boolean maledict$lover;

    // Malum provides no Forge events for altar progress, pedestal extraction or item creation.
    @Inject(method = "tick", at = @At("TAIL"))
    private void maledict$updatePresentation(CallbackInfo ci) {
        var altar = (SpiritAltarBlockEntity) (Object) this;
        if (!(altar.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (IncursusAltarPresentation.matches(altar)) {
            boolean starting = maledict$session < 0 || maledict$lover != IncursusAltarPresentation.lover(altar);
            if (starting) {
                maledict$session = level.getGameTime();
                maledict$lover = IncursusAltarPresentation.lover(altar);
            }
            if (starting || (level.getGameTime() - maledict$session) % IncursusAltarPresentation.SNAPSHOT_INTERVAL == 0) {
                IncursusAltarPresentation.snapshot(level, altar, maledict$session);
            }
        } else if (maledict$session >= 0) {
            IncursusAltarPresentation.send(level, altar, maledict$session, Kind.STOP, altar.getItemPos(), 0, 0, List.of(), 0);
            maledict$session = -1;
        }
    }

    @WrapOperation(method = "consume", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lteam/lodestar/lodestone/systems/blockentity/LodestoneBlockEntityInventory;extractItem(IIZ)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack maledict$showExtraction(LodestoneBlockEntityInventory inventory, int slot, int count,
                                              boolean simulate, Operation<ItemStack> original,
                                              @Local IMalumSpecialItemAccessPoint provider) {
        ItemStack extracted = original.call(inventory, slot, count, simulate);
        var altar = (SpiritAltarBlockEntity) (Object) this;
        if (!simulate && !extracted.isEmpty() && altar.getLevel() instanceof ServerLevel level
                && IncursusAltarPresentation.matches(altar)) {
            IncursusAltarPresentation.send(level, altar, maledict$session, Kind.MATERIAL, altar.getItemPos(),
                    0, 0, List.of(provider.getItemPos()), 0);
        }
        return extracted;
    }

    @WrapOperation(method = "consume", at = @At(value = "INVOKE",
            target = "Lcom/sammy/malum/visual_effects/networked/ParticleEffectType;createPositionedEffect(Lnet/minecraft/world/level/Level;Lcom/sammy/malum/visual_effects/networked/data/PositionEffectData;Lcom/sammy/malum/visual_effects/networked/data/ColorEffectData;Lcom/sammy/malum/visual_effects/networked/data/NBTEffectData;)V"))
    private void maledict$replaceEatEffect(ParticleEffectType effect, Level level, PositionEffectData pos,
                                          ColorEffectData colors, NBTEffectData data, Operation<Void> original) {
        if (!IncursusAltarPresentation.matches((SpiritAltarBlockEntity) (Object) this)) {
            original.call(effect, level, pos, colors, data);
        }
    }

    @WrapOperation(method = "craft", at = @At(value = "INVOKE",
            target = "Lcom/sammy/malum/visual_effects/networked/ParticleEffectType;createPositionedEffect(Lnet/minecraft/world/level/Level;Lcom/sammy/malum/visual_effects/networked/data/PositionEffectData;Lcom/sammy/malum/visual_effects/networked/data/ColorEffectData;)V"))
    private void maledict$replaceCraftEffect(ParticleEffectType effect, Level level, PositionEffectData pos,
                                            ColorEffectData colors, Operation<Void> original) {
        if (!IncursusAltarPresentation.matches((SpiritAltarBlockEntity) (Object) this)) {
            original.call(effect, level, pos, colors);
        }
    }

    @WrapOperation(method = "craft", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean maledict$showBirth(Level level, Entity entity, Operation<Boolean> original) {
        var altar = (SpiritAltarBlockEntity) (Object) this;
        boolean special = level instanceof ServerLevel && IncursusAltarPresentation.matches(altar);
        List<Vec3> sources = special ? IncursusAltarPresentation.acceleratorOrigins(altar) : List.of();
        if (special && !IncursusAltarPresentation.lover(altar)) {
            // Preserve the native pickup entity and leave it at the altar's item position.
            entity.setDeltaMovement(Vec3.ZERO);
            entity.setNoGravity(true);
        }
        boolean spawned = original.call(level, entity);
        if (spawned && special) {
            IncursusAltarPresentation.send((ServerLevel) level, altar, maledict$session, Kind.COMPLETE,
                    IncursusAltarPresentation.lover(altar) ? altar.getItemPos() : entity.position(),
                    1, 0, sources, entity.getId());
            maledict$session = -1;
        }
        return spawned;
    }
}
