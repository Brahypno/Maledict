# Boss 血量与单击上限

| Boss | 首次生命池 | 单击上限 | 防御等级 |
| --- | --- | --- | --- |
| 第一化身 | 难度下限依次为 500 / 750 / 1000 / 1500，与入场时最大生命属性取较大值 | 简单 5%，困难 3%，完全和极端 1%，再乘命中部位权重 | D4 |
| 巨匠造物主 | 简单 / 普通 / 困难 400 / 600 / 800，与入场时最大生命属性取较大值 | 已捕获最大生命的 3% | D5 |
| 腐枯凋灵 | 简单 / 普通 / 困难 300 / 400 / 500 | 当前最大生命属性的 5%，默认 15 / 20 / 25 | D3 |

第一化身的头部、翼根、外翼分别乘 1.25、0.75、0.5。多个伤害通道在同一个 tick 内各自完成护甲、抗性和吸收结算。血量只补到这一批的最大净损失。

第一化身与巨匠可在模组配置界面分别设置 `baseMaxHealth` 和 `baseDamageCapFraction`。生命下限分别按表中 500 和 400 的比例缩放，只影响新生成的 Boss。启用 `incomingDamage.scaleWithWorldDifficulty` 后，单击上限再乘以命中时的世界难度系数。默认关闭，各系数默认 1.0。

`config/maledict-common.toml` 中，`[incursusBlade.firstVicissitude]` 已移至 `[firstVicissitude]`，`[incursusBlade.demiurge]` 已移至 `[demiurge]`。旧节及其 `incomingDamage` 子节的值会在加载时自动迁移。新旧键同时存在时，已有的新键优先，旧键补齐其余值。客户端音乐和屏幕震动继续使用 `config/maledict-client.toml` 的 `[firstVicissitude]`。

第一化身和巨匠用 20 tick 命中窗口，加载已保存记录时会重新给予 20 tick 宽限。三种 Boss 在最近 100 tick 内未有效受伤，且没有活跃目标与原版攻击者记忆时，每 tick 回复最大生命池的 5%。腐枯凋灵重聚时维持至少 1 点血量，重聚完成恢复到最多 80 点。完整的入场、分阶和死亡规则见 [Boss 血量模型](boss-vitality.md)。
