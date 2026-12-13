# 月中天 · Forge 1.20.1

沿用 Maledict 1.21.1 的[月相与扣费规则](../mechanics/lunar-midheaven.md)。开发依赖为 [Goety 2.5.57.0](https://www.curseforge.com/minecraft/mc-mods/goety/files/8710866)，另核对过 [2.5.61.1](https://modrinth.com/mod/goety/version/a2sxG7G0) 的接口和调用点。升级时同时检查版本范围、施法入口和新增的寿命处理。

## Forge 适配

- `CastMagicEvent` 允许取消或换法术，触发时未知是否成功、实际花费多少。`ChangeSoulEnergyEvent.Loss` 同样早于扣款。因此只包围 `DarkWand.use` 与 `finishUsingItem` 内的四参数 `MagicResults`。按同次调用前后的余额差计算，避免折扣及舍入误差。开发环境和正式环境分别使用 Mojmap 和 SRG 方法名。
- `LivingDeathEvent` 处理普通战死和默认寿尽伤害。部分仆从寿尽会调用与主动遣散相同的移除方法，Forge 移除事件无法区分来源。Mixin 0.8.5 的注解处理器不支持在接口上注入，因此在覆盖 `lifeSpanDamage` 的仆从类返回时检查是否真的死亡或被丢弃。按实体去重。
- 只收集施法期间同步加入世界且归玩家所有的投射物。整组旋转位置、速度及 `AbstractHurtingProjectile` 的公开加速度，并补传 `SoulBolt` 的死灵转换标记。其他法术若有未序列化的私有状态，需单独核对。
- `IceSpear.onHitEntity` 只在服务端记录穿透过的实体。实测新月冰矛命中后，客户端会卡在 `AbstractArrow.tick` 的碰撞循环内。客户端通过 Forge 的 `ProjectileImpactEvent` 将穿透冰矛遇到的实体加入忽略集合。原弹和映现弹都需要此处理，服务端照常判定穿透和伤害。
- Goety 仅作为可选依赖。运行 `runData` 时加载以生成条件配方。物品和模型始终注册，未装 Goety 时不加载联动事件或注入。

## 客户端复验

测试和日常开发共用编译输出。运行中的开发客户端会按需加载类，重新编译前请先关闭该客户端。

运行 `gradlew runClient -PwithGoety -I tools/lunar-midheaven/client.gradle`。脚本在 `build/veil-check/game` 新建平坦世界，使用头槽、仆从和真实法杖，结束时输出 `[Veil] passed=12/12` 并退出。每轮截图保存在该目录。

原法术费用设为 20。第 0、1 相连续施法检查冷却，第 2 相检验悼影优先，第 6 相改用副手图腾。最后四次验证映现弹入场被取消、余额不足、召唤和摘下头纱。命中日志用于观察直接伤害，无敌帧和残留范围攻击会影响实际掉血。
