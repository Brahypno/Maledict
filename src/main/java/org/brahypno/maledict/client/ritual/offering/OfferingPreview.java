package org.brahypno.maledict.client.ritual.offering;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sammy.malum.common.block.curiosities.totem.TotemBaseBlockEntity;
import com.sammy.malum.common.block.curiosities.totem.TotemPoleBlockEntity;
import com.sammy.malum.registry.common.item.ItemRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.ritual.invocation.InvocationDefinition;
import org.brahypno.maledict.common.ritual.invocation.InvocationSpawns;
import org.brahypno.maledict.common.ritual.offering.OfferingLayout;
import org.brahypno.maledict.common.ritual.offering.OfferingPedestal;

@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT)
public final class OfferingPreview {
    private static final int READY = 0xC29AFF, WRONG = 0xED525F, BUSY = 0xFFBC38, MISSING = 0xFFFFFF;

    @SubscribeEvent
    public static void preview(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES)
            return;
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        if (level == null || mc.player == null || mc.options.hideGui || !mc.player.isHolding(ItemRegistry.TOTEMIC_STAFF.get())
                || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK)
            return;
        BlockPos pos = hit.getBlockPos();
        for (int i = 0; i < 4 && level.getBlockEntity(pos) instanceof TotemPoleBlockEntity; i++)
            pos = pos.below();
        var target = level.getBlockEntity(pos);
        var layout = target instanceof TotemBaseBlockEntity base ? OfferingLayout.inspect(level, base) : null;
        if (layout == null && !(target instanceof OfferingPedestal table && table.owner() != null))
            return;
        PoseStack pose = event.getPoseStack();
        var camera = event.getCamera().getPosition();
        var buffers = mc.renderBuffers().bufferSource();
        var out = buffers.getBuffer(RenderType.lines());
        pose.pushPose();
        pose.translate(-camera.x, -camera.y, -camera.z);
        if (layout != null)
            draw(level, layout, pose, out);
        else
            line(pose, out, top(pos), top(((OfferingPedestal) target).owner()), BUSY);
        pose.popPose();
        buffers.endBatch(RenderType.lines());
    }

    private static void draw(Level level, OfferingLayout layout, PoseStack pose, VertexConsumer out) {
        BlockPos base = layout.base().getBlockPos();
        var scan = layout.scan(level);
        for (var placement : scan.placements()) {
            if (placement.table() != null && base.equals(placement.table().owner())){
                drawPlacement(level, layout, placement, pose, out);
                return;
            }
        }
        if (scan.selected() != null){
            drawPlacement(level, layout, scan.selected(), pose, out);
        }else if (!scan.matches().isEmpty()){
            for (var match : scan.matches())
                mark(level, pose, out, base, match.center(), false);
        }else{
            boolean empty = scan.placements().stream().noneMatch(p -> p.table() != null);
            for (var placement : scan.placements()) {
                if (empty || placement.table() != null)
                    drawPlacement(level, layout, placement, pose, out);
            }
        }
    }

    private static void drawPlacement(Level level, OfferingLayout layout, OfferingLayout.Placement placement,
                                      PoseStack pose, VertexConsumer out) {
        BlockPos base = layout.base().getBlockPos();
        mark(level, pose, out, base, placement.center(), placement.accepted());
        if (placement.table() == null)
            return;
        if (layout.kind() == OfferingLayout.Kind.ARM){
            boolean left = OfferingLayout.hasSeal(placement.left());
            boolean right = OfferingLayout.hasSeal(placement.right());
            if (left || !right)
                mark(level, pose, out, base, placement.side(true), left && !right);
            if (right || !left)
                mark(level, pose, out, base, placement.side(false), right && !left);
        }else if (placement.accepted() && layout.kind() == OfferingLayout.Kind.INVOKE){
            var definition = InvocationDefinition.find(level, placement.table().stack());
            AABB box = InvocationSpawns.preview(level, base, placement.direction(), definition);
            if (box == null)
                outline(pose, out, new AABB(base.relative(placement.direction(), 3)), WRONG);
            else
                outline(pose, out, box, READY);
        }
    }

    private static Vec3 top(BlockPos pos) {
        return Vec3.atCenterOf(pos).add(0, .55, 0);
    }

    private static void mark(Level level, PoseStack pose, VertexConsumer out, BlockPos base, BlockPos pos, boolean valid) {
        var table = OfferingLayout.at(level, pos);
        if (table == null){
            outline(pose, out, new AABB(pos).deflate(.06), MISSING);
            return;
        }
        if (table.owner() != null){
            line(pose, out, top(pos), top(table.owner()), BUSY);
        }else if (valid){
            line(pose, out, top(base), top(pos), READY);
        }else{
            Vec3 a = top(base), b = top(pos);
            for (int i = 0; i < 10; i += 2)
                line(pose, out, a.lerp(b, i / 10D), a.lerp(b, (i + 1) / 10D), WRONG);
            line(pose, out, b.add(-.35, 0, -.35), b.add(.35, 0, .35), WRONG);
            line(pose, out, b.add(-.35, 0, .35), b.add(.35, 0, -.35), WRONG);
        }
    }

    private static void outline(PoseStack pose, VertexConsumer out, AABB box, int color) {
        LevelRenderer.renderLineBox(pose, out, box, (color >> 16) / 255F, (color >> 8 & 255) / 255F,
                (color & 255) / 255F, 1F);
    }

    private static void line(PoseStack pose, VertexConsumer out, Vec3 a, Vec3 b, int color) {
        var normal = b.subtract(a).normalize();
        var transform = pose.last();
        for (Vec3 p : new Vec3[]{a, b}) {
            out.vertex(transform.pose(), (float) p.x, (float) p.y, (float) p.z)
                    .color(color >> 16, color >> 8 & 255, color & 255, 255)
                    .normal(transform.normal(), (float) normal.x, (float) normal.y, (float) normal.z).endVertex();
        }
    }

    private OfferingPreview() {}
}
