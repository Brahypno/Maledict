package org.brahypno.maledict.client.realm;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.LayerDefinitions;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.pipeline.QuadBakingVertexConsumer;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import org.brahypno.maledict.common.realm.CrystalPrototype;
import org.brahypno.maledict.common.realm.CrystalSpecimen;
import org.brahypno.maledict.common.realm.CrystalFire;
import org.brahypno.maledict.common.realm.CrystalForm;
import org.brahypno.maledict.common.realm.CrystalFormBlock;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static net.minecraftforge.client.model.IQuadTransformer.*;

/** Bake once per resource reload. The world and inventory only see ordinary static block quads. */
public final class CrystalModels {
    private record Material(Direction facing, TextureAtlasSprite sprite, boolean inventory) {}
    private record Face(Vector3f a, Vector3f b, Vector3f c, Vector3f d) {}

    public static void bake(ModelEvent.ModifyBakingResult event) {
        var models = event.getModels();
        var layers = LayerDefinitions.createRoots();
        var meshes = new TreeMap<CrystalPrototype, List<Face>>();
        for (var type : ForgeRegistries.ENTITY_TYPES) {
            if (!CrystalPrototype.eligible(type)) continue;
            var source = CrystalPrototype.mob(type);
            var layer = new ModelLayerLocation(source.id(), "main");
            if (type == EntityType.PUFFERFISH) layer = ModelLayers.PUFFERFISH_BIG;
            if (type == EntityType.TROPICAL_FISH) layer = ModelLayers.TROPICAL_FISH_LARGE;
            var definition = layers.get(layer);
            if (definition == null) {
                var matching = layers.entrySet().stream().filter(e -> e.getKey().getModel().equals(source.id())).toList();
                if (matching.size() == 1) collect(meshes, source, () -> animal(type, matching.get(0).getValue()));
            } else collect(meshes, source, () -> animal(type, definition));
        }
        for (var block : ForgeRegistries.BLOCKS) {
            if (CrystalPrototype.vegetation(block)) collect(meshes, CrystalPrototype.plant(block), () -> plant(block, models));
        }
        CrystalPrototype.setDisplayForms(meshes.keySet().stream().filter(p -> p.form() == CrystalForm.SPECIMEN).toList());
        var cache = new ConcurrentHashMap<Material, Map<CrystalPrototype, BakedModel>>();
        for (var form : CrystalForm.values()) {
            if (form == CrystalForm.HOLLOW) continue;
            var fixed = form.mob == null ? null : CrystalPrototype.mob(form.mob);
            replace(models, form.block(), CrystalForm.HOLLOW.block(), meshes, cache, fixed);
            for (var fire : CrystalFire.values()) {
                replace(models, form.lamp(fire), CrystalForm.HOLLOW.lamp(fire), meshes, cache, fixed);
            }
        }
    }

    private static void collect(Map<CrystalPrototype, List<Face>> meshes, CrystalPrototype source,
                                Supplier<List<Face>> reader) {
        try {
            var faces = reader.get();
            if (!faces.isEmpty()) meshes.put(source, faces);
        } catch (RuntimeException e) {
            com.mojang.logging.LogUtils.getLogger().warn("Cannot read crystal model for {}", source.id(), e);
        }
    }

    private static void replace(Map<ResourceLocation, BakedModel> models, CrystalFormBlock block, CrystalFormBlock hollow,
                                Map<CrystalPrototype, List<Face>> meshes, Map<Material, Map<CrystalPrototype, BakedModel>> cache, CrystalPrototype fixed) {
        var icon = models.get(BlockModelShaper.stateToModelLocation(block.defaultBlockState()));
        for (var state : block.getStateDefinition().getPossibleStates()) {
            var id = BlockModelShaper.stateToModelLocation(state);
            var template = models.get(id);
            var fallback = models.get(BlockModelShaper.stateToModelLocation(hollow.withPropertiesOf(state)));
            var material = new Material(state.getValue(CrystalFormBlock.FACING), template.getParticleIcon(), false);
            var rendered = cache.computeIfAbsent(material, key -> new ConcurrentHashMap<>());
            if (fixed != null) {
                var faces = meshes.get(fixed);
                if (faces != null) models.put(id, rendered.computeIfAbsent(fixed, key -> bake(faces, material, template, fixed)));
            } else models.put(id, new SpecimenModel(fallback, prototype -> {
                var faces = meshes.get(prototype);
                return faces == null ? fallback : rendered.computeIfAbsent(prototype, key -> bake(faces, material, template, key));
            }));
        }
        var item = new ModelResourceLocation(ForgeRegistries.BLOCKS.getKey(block), "inventory");
        if (fixed != null) return;
        var template = models.get(BlockModelShaper.stateToModelLocation(block.defaultBlockState()));
        var material = new Material(Direction.NORTH, icon.getParticleIcon(), true);
        var rendered = cache.computeIfAbsent(material, key -> new ConcurrentHashMap<>());
        models.put(item, new SpecimenModel(template, prototype -> {
            var faces = meshes.get(prototype);
            return faces == null ? template : rendered.computeIfAbsent(prototype, key -> bake(faces, material, icon, key));
        }));
    }

    private static final class SpecimenModel extends BakedModelWrapper<BakedModel> {
        private final Function<CrystalPrototype, BakedModel> lookup;
        private final ItemOverrides overrides = new ItemOverrides() {
            @Override
            public BakedModel resolve(BakedModel model, ItemStack stack, ClientLevel level, LivingEntity entity, int seed) {
                var prototype = CrystalPrototype.read(stack.getTag());
                return prototype == null ? originalModel : lookup.apply(prototype);
            }
        };

        SpecimenModel(BakedModel fallback, Function<CrystalPrototype, BakedModel> lookup) {
            super(fallback);
            this.lookup = lookup;
        }

        @Override
        public ItemOverrides getOverrides() {
            return overrides;
        }

        @Override
        public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData data, RenderType layer) {
            if (data.has(CrystalSpecimen.PART)) return List.of();
            var prototype = data.get(CrystalSpecimen.MODEL);
            var model = prototype == null ? originalModel : lookup.apply(prototype);
            return model.getQuads(state, side, random, data, layer);
        }
    }

    private static List<Face> animal(EntityType<?> type, LayerDefinition definition) {
        var faces = new ArrayList<Face>();
        var root = definition.bakeRoot();
        var pose = new PoseStack();
        pose.scale(-1, -1, 1);
        var sink = new QuadBakingVertexConsumer(q -> faces.add(new Face(
                point(q, 0, 0), point(q, 1, 0), point(q, 2, 0), point(q, 3, 0))));
        if (type == EntityType.RABBIT) {
            var rabbit = new net.minecraft.client.model.RabbitModel<>(root);
            rabbit.young = false;
            rabbit.renderToBuffer(pose, sink, 0, 0, 1, 1, 1, 1);
        } else root.render(pose, sink, 0, 0);
        return faces;
    }

    private static List<Face> plant(Block block, Map<ResourceLocation, BakedModel> models) {
        var faces = new ArrayList<Face>();
        var state = block.defaultBlockState();
        if (state.hasProperty(BlockStateProperties.AGE_3)) state = state.setValue(BlockStateProperties.AGE_3, 3);
        if (state.hasProperty(BlockStateProperties.NORTH)) state = state.setValue(BlockStateProperties.NORTH, true);
        if (state.hasProperty(BlockStateProperties.FLOWER_AMOUNT)) state = state.setValue(BlockStateProperties.FLOWER_AMOUNT, 4);
        addPlant(faces, models, state, 0);
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            addPlant(faces, models, state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), 1);
        }
        return faces;
    }

    private static void addPlant(List<Face> faces, Map<ResourceLocation, BakedModel> models, BlockState state, int y) {
        var model = models.get(BlockModelShaper.stateToModelLocation(state));
        if (model == null || model.isCustomRenderer() || model == models.get(net.minecraft.client.resources.model.ModelBakery.MISSING_MODEL_LOCATION)) return;
        for (int i = 0; i <= 6; i++) {
            var side = i == 6 ? null : Direction.from3DDataValue(i);
            for (var quad : model.getQuads(state, side, RandomSource.create(0))) cutout(faces, quad, y);
        }
    }

    private static Vector3f point(BakedQuad q, int vertex, int height) {
        int i = vertex * STRIDE + POSITION;
        var data = q.getVertices();
        return new Vector3f(Float.intBitsToFloat(data[i]), Float.intBitsToFloat(data[i + 1]) + height,
                Float.intBitsToFloat(data[i + 2]));
    }

    // Keep the silhouette of a cutout even though the crystal material itself is opaque.
    private static void cutout(List<Face> faces, BakedQuad q, int height) {
        var sprite = q.getSprite();
        var pixels = sprite.contents();
        var a = point(q, 0, height);
        var down = point(q, 1, height).sub(a);
        var right = point(q, 3, height).sub(a);
        var uv = new Vector3f[4];
        for (int i = 0; i < 4; i++) {
            int offset = i * STRIDE + UV0;
            uv[i] = new Vector3f(sprite.getUOffset(Float.intBitsToFloat(q.getVertices()[offset])),
                    sprite.getVOffset(Float.intBitsToFloat(q.getVertices()[offset + 1])), 0);
        }
        var du = uv[3].sub(uv[0]);
        var dv = uv[1].sub(uv[0]);
        int w = Math.min(16, Math.max(1, Math.round(du.length())));
        int h = Math.min(16, Math.max(1, Math.round(dv.length())));
        int[] rows = new int[h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                var tex = new Vector3f(uv[0]).fma((x + .5f) / w, du).fma((y + .5f) / h, dv);
                int u = Math.floorMod((int) (tex.x * pixels.width() / 16), pixels.width());
                int v = Math.floorMod((int) (tex.y * pixels.height() / 16), pixels.height());
                if (!pixels.isTransparent(0, u, v)) rows[y] |= 1 << x;
            }
        }
        for (int y = 0; y < h; y++) {
            while (rows[y] != 0) {
                int x = Integer.numberOfTrailingZeros(rows[y]);
                int end = x + Integer.numberOfTrailingZeros(~(rows[y] >>> x));
                int mask = (1 << end) - (1 << x);
                int bottom = y;
                while (bottom < h && (rows[bottom] & mask) == mask) rows[bottom++] &= ~mask;
                var left = new Vector3f(a).fma((float) x / w, right);
                var edge = new Vector3f(a).fma((float) end / w, right);
                faces.add(new Face(new Vector3f(left).fma((float) y / h, down), left.fma((float) bottom / h, down),
                        new Vector3f(edge).fma((float) bottom / h, down), edge.fma((float) y / h, down)));
            }
        }
    }

    private static BakedModel bake(List<Face> faces, Material material, BakedModel template, CrystalPrototype source) {
        var min = new Vector3f(Float.POSITIVE_INFINITY);
        var max = new Vector3f(Float.NEGATIVE_INFINITY);
        for (var f : faces) {
            for (var p : List.of(f.a, f.b, f.c, f.d)) {
                min.min(p);
                max.max(p);
            }
        }
        float extent = Math.max(max.x - min.x, Math.max(max.y - min.y, max.z - min.z));
        float iconScale = .9f / extent;
        float origin = !material.inventory && source.width() % 2 == 0 ? 1 : .5f;
        var center = new Vector3f(min).lerp(max, .5f);
        center.y = min.y;
        float angle = (float) Math.toRadians(180 - material.facing.toYRot());
        var quads = new ArrayList<BakedQuad>();
        var sink = new QuadBakingVertexConsumer(quads::add);
        sink.setSprite(material.sprite);
        sink.setShade(true);
        sink.setTintIndex(-1);
        for (var face : faces) {
            var normal = new Vector3f(face.b).sub(face.a).cross(new Vector3f(face.d).sub(face.a));
            if (normal.lengthSquared() < 1e-12f) continue;
            normal.normalize();
            var axis = Direction.getNearest(normal.x, normal.y, normal.z).getAxis();
            normal.rotateY(angle);
            sink.setDirection(Direction.getNearest(normal.x, normal.y, normal.z));
            for (var point : List.of(face.a, face.b, face.c, face.d)) {
                var p = new Vector3f(point).sub(center);
                // Fit texture coordinates inside the sprite without changing the world's geometry.
                float u = .5f + (axis == Direction.Axis.X ? p.z : p.x) * iconScale;
                float v = axis == Direction.Axis.Y ? .5f + p.z * iconScale : 1 - p.y * iconScale;
                if (material.inventory) p.mul(iconScale);
                p.rotateY(angle).add(origin, 0, origin);
                sink.vertex(p.x, p.y, p.z).color(255, 255, 255, 255)
                        .uv(material.sprite.getU(u * 15 + .5), material.sprite.getV(v * 15 + .5))
                        .normal(normal.x, normal.y, normal.z).endVertex();
            }
        }
        var culled = new EnumMap<Direction, List<BakedQuad>>(Direction.class);
        for (var side : Direction.values()) culled.put(side, List.of());
        return new SimpleBakedModel(quads, culled, true, true, true, material.sprite, template.getTransforms(), ItemOverrides.EMPTY);
    }

    private CrystalModels() {}
}
