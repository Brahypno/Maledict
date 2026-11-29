package org.brahypno.maledict.common.item.weapon.cankerbringer;

import com.sammy.malum.common.entity.nitrate.AbstractNitrateEntity;
import com.sammy.malum.common.entity.nitrate.VividNitrateEntity;
import com.sammy.malum.core.systems.spirit.type.SpiritLike;
import com.sammy.malum.registry.common.MalumParticles;
import com.sammy.malum.registry.common.MalumParticleEffectTypes;
import com.sammy.malum.registry.common.magic.MalumSpiritTypes;
import com.sammy.malum.visual_effects.SpiritLightSpecs;
import com.sammy.malum.visual_effects.networked.nitrate.NitrateImpactParticleEffectType;
import com.sammy.malum.visual_effects.networked.MalumNetworkedParticleEffectColorData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.brahypno.maledict.registry.MaledictEntities;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.particle.ParticleEffectSpawner;
import team.lodestar.lodestone.systems.particle.SimpleParticleOptions.ParticleSpritePicker;
import team.lodestar.lodestone.systems.particle.builder.AbstractParticleBuilder;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.LodestoneWorldParticle;

import java.awt.Color;
import java.util.List;
import java.util.function.Consumer;

/**
 * 孳疮者的射弹：沿用 Malum 硝酸弹的飞行与结算（无重力、命中即爆、DESTROY 破坏方块、voodoo 伤害），
 * 只把穿透上限换成每发随机 4–7 次爆炸。
 *
 * <p>每次爆炸之后，爆炸半径内没被炸掉的方块会被 {@link CankerScar} 沿嬗变树推进一级。
 * Malum 的 {@code onHit} 里 {@code timesExploded++ >= getMaxPierce()} 决定本次命中爆炸后是否消散，
 * 所以把上限设成「爆炸次数 - 1」正好得到 N 次爆炸；次数进同步数据，客户端与服务器用同一个数。
 *
 * <p>飞行粒子照搬耀艳硝石的七彩循环，命中特效每次随机挑一个精魂的配色。
 */
public final class CankerbringerShotEntity extends AbstractNitrateEntity {
    private static final EntityDataAccessor<Integer> DATA_EXPLOSIONS =
            SynchedEntityData.defineId(CankerbringerShotEntity.class, EntityDataSerializers.INT);
    /**
     * 彩蛋标记：只切换客户端外观，不参与任何结算。
     */
    private static final EntityDataAccessor<Boolean> DATA_FOX_EGG =
            SynchedEntityData.defineId(CankerbringerShotEntity.class, EntityDataSerializers.BOOLEAN);
    private static final String EXPLOSIONS_TAG = "maledict:explosions";
    private static final String FOX_EGG_TAG = "maledict:fox";

    private static final int MIN_EXPLOSIONS = 4;
    private static final int MAX_EXPLOSIONS = 7;
    public static final float EXPLOSION_RADIUS = 2.25F;
    /** 飞行灵光的放大倍率：轨迹加粗，但仍是光。 */
    private static final float LIGHT_SCALE = 1.9F;
    /** 尾迹的雾气颜色：烟尘贴图染白后读起来是气雾而不是烟。 */
    private static final Color MIST_COLOR = new Color(242, 242, 246);

    /**
     * 命中特效的候选配色：Malum 的九种精魂各一档，惰性初始化，避开早于注册期的类初始化。
     */
    private static List<SpiritLike> impactSpiritTypes;

    public CankerbringerShotEntity(EntityType<? extends CankerbringerShotEntity> type, Level level) {
        super(type, level);
    }

    public CankerbringerShotEntity(LivingEntity owner, Level level) {
        this(owner, level, false);
    }

    /**
     * @param foxEgg 彩蛋标记：物品被命名为「飞狐」/「Fox Pounce」时射出的那发，只有外观不同。
     */
    public CankerbringerShotEntity(LivingEntity owner, Level level, boolean foxEgg) {
        super(MaledictEntities.CANKERBRINGER_SHOT.get(), owner, level);
        getEntityData().set(DATA_EXPLOSIONS,
                            MIN_EXPLOSIONS + this.random.nextInt(MAX_EXPLOSIONS - MIN_EXPLOSIONS + 1));
        getEntityData().set(DATA_FOX_EGG, foxEgg);
    }

    private static List<SpiritLike> impactSpiritTypes() {
        if (impactSpiritTypes == null) {
            impactSpiritTypes = List.of(
                    MalumSpiritTypes.SACRED_SPIRIT,
                    MalumSpiritTypes.WICKED_SPIRIT,
                    MalumSpiritTypes.ARCANE_SPIRIT,
                    MalumSpiritTypes.ELDRITCH_SPIRIT,
                    MalumSpiritTypes.AERIAL_SPIRIT,
                    MalumSpiritTypes.AQUEOUS_SPIRIT,
                    MalumSpiritTypes.EARTHEN_SPIRIT,
                    MalumSpiritTypes.INFERNAL_SPIRIT,
                    MalumSpiritTypes.UMBRAL_SPIRIT);
        }
        return impactSpiritTypes;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_EXPLOSIONS, MIN_EXPLOSIONS);
        builder.define(DATA_FOX_EGG, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt(EXPLOSIONS_TAG, getExplosions());
        tag.putBoolean(FOX_EGG_TAG, isFoxEgg());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains(EXPLOSIONS_TAG)) {
            getEntityData().set(DATA_EXPLOSIONS,
                                Mth.clamp(tag.getInt(EXPLOSIONS_TAG), MIN_EXPLOSIONS, MAX_EXPLOSIONS));
        }
        getEntityData().set(DATA_FOX_EGG, tag.getBoolean(FOX_EGG_TAG));
    }

    public int getExplosions() {
        return getEntityData().get(DATA_EXPLOSIONS);
    }

    /**
     * 彩蛋外观是否生效；结算里没有任何一处读它。
     */
    public boolean isFoxEgg() {
        return getEntityData().get(DATA_FOX_EGG);
    }

    @Override
    protected void onHit(HitResult result) {
        boolean consumesOne = !this.fadingAway;
        super.onHit(result);
        if (consumesOne && !this.level().isClientSide) {
            CankerScar.scar(this.level(), this.blockPosition(), EXPLOSION_RADIUS);
        }
    }

    @Override
    public int getMaxPierce() {
        return Math.max(0, getExplosions() - 1);
    }

    @Override
    public float getExplosionRadius() {
        return EXPLOSION_RADIUS;
    }

    @Override
    public NitrateImpactParticleEffectType getImpactParticleEffect() {
        return MalumParticleEffectTypes.ETHERIC_NITRATE_IMPACT;
    }

    /**
     * 每次命中（也就是每次爆炸）随机挑一种精魂配色，不再固定用邪恶精魂。
     */
    @Override
    public MalumNetworkedParticleEffectColorData getImpactParticleEffectColor() {
        List<SpiritLike> palette = impactSpiritTypes();
        return new MalumNetworkedParticleEffectColorData(palette.get(this.random.nextInt(palette.size())));
    }

    /**
     * 飞行粒子：七彩灵光放大一档，再叠回三层雾状粒子。
     *
     * <p>雾用的是烟尘贴图（{@code STRANGE_SMOKE}），但颜色从 Malum 的深灰换成近白，
     * 并且透明度更低、体积更大，所以读起来是气雾而不是烟。配色不参与虹彩，避免糊成脏色。
     */
    @OnlyIn(Dist.CLIENT)
    @Override
    public void spawnParticles() {
        Color color = rainbow(this, 0.0F);
        Vec3 norm = this.getDeltaMovement().normalize().scale(0.05F);
        ParticleEffectSpawner lightSpecs = SpiritLightSpecs.spiritLightSpecs(
                this.level(), this.position(),
                ColorParticleData.create(color, color).setEasing(Easing.SINE_IN_OUT).setCoefficient(0.9F).build());
        lightSpecs.getBuilder()
                .multiplyLifetime(1.5F)
                .setMotion(norm)
                .modifyData(AbstractParticleBuilder::getScaleData, data -> data.multiplyValue(LIGHT_SCALE));
        lightSpecs.getBloomBuilder()
                .multiplyLifetime(1.5F)
                .setMotion(norm)
                .modifyData(AbstractParticleBuilder::getScaleData, data -> data.multiplyValue(LIGHT_SCALE));
        lightSpecs.spawnParticles();

        float scalar = this.age > 1190 ? 1.0F - (float) (this.age - 1200 + 10) / 10.0F : 1.0F;
        if (this.age < 5) {
            scalar = (float) this.age / 5.0F;
        }
        for (int i = 0; i < 3; i++) {
            int lifetime = (int) ((float) RandomHelper.randomBetween(this.random, 60, 80) * (1.0F - (float) i / 3.0F));
            SpinParticleData spinData = SpinParticleData.createRandomDirection(
                            this.random, 0.0F, RandomHelper.randomBetween(this.random, 0.0F, 0.4F), 0.0F)
                    .randomSpinOffset(this.random)
                    .build();
            Consumer<LodestoneWorldParticle> behavior = p -> p.setParticleSpeed(p.getParticleSpeed().scale(0.98F));
            WorldParticleBuilder.create(MalumParticles.STRANGE_SMOKE)
                    .setTransparencyData(GenericParticleData.create(0.13F * scalar, 0.19F * scalar, 0.0F)
                                                                .setEasing(Easing.SINE_IN_OUT, Easing.SINE_IN)
                                                                .build())
                    .setSpinData(spinData)
                    .setScaleData(GenericParticleData.create(0.20F * scalar, 0.40F * scalar, 0.60F * scalar)
                                                           .setEasing(Easing.QUINTIC_OUT, Easing.SINE_IN)
                                                           .build())
                    .setColorData(ColorParticleData.create(MIST_COLOR, MIST_COLOR)
                                                    .setEasing(Easing.QUAD_OUT)
                                                    .setCoefficient(1.1F)
                                                    .build())
                    .setLifetime(Math.min(6 + this.age * 3, lifetime))
                    .setLifeDelay(1)
                    .enableNoClip()
                    .enableForcedSpawn()
                    .setSpritePicker(ParticleSpritePicker.WITH_AGE)
                    .addTickActor(behavior)
                    .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                    .spawn(this.level(), this.position().x, this.position().y, this.position().z);
        }
    }

    private static Color rainbow(CankerbringerShotEntity entity, float offset) {
        return VividNitrateEntity.COLOR_FUNCTION.apply(
                new VividNitrateEntity.ColorFunctionData(entity.level(), offset));
    }
}
