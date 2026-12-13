package org.brahypno.maledict.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.sammy.malum.common.block.curiosities.spirit_altar.SpiritAltarBlockEntity;
import com.sammy.malum.common.block.storage.IMalumSpecialItemAccessPoint;
import com.sammy.malum.visual_effects.networked.MalumNetworkedParticleEffectType.MalumParticleEffectBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusAltarPresentation;
import org.brahypno.maledict.network.clientbound.IncursusAltarPacket.Kind;
import org.brahypno.maledict.registry.MaledictItems;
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

    // Malum exposes the altar data, but no events for its progress or pedestal extraction.
    @Inject(method = "serverTick", at = @At("TAIL"))
    private void maledict$updatePresentation(ServerLevel level, CallbackInfo ci) {
        var altar = (SpiritAltarBlockEntity) (Object) this;
        if (altar.isCrafting && IncursusAltarPresentation.matches(altar)) {
            long now = level.getGameTime();
            if (maledict$session < 0 || maledict$lover != IncursusAltarPresentation.lover(altar)) {
                maledict$lover = IncursusAltarPresentation.lover(altar);
                maledict$session = now;
            }
            if ((now - maledict$session) % IncursusAltarPresentation.SNAPSHOT_INTERVAL == 0) {
                IncursusAltarPresentation.snapshot(level, altar, maledict$session);
            }
        } else if (maledict$session >= 0) {
            IncursusAltarPresentation.send(level, altar, maledict$session, Kind.STOP, altar.getItemPos(), 0, 0,
                    List.of(), maledict$lover, 0);
            maledict$session = -1;
        }
    }

    @WrapOperation(method = "consume", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lteam/lodestar/lodestone/systems/blockentity/LodestoneBlockEntityInventory;extractItem(IIZ)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack maledict$showExtraction(LodestoneBlockEntityInventory inventory, int slot, int count,
                                             boolean simulate, Operation<ItemStack> original, ServerLevel level,
                                             @Local IMalumSpecialItemAccessPoint provider) {
        ItemStack extracted = original.call(inventory, slot, count, simulate);
        var altar = (SpiritAltarBlockEntity) (Object) this;
        if (!simulate && !extracted.isEmpty() && IncursusAltarPresentation.matches(altar)) {
            IncursusAltarPresentation.send(level, altar, maledict$session, Kind.MATERIAL, altar.getItemPos(),
                    0, 0, List.of(provider.getItemPos()), IncursusAltarPresentation.lover(altar), 0);
        }
        return extracted;
    }

    @WrapOperation(method = {"consume", "craft"}, at = @At(value = "INVOKE",
            target = "Lcom/sammy/malum/visual_effects/networked/MalumNetworkedParticleEffectType$MalumParticleEffectBuilder;spawn(Lnet/minecraft/server/level/ServerLevel;)Lcom/sammy/malum/visual_effects/networked/MalumNetworkedParticleEffectType$MalumParticleEffectBuilder;"))
    private MalumParticleEffectBuilder<?> maledict$replaceNativeEffect(MalumParticleEffectBuilder<?> builder,
                                                                      ServerLevel level,
                                                                      Operation<MalumParticleEffectBuilder<?>> original) {
        return IncursusAltarPresentation.matches((SpiritAltarBlockEntity) (Object) this)
                ? builder : original.call(builder, level);
    }

    @WrapOperation(method = "craft", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean maledict$showBirth(ServerLevel level, Entity entity, Operation<Boolean> original) {
        if (!(entity instanceof ItemEntity item)) {
            return original.call(level, entity);
        }
        boolean lover = item.getItem().is(MaledictItems.LOVER_AXE.get());
        if (!lover && !item.getItem().is(MaledictItems.INCURSUS_BLADE.get())) {
            return original.call(level, entity);
        }
        var altar = (SpiritAltarBlockEntity) (Object) this;
        List<Vec3> sources = IncursusAltarPresentation.acceleratorOrigins(altar);
        Vec3 focus = lover ? altar.getItemPos() : item.position();
        if (!lover) {
            // Only the Incursus Blade holds its native pickup entity at the altar.
            item.setDeltaMovement(Vec3.ZERO);
            item.setNoGravity(true);
        }
        boolean spawned = original.call(level, item);
        if (spawned) {
            IncursusAltarPresentation.send(level, altar, maledict$session, Kind.COMPLETE, focus,
                    1, 0, sources, lover, item.getId());
            maledict$session = -1;
        }
        return spawned;
    }
}
