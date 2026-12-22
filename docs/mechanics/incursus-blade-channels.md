# 神侵恶刃的奥术与霜冻通道

神侵恶刃在物理挥砍之外有两条**独立结算**的加伤通道。它们各自有来源和减免。手动近战挥砍时，两条通道和本体一样乘以 `0.2 + 0.8 × 蓄力²`，满蓄力为 100%，半蓄力为 40%。

## 飞腾

神侵恶刃触发飞腾时会重置摔落距离，玩家不会自动起跳。站在地面右键即可施放，也可以先按空格跳起再右键。普通旋斩的三圈刀光依次向外展开，强化上挑仍朝前方斩出。

飞腾命中后，接下来的 4 秒内可以在空中反复跳跃。每次松开再按跳跃键（默认空格）会向上跳一次，保留水平速度。长按不会连续触发空中跳跃。空挥不会开启或刷新这段时间，飞腾效果提前消失时连跳也会结束。骑乘、飞行、滑翔、攀爬或身处水和熔岩中时无法空中跳跃。

## 奥术通道（`can_trigger_magic_damage`）

- 刀刃的奥术灌注（`MAGIC_DAMAGE` 属性）**本身不造成伤害**，是 Lodestone 在**受害者的
  `LivingHurtEvent` 里**兑现的：来源类型在 `forge:can_trigger_magic_damage` 里（Malum 把
  `malum:scythe_melee` 与 `malum:scythe_sweep` 放进去）时，把 `invulnerableTime` 清零后追加一跳
  `minecraft:magic`，数值等于该属性；直接实体为 null，攻击者是造成者。
- `malum:scythe_melee` 加入 `changelib:attribute_charge_player_melee`。玩家亲手挥出的主伤害会让 ChangeLib 在派发时读取蓄力。这个伤害来源只记录造成伤害的玩家，直接实体为空。回旋和飞腾使用各自的技能伤害来源。
- Maledict 对流内武器接管了这条属性：`MaledictAttributes` 把 Lodestone 的 `MAGIC_DAMAGE` 注册进
  ChangeLib 的 `AttributeDamageRegistry`，`LodestoneAttributeEventHandlerMixin` 在「主手属于
  `maledict:lodestone_magic_takeover`」且「原来源在 `CAN_TRIGGER_MAGIC` 但不在 `IS_MAGIC`」时取消
  Lodestone 自己那次结算。接管后的请求保持 Lodestone 的形状：source `minecraft:magic`、直接实体 null、
  攻击者为造成者。旧版 `markMeleeHurtEvent` 的补偿已经删掉。

## 霜冻通道（`powder_snow_damage`）

- `maledict:powder_snow_damage` 是注册过的属性；刀刃的 NBT 数值喂一个主手 `ADDITION` 修饰符，
  ChangeLib 的 `AttributeDamageRegistry` 在主探测之后派发一跳独立的 `minecraft:freeze`。
- 属性请求按注册顺序派出：**先 freeze，再 magic**；旧的显式 `voodoo` 探测已删除。
- ChangeLib 的 `ProbeScope` 只要 `totalDealt() > 0` 就记一笔，不要求观测到 `hurt` 路径（完全覆写
  `hurt` 的实体、或以 setHealth/NBT 结清的探测都算），所以这一跳不依赖原版 `hurt` 事件。
- 注册使用 `AttributeAmountReaders.itemBacked()`：飞行中的镰刀也能把物品修饰符与攻击者属性复合，
  不要求物品握在主手。

## 一次挥砍只开一轮

Forge 的多部位 Boss 会把本体和每个动画部件暴露成独立实体。`IncursusBladeAttack.uniqueLivingTargets`
把近战与 Ascension 的目标列表收敛到「活体根实体」（每个根取最近的一个命中箱），所以一次挥砍仍然只开一次
主探测、只产生一轮霜冻/奥术。回旋镖只命中单个部位，不需要收敛。

## 阶（`DamageTier`）

`DamageTier` 只有两档：**light** 与 **final**。八项精魂全部涨到 7（`FINAL_DAMAGE_LEVEL`）就进 final 档，
否则留在 light 档；没有中间档。

| 档 | 探针 |
| --- | --- |
| light | medium 梯级但拿到真实掉血就收手（`lighterDamageMethod`）、D3、尊重防御 |
| final | final 梯级（`finalDamageMethod`）、D4、忽略声明 |

- 刀**没有**「自有血池内部等级」：打 Maledict 自己的血池和打别的目标都走 `deal` 选中的那条探针
  （light → `lighterDamageMethod`、final → `finalDamageMethod`），两条探针都照常派发
  `DamageRequestEvent`，符文是在这条事件上把 `priority`/`strength` 各抬一级。刀不再有第二张私有等级表
  在派发前替换上限、也不再替调用方把 `compensateDamage` 钉成 true。
- 打自己的 Boss 时结果也按「这一档 + 是否补满」走：**不补满的一击拿到第一笔真实伤害就收手**，实际就停在
  对方的单次上限（实测终档 500 打腐枯凋灵只掉 5%）。只有补满的请求（扬弃逐光 5 级的近战、或显式传
  `compensateDamage = true`）才会继续往上结算，才可能打出单次上限之外。

- 近战主伤害、冻结属性请求、**投掷返程（回旋）**与**飞升横扫**都按刀的当前档结算：喂满精魂的刀，
  两个技能一起进 final。技能命中不做补满（`compensateDamage = false`）。
- `DamageTier` 在 `IncursusBladeEffects` 的 `DamageRequestEvent` 上设置请求的基础 `priority`/`strength`
  （NORMAL），`BlissRuneEvents` 再提升一级（LOW）。统一的 `DamageRequestEvent` 也覆盖探测请求，
  `attribute() != null` 用来区分「属性请求」和普通攻击请求。

## 暴击击杀 Boss 时的黑洞碎裂

神侵恶刃近战挥砍对 Boss 本身判定为暴击，且这一击确认击杀该 Boss 时，击杀位置会出现黑洞。
同一刀对其他目标的暴击不计入。普通击杀、回旋、飞升横扫和传递给主人的伤害都不会触发。
每位玩家可在 `config/maledict-client.toml` 的 `[incursusBlade]` 下设置 `bossCollapse`，默认开启。
设为 `false` 只关闭本机的黑洞碎裂特效，不影响伤害、普通刀光和其他玩家的显示。
黑洞先呈纯黑圆面。采用原版侧倒动画的 Boss 开始倾倒时，白色切痕瞬间斜向贯穿圆面。
切痕清晰停留 4 tick（0.2 秒），随后逐渐虚化、淡出。黑洞两半错开，碎片向外翻转，和切痕一起在尸体消失时退场。

客户端按目标的死亡动画计时。原版生物从死亡到移除约 1 秒，无常、巨匠雕像和末影龙按各自的死亡时长延长淡出。
消息晚到时直接显示当前进度。若客户端没有目标实体，则在击杀位置按原版时长播放。

判定使用多部位生物的活体本体，覆盖 Forge 的 `forge:bosses` 标签和使用 ChangeLib 独立生命池的 Boss。
仅命中、免死或重聚不会触发。特效发给同维度 96 格内的玩家，不产生额外伤害、牵引或方块破坏。
