package org.brahypno.maledict.network;

import net.minecraft.world.entity.projectile.AbstractArrow;
import org.brahypno.maledict.network.clientbound.BossBarStylePacket;
import org.brahypno.maledict.network.clientbound.AfterglowPacket;
import org.brahypno.maledict.common.beacon.BeaconPowers;
import org.brahypno.maledict.network.clientbound.DelayedVitalsPacket;
import org.brahypno.maledict.network.clientbound.MelancholiaAdaptationPacket;
import org.brahypno.maledict.client.item.curio.melancholia.MelancholiaAdaptationEffects;
import org.brahypno.maledict.client.entity.weepingWither.ReliquarySummonEffects;
import org.brahypno.maledict.client.ritual.soulbinding.SoulbindingEffects;
import org.brahypno.maledict.network.clientbound.ReliquarySummonPacket;
import org.brahypno.maledict.network.clientbound.SoulbindingEffectPacket;
import org.brahypno.maledict.network.clientbound.ItemTooltipConfigPacket;
import org.brahypno.maledict.network.clientbound.BestialObsessionPacket;
import org.brahypno.maledict.client.item.weapon.antimony.BestialObsessionOverlay;
import org.brahypno.maledict.client.item.weapon.antimony.GloamAntimonyTooltip;
import org.brahypno.maledict.network.clientbound.RottenBoneEscapePacket;
import org.brahypno.maledict.network.clientbound.StarwaterRoundPacket;
import org.brahypno.maledict.network.clientbound.PitchBlackTowerStaffBeamPacket;
import org.brahypno.maledict.client.item.weapon.pitchblacktower.PitchBlackTowerStaffEffects;
import org.brahypno.maledict.common.item.curio.starwater.StarwaterTracking;
import org.brahypno.maledict.client.item.curio.rottenbone.RottenBoneVortex;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.brahypno.maledict.network.clientbound.IncursusRiftSkillPacket;
import org.brahypno.maledict.network.clientbound.IncursusAltarPacket;
import org.brahypno.maledict.network.clientbound.IncursusSlashPacket;
import org.brahypno.maledict.network.serverbound.InfuseSpiritPacket;
import org.brahypno.maledict.network.clientbound.ProjectileReflectionPacket;
import org.brahypno.maledict.network.serverbound.RadialAttackPacket;
import org.brahypno.maledict.network.clientbound.VicissitudeEffectPacket;
import org.brahypno.maledict.network.clientbound.WellTravelPacket;
import org.brahypno.maledict.network.clientbound.WisdomBlackoutPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.network.clientbound.LoverAxeHitPacket;
import org.brahypno.maledict.network.clientbound.MaidVoicePacket;
import org.brahypno.maledict.network.clientbound.OpenLightfallCodexPacket;
import org.brahypno.maledict.client.item.weapon.lover.LoverAxeHitEffects;
import org.brahypno.maledict.client.item.codex.LightfallCodex;
import org.brahypno.maledict.common.ritual.soulbinding.Soulbinding;
import net.neoforged.neoforge.network.PacketDistributor;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusSwingReach;
import org.brahypno.maledict.common.item.weapon.incursus.rift.RiftMode;
import org.brahypno.maledict.compat.maid.MaledictMaidIntegration;
import org.brahypno.maledict.compat.maid.client.MaledictMaidVoiceClient;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import org.brahypno.maledict.client.item.weapon.incursus.IncursusBladeSlashEffects;
import org.brahypno.maledict.client.item.weapon.incursus.IncursusBladeClientEvents;
import org.brahypno.maledict.client.item.weapon.incursus.altar.IncursusAltarEffects;
import org.brahypno.maledict.client.item.weapon.incursus.rift.IncursusRiftClientManager;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public final class MaledictNetwork {
    /**
     * 3 -> 4: 两条与神侵恶刃视觉相关的报文变了形状。
     *
     * <p>{@code IncursusSlashPacket} 重新带上挥砍者的实体 id 与单次种子：腰环要跟着挥砍者走，
     * 八瓣也要在每个客户端上形状一致。{@code IncursusRiftSkillPacket} 是新增的，
     * 承载原本由 Malum 自己生成的三套裂隙布局（飞腾旋斩、强化上挑、隐藏锋刃连斩）。
     *
     * <p>版本号同时是握手校验：形状变了却沿用旧号，会让旧客户端在解包时炸掉。
     *
     * <p>4 -> 5: 新增 {@code OpenLightfallCodexPacket}（坠光秘典开屏）。1.8.2 的两本 Malum 全典都是
     * 客户端本地开屏，但本模组的法典要等「已学会拘魂仪式」这个只存在于服务端的状态，必须走一趟报文。
     *
     * <p>5 -> 6: 新增 {@code MaidVoicePacket}（弃约之刃的女仆语音）。它照搬 1.20.1 的独立报文，
     * 只发给动手的那一名玩家：TLM 的音色包音频在客户端才解析得出来，服务端既不知道有没有这段音频，
     * 也不该让附近玩家都听见。TLM 缺席时这里只登记一个空处理器（客户端那侧还会再过一道
     * {@code ModList} 闸门），不会出现"注册了一半"的通道。
     *
     * <p>6 -> 7: {@code IncursusSlashPacket} 的倍率换成了这一刀的<b>伤害半径</b>，并新增结算时的
     * 蓄力：半径决定腰环大小（画出来的圈就是打得到的圈），蓄力只压薄厚与收尾。两个字段都改了，
     * 沿用旧号会让旧客户端解错包。
     *
     * <p>7 -> 8: {@code LoverAxeHitPacket} 携带斧头种类和攻击者的朝向，用于绘制双重斩击。
     * <p>8 -> 9: 新增抑郁符文的受击环纹报文。
     * <p>9 -> 10: 新增倒置圣物匣祭坛的召唤演出报文。
     * <p>10 -> 11: 新增朽骨符文的脱险特效报文。
     * <p>11 -> 12: 新增镜水映星的下一发轮次同步。
     * <p>12 -> 13: 新增漆黑之塔的分段光束状态、交点与停止报文。
     * <p>13 -> 14: 新增腐枯信标余辉留存速度同步。
     * <p>14 -> 15: 新增拘魂仪式完成和精魂入器的特效报文。
     * <p>15 -> 16: 灌注请求只携带菜单修订、槽位及操作，另同步服务端成长价格。
     * <p>16 -> 17: 同步黯辉锑配置与兽性的执迷当前连击。
     * <p>17 -> 18: 新增神侵恶刃精魂祭坛的演出报文。
     * <p>18 -> 19: 祭坛演出同步恋人之斧配方标记和成品实体 ID。
     * <p>19 -> 20: 新增兽性爪痕、堕落裂纹、神侵黑洞及弓箭尾迹与穿墙同步。
     * <p>20 -> 21: 召唤印记的仪式阵与成功凝实同步。
     * <p>21 -> 22: 灵肉析离、腐枯侵蚀与驱役血肉的特效同步。
     * <p>22 -> 23: 飞腾空中连跳请求与确认。
     */
    private static final String PROTOCOL = "23";

    /**
     * 隐藏锋刃裂隙的广播半径；与客户端 {@code IncursusRiftClientManager} 的绘制视距保持一致。
     */
    private static final double RIFT_BROADCAST_RADIUS = 96.0;
    private static final AtomicLong RIFT_SEEDS = new AtomicLong();

    public static void register(IEventBus modBus) {
        modBus.addListener(MaledictNetwork::registerPayloads);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar(PROTOCOL);
        registrar.playBidirectional(AscensionJumpPacket.TYPE, AscensionJumpPacket.CODEC, AscensionJumpPacket::handle);
        registrar.playToClient(DisjunctionPacket.TYPE, DisjunctionPacket.CODEC, DisjunctionPacket::handle);
        registrar.playToClient(ErosionPacket.TYPE, ErosionPacket.CODEC, ErosionPacket::handle);
        registrar.playToClient(InvocationPacket.TYPE, InvocationPacket.CODEC, InvocationPacket::handle);
        registrar.playToClient(BowFlightPacket.TYPE, BowFlightPacket.CODEC, BowFlightPacket::handle);
        registrar.playToClient(IncursusCollapsePacket.TYPE, IncursusCollapsePacket.CODEC, IncursusCollapsePacket::handle);
        registrar.playToClient(FallenCollapsePacket.TYPE, FallenCollapsePacket.CODEC, FallenCollapsePacket::handle);
        registrar.playToClient(BestialClawPacket.TYPE, BestialClawPacket.CODEC, BestialClawPacket::handle);
        registrar.playToClient(AmalgamPalettePacket.TYPE, AmalgamPalettePacket.CODEC,
                (packet, context) -> org.brahypno.maledict.client.AmalgamColors.apply(packet));
        registrar.playToClient(YaldabaothSkyPacket.TYPE, YaldabaothSkyPacket.CODEC,
                (packet, context) -> org.brahypno.maledict.client.realm.BlightedRealmClientEvents.setYaldabaothSky(packet.enabled()));
        registrar.playToClient(WellTravelPacket.TYPE, WellTravelPacket.STREAM_CODEC, WellTravelPacket::handle);
        registrar.playToServer(RadialAttackPacket.TYPE, RadialAttackPacket.STREAM_CODEC, RadialAttackPacket::handle);
        registrar.playToServer(InfuseSpiritPacket.TYPE, InfuseSpiritPacket.STREAM_CODEC, InfuseSpiritPacket::handle);
        IPayloadHandler<ItemTooltipConfigPacket> tooltipConfigHandler = (packet, context) -> {};
        IPayloadHandler<BestialObsessionPacket> obsessionHandler = (packet, context) -> {};
        if (FMLEnvironment.dist == Dist.CLIENT) {
            tooltipConfigHandler = (packet, context) -> context.enqueueWork(() -> {
                IncursusBladeClientEvents.setServerCurves(packet.curves());
                GloamAntimonyTooltip.setServerSettings(packet.antimony());
            });
            obsessionHandler = (packet, context) -> context.enqueueWork(() -> BestialObsessionOverlay.accept(packet.step()));
        }
        registrar.playToClient(ItemTooltipConfigPacket.TYPE, ItemTooltipConfigPacket.STREAM_CODEC, tooltipConfigHandler);
        registrar.playToClient(BestialObsessionPacket.TYPE, BestialObsessionPacket.STREAM_CODEC, obsessionHandler);
        registrar.playToClient(VicissitudeEffectPacket.TYPE, VicissitudeEffectPacket.STREAM_CODEC, VicissitudeEffectPacket::handle);
        registrar.playToClient(DelayedVitalsPacket.TYPE, DelayedVitalsPacket.STREAM_CODEC, DelayedVitalsPacket::handle);
        registrar.playToClient(AfterglowPacket.TYPE, AfterglowPacket.STREAM_CODEC,
                (packet, context) -> context.enqueueWork(() -> context.player().getPersistentData()
                        .putInt(BeaconPowers.AFTERGLOW_RATE, packet.rate())));
        registrar.playToClient(StarwaterRoundPacket.TYPE, StarwaterRoundPacket.STREAM_CODEC,
                (packet, context) -> context.enqueueWork(() -> StarwaterTracking.setNextTracks(context.player(), packet.nextTracks())));
        IPayloadHandler<PitchBlackTowerStaffBeamPacket> towerHandler = (packet, context) -> {};
        if (FMLEnvironment.dist == Dist.CLIENT) {
            towerHandler = (packet, context) -> context.enqueueWork(() -> PitchBlackTowerStaffEffects.accept(packet));
        }
        registrar.playToClient(PitchBlackTowerStaffBeamPacket.TYPE, PitchBlackTowerStaffBeamPacket.STREAM_CODEC, towerHandler);
        IPayloadHandler<MelancholiaAdaptationPacket> melancholiaHandler = (packet, context) -> {};
        if (FMLEnvironment.dist == Dist.CLIENT) {
            melancholiaHandler = (packet, context) -> context.enqueueWork(() -> MelancholiaAdaptationEffects.show(packet));
        }
        registrar.playToClient(MelancholiaAdaptationPacket.TYPE, MelancholiaAdaptationPacket.STREAM_CODEC, melancholiaHandler);
        IPayloadHandler<ReliquarySummonPacket> reliquaryHandler = (packet, context) -> {};
        if (FMLEnvironment.dist == Dist.CLIENT) {
            reliquaryHandler = (packet, context) -> context.enqueueWork(() -> ReliquarySummonEffects.start(packet));
        }
        registrar.playToClient(ReliquarySummonPacket.TYPE, ReliquarySummonPacket.STREAM_CODEC, reliquaryHandler);
        IPayloadHandler<RottenBoneEscapePacket> rottenBoneHandler = (packet, context) -> {};
        if (FMLEnvironment.dist == Dist.CLIENT) {
            rottenBoneHandler = (packet, context) -> context.enqueueWork(() -> RottenBoneVortex.spawn(packet));
        }
        registrar.playToClient(RottenBoneEscapePacket.TYPE, RottenBoneEscapePacket.STREAM_CODEC, rottenBoneHandler);
        IPayloadHandler<SoulbindingEffectPacket> soulbindingHandler = (packet, context) -> {};
        if (FMLEnvironment.dist == Dist.CLIENT) {
            soulbindingHandler = (packet, context) -> context.enqueueWork(() -> SoulbindingEffects.spawn(packet));
        }
        registrar.playToClient(SoulbindingEffectPacket.TYPE, SoulbindingEffectPacket.STREAM_CODEC, soulbindingHandler);
        registrar.playToClient(BossBarStylePacket.TYPE, BossBarStylePacket.STREAM_CODEC, BossBarStylePacket::handle);
        registrar.playToClient(ProjectileReflectionPacket.TYPE, ProjectileReflectionPacket.STREAM_CODEC, ProjectileReflectionPacket::handle);
        registrar.playToClient(WisdomBlackoutPacket.TYPE, WisdomBlackoutPacket.STREAM_CODEC, WisdomBlackoutPacket::handle);
        // 服务端只注册协议与编解码器；客户端分支才解析粒子处理器。
        IPayloadHandler<IncursusSlashPacket> slashHandler = (packet, context) -> {};
        if (FMLEnvironment.dist == Dist.CLIENT) {
            slashHandler = (packet, context) -> context.enqueueWork(() -> IncursusBladeSlashEffects.spawn(packet));
        }
        registrar.playToClient(IncursusSlashPacket.TYPE, IncursusSlashPacket.STREAM_CODEC, slashHandler);
        IPayloadHandler<IncursusAltarPacket> altarHandler = (packet, context) -> {};
        if (FMLEnvironment.dist == Dist.CLIENT) {
            altarHandler = (packet, context) -> context.enqueueWork(() -> IncursusAltarEffects.receive(packet));
        }
        registrar.playToClient(IncursusAltarPacket.TYPE, IncursusAltarPacket.STREAM_CODEC, altarHandler);
        IPayloadHandler<LoverAxeHitPacket> loverAxeHandler = (packet, context) -> {};
        if (FMLEnvironment.dist == Dist.CLIENT) {
            loverAxeHandler = (packet, context) -> context.enqueueWork(() -> LoverAxeHitEffects.spawn(packet));
        }
        registrar.playToClient(LoverAxeHitPacket.TYPE, LoverAxeHitPacket.STREAM_CODEC, loverAxeHandler);
        IPayloadHandler<IncursusRiftSkillPacket> riftHandler = (packet, context) -> {};
        if (FMLEnvironment.dist == Dist.CLIENT) {
            riftHandler = (packet, context) -> context.enqueueWork(() -> IncursusRiftClientManager.addSkill(packet));
        }
        registrar.playToClient(IncursusRiftSkillPacket.TYPE, IncursusRiftSkillPacket.STREAM_CODEC, riftHandler);
        IPayloadHandler<OpenLightfallCodexPacket> codexHandler = (packet, context) -> {};
        if (FMLEnvironment.dist == Dist.CLIENT) {
            codexHandler = (packet, context) -> context.enqueueWork(
                    () -> LightfallCodex.openCodexViaItem(packet.knowsSoulbinding()));
        }
        registrar.playToClient(OpenLightfallCodexPacket.TYPE, OpenLightfallCodexPacket.STREAM_CODEC, codexHandler);
        IPayloadHandler<MaidVoicePacket> maidVoiceHandler = (packet, context) -> {};
        if (FMLEnvironment.dist == Dist.CLIENT) {
            // 女仆语音：先确认 TLM 在场，再去碰它的客户端类。这条闸门不能省——客户端可能没装
            // TLM，而 {@code MaledictMaidVoiceClient} 一被解析就会要求它的类存在。
            maidVoiceHandler = (packet, context) -> context.enqueueWork(() -> {
                if (ModList.get().isLoaded(MaledictMaidIntegration.MAID_MOD_ID)) {
                    MaledictMaidVoiceClient.play(packet);
                }
            });
        }
        registrar.playToClient(MaidVoicePacket.TYPE, MaidVoicePacket.STREAM_CODEC, maidVoiceHandler);
    }

    public static void sendRadialAttack() {
        PacketDistributor.sendToServer(new RadialAttackPacket());
    }

    /**
     * 除实体 id 之外还带一份世界坐标：追踪玩家与挥砍者本人都有这个实体，但实体会在被追踪的
     * 客户端上短暂缺席（区块未加载、刚重生），那一帧就退回服务端下发的腰部坐标。
     *
     * <p>{@code radius} 是这一次挥砍的伤害半径，客户端照它画腰环：范围同步的唯一来源。
     * {@code charge} 只影响薄厚与收尾，客户端不能自己读（{@code attackStrengthTicker} 不同步，
     * 而且服务端结算完就把它清零了），所以必须跟着报文走。两者都在这里先过一道闸：
     * 坏值不进网络，客户端那道闸只防别人改包。
     */
    public static void sendIncursusSlash(ServerPlayer player, double radius, float charge) {
        float settledCharge = Float.isFinite(charge) ? Mth.clamp(charge, 0.0f, 1.0f) : 1.0f;
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player,
                new IncursusSlashPacket(player.getId(),
                        IncursusSwingReach.centerOf(player),
                        (float) IncursusSwingReach.clampRadius(radius),
                        settledCharge,
                        player.getRandom().nextLong()));
    }

    /**
     * 飞腾两种模式：看得见施法者的客户端就看得到裂隙。
     */
    public static void sendIncursusRiftSkill(
            ServerPlayer owner, RiftMode mode, Vec3 center, Vec3 direction,
            float baseAngle, boolean mirrored) {
        IncursusRiftSkillPacket packet = riftSkillPacket(owner, mode, center, direction, baseAngle, mirrored);
        if (packet == null) {
            return;
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(owner, packet);
    }

    /**
     * 隐藏锋刃：连斩可能由远处的飞镰触发，按效果中心广播。
     *
     * <p>{@code sendToPlayersNear} 已经包含范围内的施法者本人，所以不能再补一条发给本人，
     * 否则同一次连斩叠两份裂隙。
     */
    public static void sendIncursusRiftSkillNear(
            ServerPlayer owner, RiftMode mode, Vec3 center, Vec3 direction,
            float baseAngle, boolean mirrored) {
        IncursusRiftSkillPacket packet = riftSkillPacket(owner, mode, center, direction, baseAngle, mirrored);
        if (packet == null) {
            return;
        }
        PacketDistributor.sendToPlayersNear(
                owner.serverLevel(), null,
                packet.center().x, packet.center().y, packet.center().z,
                RIFT_BROADCAST_RADIUS, packet);
    }

    private static IncursusRiftSkillPacket riftSkillPacket(
            ServerPlayer owner, RiftMode mode, Vec3 center, Vec3 direction,
            float baseAngle, boolean mirrored) {
        if (mode == null || mode == RiftMode.MELEE_RING
                || !isFinite(center) || !Float.isFinite(baseAngle)) {
            return null;
        }
        return new IncursusRiftSkillPacket(
                mode, owner.getId(), center, horizontalDirection(owner, direction),
                baseAngle, mirrored, nextRiftSeed(owner));
    }

    /**
     * 方向只用于朝向，以及强化飞腾那个随长度缩放的纵向间距，所以长度保持原样。
     *
     * <p>只有退化到近似水平零向量时才按玩家朝向补一个单位向量：抬头/低头到极限时
     * {@code getLookAngle().multiply(1, 0, 1)} 会变成零向量，原版 Malum 在这种输入下
     * 会算出 NaN 的刀面，这里给一个良定义的替代。
     */
    private static Vec3 horizontalDirection(ServerPlayer owner, Vec3 direction) {
        double x = direction == null ? 0.0 : direction.x;
        double y = direction == null ? 0.0 : direction.y;
        double z = direction == null ? 0.0 : direction.z;
        double horizontal = Math.sqrt(x * x + z * z);
        if (Double.isFinite(horizontal) && Double.isFinite(y) && horizontal >= 1.0E-4) {
            return new Vec3(x, y, z);
        }
        double yaw = Math.toRadians(owner.getYRot());
        return new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
    }

    private static boolean isFinite(Vec3 vector) {
        return vector != null
                && Double.isFinite(vector.x) && Double.isFinite(vector.y) && Double.isFinite(vector.z);
    }

    /**
     * 单次效果的种子。刻意不碰世界或玩家的随机流：一条视觉通知不该改变其它逻辑抽到的数。
     */
    private static long nextRiftSeed(ServerPlayer owner) {
        return owner.getId() * 0x9E3779B97F4A7C15L
                + owner.level().getGameTime()
                + RIFT_SEEDS.incrementAndGet();
    }

    /** One notification after the entire damage probe, including fallback and lethal hits. */
    public static void sendLoverAxeHit(Player attacker, LivingEntity target, boolean loverAxe) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(attacker,
                new LoverAxeHitPacket(target.getId(), target.position().add(0, target.getBbHeight() * 0.5, 0),
                        Mth.clamp(target.getBbWidth() * 0.5F + 0.3F, 0.5F, 1.4F),
                        loverAxe, attacker.getYRot()));
    }

    public static void sendProjectileReflection(net.minecraft.world.entity.projectile.Projectile projectile) {
        PacketDistributor.sendToPlayersTrackingEntity(projectile, ProjectileReflectionPacket.of(projectile));
    }


    public static void sendInfuseSpirit(InfuseSpiritPacket packet) {
        PacketDistributor.sendToServer(packet);
    }

    public static void sendBestialObsession(ServerPlayer player, int step) {
        PacketDistributor.sendToPlayer(player, new BestialObsessionPacket(step));
    }

    /** One shot boss presentation event for a single tracking player. */
    public static void sendEffect(ServerPlayer player, VicissitudeEffectPacket packet) {
        PacketDistributor.sendToPlayer(player, packet);
    }

    /** 延迟池：入队、清零、低频校正、进世界时各发一次，不逐 tick 发。 */
    public static void sendDelayedVitals(ServerPlayer player, float pendingDamage, float pendingHeal) {
        PacketDistributor.sendToPlayer(player,
                     new DelayedVitalsPacket(pendingDamage, pendingHeal));
    }

    public static void sendMelancholiaAdaptation(ServerPlayer wearer, DamageSource source, float multiplier) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(wearer, MelancholiaAdaptationPacket.of(wearer, source, multiplier));
    }

    public static void sendIncursusAltar(ServerLevel level, IncursusAltarPacket packet) {
        Vec3 center = Vec3.atCenterOf(packet.altar());
        PacketDistributor.sendToPlayersNear(level, null, center.x, center.y, center.z, 48, packet);
    }

    public static void sendReliquarySummon(ServerLevel level, BlockPos altar, int witherId, boolean hasCoffin) {
        PacketDistributor.sendToPlayersNear(level, null, altar.getX() + 0.5, altar.getY() + 2.0, altar.getZ() + 0.5,
                48, new ReliquarySummonPacket(altar, witherId, hasCoffin));
    }

    public static void sendRottenBoneEscape(LivingEntity wearer, Vec3 origin) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(wearer,
                new RottenBoneEscapePacket(wearer.getId(), origin, wearer.position()));
    }

    public static void sendSoulbindingRite(ServerLevel level, Vec3 crown, boolean soulwood) {
        sendSoulbindingEffect(level, crown, new SoulbindingEffectPacket(crown, soulwood, null));
    }

    public static void sendSoulbindingCapture(ServerPlayer player, LivingEntity target) {
        var capture = new SoulbindingEffectPacket.Capture(target.getId(), player.getId(), target.getType(),
                target.getBbHeight(), target.yBodyRot, player.position());
        sendSoulbindingEffect(player.serverLevel(), player.position(),
                new SoulbindingEffectPacket(target.position(), true, capture));
    }

    private static void sendSoulbindingEffect(ServerLevel level, Vec3 center, SoulbindingEffectPacket packet) {
        PacketDistributor.sendToPlayersNear(level, null, center.x, center.y, center.z, 48, packet);
    }

    public static void sendStarwaterRound(ServerPlayer player, boolean nextTracks) {
        PacketDistributor.sendToPlayer(player, new StarwaterRoundPacket(nextTracks));
    }

    public static void sendAfterglow(ServerPlayer player, int rate) {
        PacketDistributor.sendToPlayer(player, new AfterglowPacket(rate));
    }

    public static void sendPitchBlackTowerStaffBeam(ServerPlayer caster, PitchBlackTowerStaffBeamPacket packet) {
        if (caster.connection != null) {
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, packet);
        }
    }

    /** 血条皮肤：入队补发、阶段切换、离队清映射时各发一次。{@code style} 为 -1 表示删除映射。 */
    public static void sendBossBarStyle(ServerPlayer player, UUID bar, int style) {
        PacketDistributor.sendToPlayer(player,
                     new BossBarStylePacket(bar, style));
    }

    public static void sendWisdomBlackout(ServerPlayer player, int ticks) {
        PacketDistributor.sendToPlayer(player, new WisdomBlackoutPacket(ticks));
    }

    /**
     * 坠光秘典：把「已学会拘魂仪式」一并发过去，虚空页的可见性由它决定。
     *
     * <p>1.20.1 里这个参数来自 {@code Soulbinding.knows(player)}；1.21 的签名收 {@link ServerPlayer}，
     * 调用点本来就只在服务端的 {@code Item#use} 分支里。
     */
    public static void openLightfallCodex(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player,
                new OpenLightfallCodexPacket(Soulbinding.knows(player)));
    }

    /**
     * 弃约之刃的女仆语音：一条报文、一个收件人。
     *
     * <p>音色包音频是客户端资源，服务端只负责把「哪一段、哪一包、在哪」告诉动手的那一名玩家；
     * 附近玩家听不到，因为这句话是女仆对被杀的回应，不是环境音。
     */
    public static void sendMaidVoice(ServerPlayer player, ResourceLocation sound, String soundPack, Vec3 pos) {
        PacketDistributor.sendToPlayer(player, new MaidVoicePacket(sound, soundPack, pos.x, pos.y, pos.z));
    }

    private MaledictNetwork() {
    }

    public static void sendYaldabaothSky(net.minecraft.server.level.ServerPlayer player, boolean enabled) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new YaldabaothSkyPacket(enabled));
    }

    public static void trackBowArrow(ServerPlayer viewer, BowFlightPacket packet) {
        PacketDistributor.sendToPlayer(viewer, packet);
    }

    public static void sendBowPassage(AbstractArrow arrow, BowFlightPacket packet) {
        PacketDistributor.sendToPlayersTrackingEntity(arrow, packet);
    }

    public static void sendBestialClaw(ServerLevel level, BestialClawPacket packet) {
        Vec3 at = packet.anchor();
        PacketDistributor.sendToPlayersNear(level, null, at.x, at.y, at.z, 40, packet);
    }

    public static void sendIncursusCollapse(ServerLevel level, LivingEntity victim) {
        Vec3 center = victim.getBoundingBox().getCenter();
        float radius = Mth.clamp(Math.max(victim.getBbHeight(), victim.getBbWidth()) * 0.64F, 1.5F, 4.5F);
        long seed = victim.getUUID().getLeastSignificantBits() ^ level.getGameTime();
        PacketDistributor.sendToPlayersNear(level, null, center.x, center.y, center.z, RIFT_BROADCAST_RADIUS,
                new IncursusCollapsePacket(victim.getId(), center, radius, seed));
    }

    public static void sendFallenCollapse(LivingEntity victim) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(victim, new FallenCollapsePacket(victim.getId()));
    }

    public static void sendInvocation(ServerLevel level, InvocationPacket packet) {
        BlockPos base = packet.base();
        PacketDistributor.sendToPlayersNear(level, null, base.getX() + .5, base.getY(), base.getZ() + .5, 48, packet);
    }

    public static void erosion(LivingEntity entity, ErosionPacket.Kind kind, Vec3 point, int value) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity,
                new ErosionPacket(kind, entity.getId(), point, value));
    }

    public static void trackErosion(ServerPlayer viewer, ErosionPacket packet) {
        PacketDistributor.sendToPlayer(viewer, packet);
    }

    public static void disjunction(LivingEntity caster, LivingEntity target, int duration) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster,
                new DisjunctionPacket(caster.getId(), target.getId(), caster.level().getGameTime(), duration));
    }

    public static void requestAscensionJump() {
        PacketDistributor.sendToServer(new AscensionJumpPacket());
    }
}
