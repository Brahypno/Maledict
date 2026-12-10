package org.brahypno.maledict.client.item.weapon.pitchblacktower;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import com.mojang.math.Transformation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.QuadTransformers;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.brahypno.maledict.Maledict;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public final class PitchBlackTowerStaffModel extends BakedModelWrapper<BakedModel> {
    private static final ModelResourceLocation CASTING_BODY = ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "item/pitch_black_tower_casting_body"));
    private static final ModelResourceLocation STAFF = ModelResourceLocation.inventory(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "pitch_black_tower"));
    private static final int ROTATION_STEPS = 128;
    private static final double TURN = 2 * Math.PI;

    private final BakedModel body;
    private final List<BakedQuad> bodyQuads;
    private final List<BakedQuad> ribbonQuads;
    private final BakedModel[] heldFrames = new BakedModel[ROTATION_STEPS];
    private final ItemOverrides castOverrides = new ItemOverrides() {
        @Override
        public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level,
                                  @Nullable LivingEntity entity, int seed) {
            if (entity instanceof Player player && (stack == player.getMainHandItem() || stack == player.getOffhandItem())) {
                var cast = PitchBlackTowerStaffEffects.cast(player);
                if (cast != null && stack == player.getItemInHand(cast.sample.hand())) {
                    double time = player.level().getGameTime()
                            + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
                    return heldFrame(cast.ribbonAngle(time));
                }
                return heldFrame(0);
            }
            return originalModel.getOverrides().resolve(originalModel, stack, level, entity, seed);
        }
    };

    public static void registerModels(ModelEvent.RegisterAdditional event) {
        event.register(CASTING_BODY);
    }

    public static void wrapModel(ModelEvent.ModifyBakingResult event) {
        var full = event.getModels().get(STAFF);
        var body = event.getModels().get(CASTING_BODY);
        if (full != null && body != null) {
            var animation = new PitchBlackTowerStaffModel(full, body);
            if (!animation.bodyQuads.isEmpty() && !animation.ribbonQuads.isEmpty()) {
                event.getModels().put(STAFF, animation);
            } else {
                LogUtils.getLogger().warn("Could not isolate the Pitch Black Tower silver ribbon from its OBJ model");
            }
        }
    }

    private PitchBlackTowerStaffModel(BakedModel full, BakedModel body) {
        super(full);
        this.body = body;
        bodyQuads = body.getQuads(null, null, RandomSource.create(42), ModelData.EMPTY, null);
        // The body variant bakes the same OBJ with only Continuous_Silver_Stream hidden.
        var bodyVertices = new HashSet<IntBuffer>();
        for (BakedQuad quad : bodyQuads) {
            bodyVertices.add(IntBuffer.wrap(quad.getVertices()));
        }
        var ribbon = full.getQuads(null, null, RandomSource.create(42), ModelData.EMPTY, null).stream()
                .filter(quad -> !bodyVertices.contains(IntBuffer.wrap(quad.getVertices()))).toList();
        ribbonQuads = PitchBlackTowerRibbonMesh.fit(bodyQuads, ribbon);
    }

    @Override
    public ItemOverrides getOverrides() {
        return castOverrides;
    }

    private BakedModel heldFrame(double angle) {
        int step = Math.floorMod((int) Math.round(angle / TURN * ROTATION_STEPS), ROTATION_STEPS);
        if (heldFrames[step] == null) {
            float rotation = (float) (step * TURN / ROTATION_STEPS);
            var transform = new Transformation(new Matrix4f().translate(0.5F, 0, 0.5F)
                    .rotateY(rotation).translate(-0.5F, 0, -0.5F));
            var quads = new ArrayList<>(bodyQuads);
            quads.addAll(QuadTransformers.applying(transform).process(ribbonQuads));
            heldFrames[step] = new HeldFrame(body, List.copyOf(quads));
        }
        return heldFrames[step];
    }

    private final class HeldFrame extends BakedModelWrapper<BakedModel> {
        private final List<BakedQuad> quads;

        private HeldFrame(BakedModel body, List<BakedQuad> quads) {
            super(body);
            this.quads = quads;
        }

        @Override
        public BakedModel applyTransform(ItemDisplayContext display, PoseStack poses, boolean leftHand) {
            switch (display) {
                case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> {
                    originalModel.applyTransform(display, poses, leftHand);
                    return this;
                }
                default -> {
                    return PitchBlackTowerStaffModel.this.originalModel.applyTransform(display, poses, leftHand);
                }
            }
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
            return getQuads(state, side, random, ModelData.EMPTY, null);
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
                                        ModelData modelData, @Nullable net.minecraft.client.renderer.RenderType renderType) {
            return side == null ? quads : originalModel.getQuads(state, side, random, modelData, renderType);
        }

        @Override
        public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
            return List.of(this);
        }
    }
}
