package org.brahypno.maledict.client.item.equipment;

import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.brahypno.maledict.Maledict;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class GloamAntimonyArmorModel implements IClientItemExtensions {
    public static final GloamAntimonyArmorModel INSTANCE = new GloamAntimonyArmorModel();
    public static final ModelLayerLocation HELMET = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "gloam_antimony_helmet"), "main");
    private static HumanoidModel<?> helmet;
    public static final ModelLayerLocation CHESTPLATE = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "gloam_antimony_chestplate"), "main");
    private static HumanoidModel<?> chestplate;
    private static HumanoidModel<?> leggings;
    private static HumanoidModel<?> boots;

    public static LayerDefinition createHelmetLayer() {
        var mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
        var root = mesh.getRoot();
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        var head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4, -8, -4, 8, 8, 8, new CubeDeformation(0.54F)), PartPose.ZERO);
        head.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(22, 20)
                .addBox(-1.5F, -1, -3, 3, 2, 6),
                PartPose.offsetAndRotation(0, -8.65F, -1.35F, 0.12F, 0, 0));
        head.addOrReplaceChild("nape", CubeListBuilder.create().texOffs(20, 22)
                .addBox(-3.5F, -5.7F, 3.95F, 7, 5, 1), PartPose.ZERO);
        addSideArmor(head, "left", 1);
        addSideArmor(head, "right", -1);
        return LayerDefinition.create(mesh, 64, 32);
    }

    private static void addSideArmor(PartDefinition head, String side, int sign) {
        boolean mirror = sign < 0;
        head.addOrReplaceChild(side + "_temple", CubeListBuilder.create().texOffs(20, 21).mirror(mirror)
                .addBox(-1, -1.5F, -2.5F, 2, 3, 5),
                PartPose.offsetAndRotation(sign * 4.18F, -6.7F, 1.35F, 0.18F, 0, 0));
        head.addOrReplaceChild(side + "_horn", CubeListBuilder.create().texOffs(21, 22).mirror(mirror)
                .addBox(-1, -4, -1, 2, 4, 2)
                .texOffs(22, 25).addBox(-0.5F, -6, -0.55F, 1, 2, 2),
                PartPose.offsetAndRotation(sign * 3.97F, -7.55F, 2.38F, -0.29F, 0, sign * 0.19F));
        // The rear end of the fang is tucked beneath the cheek plate.
        head.addOrReplaceChild(side + "_cheek", CubeListBuilder.create().texOffs(19, 22).mirror(mirror)
                .addBox(-1, -1.5F, -2, 2, 3, 4),
                PartPose.offsetAndRotation(sign * 4.98F, -3.98F, 0.65F, 0.28F, 0, 0));
        // The two broad sections meet at y=1 and share both side planes through the bend.
        head.addOrReplaceChild(side + "_fang", CubeListBuilder.create().texOffs(5, 3).mirror(mirror)
                .addBox(-1, -1, -6, 2, 2, 6)
                .texOffs(21, 24).addBox(-1, 1, -6, 2, 2, 2)
                .texOffs(11, 9).addBox(-0.5F, 3, -6, 1, 1, 1),
                PartPose.offsetAndRotation(sign * 4.64F, -3.68F, 1.05F, 0.20F, 0, sign * 0.13F));
    }

    public static LayerDefinition createChestplateLayer() {
        var mesh = HumanoidModel.createMesh(new CubeDeformation(0.65F), 0);
        // Recess the lining by 1/8 pixel on the front and back so the waistband stays visible.
        var body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create().texOffs(25, 23)
                .addBox(-2, 4, -1, 4, 4, 2, new CubeDeformation(2.35F, 4, 1.375F)), PartPose.ZERO);
        for (int row = 0; row < 3; row++) {
            body.addOrReplaceChild("vertebra_" + row, CubeListBuilder.create().texOffs(21, 24)
                            .addBox(-1, 0, -0.5F, 2, 3, 2)
                            .texOffs(32, 21).addBox(-0.5F, 0.75F, 1.5F, 1, 2, 1),
                    PartPose.offsetAndRotation(0, 0.7F + row * 3.65F, 2.75F, -0.13F, 0, 0));
        }
        addArmArmor(mesh.getRoot().getChild("left_arm"), 1);
        addArmArmor(mesh.getRoot().getChild("right_arm"), -1);
        return LayerDefinition.create(mesh, 64, 32);
    }

    private static void addArmArmor(PartDefinition arm, int side) {
        boolean mirror = side < 0;
        arm.addOrReplaceChild("shoulder_cap", CubeListBuilder.create().texOffs(21, 22).mirror(mirror)
                        .addBox(-0.5F, -1, -1.5F, 1, 4, 3),
                PartPose.offsetAndRotation(side * 3.68F, -1.5F, 0.55F, 0.19F, 0, side * 0.09F));
        arm.addOrReplaceChild("upper_arm_plate", CubeListBuilder.create().texOffs(19, 21).mirror(mirror)
                        .addBox(-0.5F, 0, -1, 1, 4, 2),
                PartPose.offsetAndRotation(side * 3.58F, 0.15F, -1.25F, -0.12F, 0, side * 0.12F));
        arm.addOrReplaceChild("bracer", CubeListBuilder.create().texOffs(17, 23).mirror(mirror)
                        .addBox(-1, 0, -1, 2, 3, 2, new CubeDeformation(1.25F, 0, 1.25F))
                        .texOffs(22, 22).addBox(-1, -0.7F, -2.8F, 2, 4, 1)
                        .texOffs(32, 21).addBox(side > 0 ? 1.85F : -2.85F, 0.5F, -0.5F, 1, 3, 1),
                PartPose.offset(side, 5.55F, 0));
    }

    public static void bake(EntityModelSet models) {
        helmet = new HumanoidModel<>(models.bakeLayer(HELMET));
        var baked = models.bakeLayer(CHESTPLATE);
        var ribs = new ArrayList<ModelPart.Cube>();
        var geometry = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "models/armor/gloam_antimony_ribs.json");
        try (var reader = Minecraft.getInstance().getResourceManager().getResourceOrThrow(geometry).openAsReader()) {
            for (var rib : JsonParser.parseReader(reader).getAsJsonObject().entrySet()) {
                ribs.add(new ArmorMeshCube(rib.getValue().getAsJsonObject(), 64, 32, -5, 0, -4, 10, 12, 8));
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot load " + geometry, exception);
        }
        var bones = new HashMap<String, ModelPart>();
        for (var name : List.of("head", "hat", "left_arm", "right_arm", "left_leg", "right_leg")) {
            bones.put(name, baked.getChild(name));
        }
        bones.put("body", new ModelPart(ribs, Map.of("lining", baked.getChild("body"))));
        chestplate = new HumanoidModel<>(new ModelPart(List.of(), bones));
        leggings = bakeLeggings(models);
        boots = bakeBoots(models);
    }

    private static HumanoidModel<?> bakeLeggings(EntityModelSet models) {
        var baked = models.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR);
        var bones = upperBodyBones(baked);
        var geometry = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "models/armor/gloam_antimony_thigh_guard.json");
        var shellGeometry = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "models/armor/gloam_antimony_thigh_shell.json");
        var resources = Minecraft.getInstance().getResourceManager();
        try (var reader = resources.getResourceOrThrow(geometry).openAsReader();
             var shellReader = resources.getResourceOrThrow(shellGeometry).openAsReader()) {
            var guard = new ArmorMeshCube(JsonParser.parseReader(reader).getAsJsonObject(), 64, 32,
                    -2, 0, -4, 4, 8, 2);
            var shells = JsonParser.parseReader(shellReader).getAsJsonObject();
            for (var name : List.of("left_leg", "right_leg")) {
                var lining = baked.getChild(name);
                var hip = lining.getInitialPose();
                lining.loadPose(PartPose.ZERO);
                var shell = new ArmorMeshCube(shells.getAsJsonObject(name), 64, 32, -3.3F, 0, -3, 6.6F, 8.2F, 6.5F);
                var leg = new ModelPart(List.of(guard, shell), Map.of("lining", lining));
                leg.setInitialPose(hip);
                leg.loadPose(hip);
                bones.put(name, leg);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot load gloam antimony leggings geometry", exception);
        }
        return new HumanoidModel<>(new ModelPart(List.of(), bones));
    }

    private static HumanoidModel<?> bakeBoots(EntityModelSet models) {
        var baked = models.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR);
        var bones = upperBodyBones(baked);
        var geometry = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "models/armor/gloam_antimony_boot.json");
        try (var reader = Minecraft.getInstance().getResourceManager().getResourceOrThrow(geometry).openAsReader()) {
            var cube = new ArmorMeshCube(JsonParser.parseReader(reader).getAsJsonObject(), 64, 32,
                    -3, 7, -4.5F, 6, 5.2F, 7.5F);
            for (var name : List.of("left_leg", "right_leg")) {
                var leg = new ModelPart(List.of(cube), Map.of());
                var hip = baked.getChild(name).getInitialPose();
                leg.setInitialPose(hip);
                leg.loadPose(hip);
                bones.put(name, leg);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot load " + geometry, exception);
        }
        return new HumanoidModel<>(new ModelPart(List.of(), bones));
    }

    private static Map<String, ModelPart> upperBodyBones(ModelPart root) {
        var bones = new HashMap<String, ModelPart>();
        for (var name : List.of("head", "hat", "body", "left_arm", "right_arm")) {
            bones.put(name, root.getChild(name));
        }
        return bones;
    }

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot,
                                                 HumanoidModel<?> original) {
        HumanoidModel<?> model = switch (slot) {
            case HEAD -> helmet != null ? helmet : original;
            case CHEST -> chestplate != null ? chestplate : original;
            case LEGS -> leggings != null ? leggings : original;
            case FEET -> boots != null ? boots : original;
            default -> original;
        };
        if (model != original) {
            copyPose(original, model);
            model.setAllVisible(false);
            model.head.visible = slot == EquipmentSlot.HEAD;
            model.body.visible = slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS;
            model.leftArm.visible = model.rightArm.visible = slot == EquipmentSlot.CHEST;
            model.leftLeg.visible = model.rightLeg.visible = slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
        }
        return model;
    }
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void copyPose(HumanoidModel<?> original, HumanoidModel<?> model) {
        ((HumanoidModel) original).copyPropertiesTo(model);
    }
}
