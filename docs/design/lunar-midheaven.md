# 月中天 · NeoForge 1.21.1

查验基线为 [Vivideru 的 Goety 3.2.3](https://github.com/Vivideru/Goety-3/tree/10e104de5c99ca37d5f6b0f2d93b48fc9a1532d2/src/main/java/com/Polarice3/Goety)，[发布文件 9668015](https://www.curseforge.com/minecraft/mc-mods/goety/files/9668015)。Curios 最低 9.5.1。开发客户端用 `runClient -PwithGoety`。升级时同时核对发布文件、版本门和以下两个调用点，再运行客户端验证。

* DarkWand 的 use 和 finishUsingItem 在 MagicResults 前发布可取消、可替换法术的 CastMagicEvent。该事件缺少成功结果和实付金额。ChangeSoulEnergyEvent.Loss 也早于扣款。只包围这两个主动入口对 MagicResults 的调用，以同一次调用中成功加入世界的原弹和灵魂余额差为准。SoulUse 与 decreaseSouls 都走折扣，复算会有取整误差。
* IOwned.ownedTick 减寿后调用 lifeSpanDamage。默认重置到 20 再造成 1 点饥饿伤害，SlimeServant 等却会调用 dismiss 后 discard。主动解除也调用 dismiss，移除事件无法区分来源。只包围寿命调用，实际死亡或丢弃才记录。普通战损走死亡事件，按实体去重。
* 按产物自动判定。跳过 ISummonSpell，收集同步入场、由玩家持有的 Projectile。每个媒介复制整组，保持玩家所有权并将原方向旋转到新目标。WaterHurtingProjectile.travel 另读私有加速度，公开 shoot 只写速度，存档也缺少该向量，故通过 Invoker 同步转向。SoulBolt 的死灵转换标记也需补传。
* 直接伤害按映现弹标记缩放一次。火焰、状态效果、后续生成的实体等独立伤害来源不一定携带标记。magic_bolt_focus 命中会生成 MagicGround。biting_focus 的尖牙、ghost_fire_focus 的阵列和 thunderbolt_focus 的直接雷击没有可复制的玩家投射物时跳过。后续版本需检查是否新增不可序列化的弹道状态。

弦月优先最早到期的可用悼影。实付 20 后剩 7，悼影用 5，余 2，生者跳过。剩 12 则两者各一次。生成失败保留额度、余额与悼影。首次成功开始 120 tick 共享冷却。用主世界游戏时间记录，死亡与重登保留到期时间。悼影只选准星下可见的敌对目标，生者使用自己的战斗目标。

## 客户端复验

运行 `gradlew runClient -PwithGoety -I tools/lunar-midheaven/client.gradle --no-configuration-cache`。脚本在 `build/veil-check/game` 新建平坦世界，用真实头槽、法杖、仆从和劫掠兽逐相施法。检查日志中 `[Veil] passed=12/12` 和该目录的截图。

用例将原法术消耗设为 20，冰刺用瞬发入口 use，其余直接调用 finishUsingItem。保留第 0 到第 1 相之间的共享冷却，其余独立场景重置冷却。第 6 相使用副手图腾。最后四次检查投射物入场取消、低余额、召唤和摘下头纱。伤害另看 impact 日志，无敌帧和残留范围攻击会影响同一目标的实际掉血量。
