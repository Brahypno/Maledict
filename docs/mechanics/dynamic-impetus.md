# 动态矿物促符

`config/maledict-common.toml` 中的 `dynamicImpetusEnabled` 默认开启。修改服务端配置后执行 `/reload`。关闭后停止生成动态变体和配方，保留原生及数据包配方，已有物品保留材料 ID。只想改某条配方时保持开启，在数据包中用同 ID 的 JSON 覆盖即可。

在创造模式下，动态变体位于 Malum 的「灵灾丨冶金魔法」页，在原生矿物和炼金促符之间。每种材料依次显示碎裂促符、完整促符和矿物结点。创造栏和搜索页隐藏没有材料 ID 的动态促符及其碎裂形态。

Malum 已注册同材质促符和结点时，Maledict 自动将该材料列入黑名单。锡等金属即使缺少粒标签、只有部分原生配方生效，也不会生成第二套。加入 `maledict:impetus/included` 不能绕过黑名单。自动排除仅限制生成，原生和数据包提供的配方都保留。

按 Forge 物品标签发现矿物。具有 `ores/<材料>` 或 `raw_materials/<材料>` 的锭，以及 `gems/<材料>` 下的宝石都可以生成。相同标签里的多个物品都可用于灌注，默认按注册 ID 稳定选择代表物品。可用 `maledict:impetus/included` 补充材料，用 `maledict:impetus/excluded` 排除整个材料。排除优先。

| 档位 | 材料 | 灌注材料数 | 灌注精魂 | 聚焦精魂 | 聚焦刻数 | 消耗耐久 | 结点数 | 修复精魂 |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 0 | 普通 | 6 | 8 | 2 | 900 | 2 | 3 | 16 |
| 1 | 绿宝石 | 12 | 24 | 6 | 1800 | 4 | 1 | 32 |
| 2 | 钻石 | 18 | 32 | 8 | 2700 | 6 | 1 | 36 |
| 3 | 沉辉铋 | 24 | 40 | 10 | 3600 | 8 | 1 | 40 |
| 4 | 折辉铅铋共晶 | 30 | 48 | 12 | 4500 | 10 | 1 | 44 |
| 6 | 无尽之锭 | 42 | 64 | 16 | 6300 | 14 | 1 | 52 |

表中精魂数是大地、狱火每种各需的数量。第 5 档留空。灌注另需 1 个炼金促符、4 份火药和 1 个深岩珍金。促符有 800 耐久，用尽后碎裂。修复另需 2 个深岩珍金碎片。熔炉或高炉每个结点通常产出 6 粒，无粒时产出 1 锭或 1 颗宝石。

Re-Avaritia 的 `avaritia:infinity_ingot` 通过可选物品标签接入，无尽结点只烧出 1 个 `avaritia:infinity_nugget`。无尽之锭或粒不存在时不生成该链。材料缺失时旧栈保留 Material，恢复后可继续用。

## 数据包

`data/<命名空间>/impetus_materials/<路径>.json` 的文件位置决定材料 ID，自动发现默认使用 `maledict:<材料>`。下面示例把 `forge:ingots/example` 映射到文件指定的 ID，覆写聚焦并关闭高炉配方。

```json
{
  "source": "example",
  "product_tag": "forge:ingots/example",
  "representative": "example:example_ingot",
  "translation": "material.example.example",
  "result": "example:example_nugget",
  "count": 4,
  "palette": ["#251931", "#4d3157", "#86588c", "#d28bad", "#ffe5d6"],
  "stages": { "focusing": "example:focus", "blasting": false }
}
```

字段均可省略。模板见 [precious.json](../../src/main/resources/data/maledict/impetus_profiles/precious.json)，可用 `profile` 指定模板 ID，或按物品标签命中优先级最高的模板。同优先级按 ID 排序，成本向上取整。

自动配方 ID 为 `maledict:dynamic_impetus/<命名空间>/<路径>/<阶段>`。阶段有 `infusion`、`focusing`、`repair`、`smelting` 和 `blasting`。同 ID 的显式配方优先。不同 ID 可在 `stages` 中映射。自定义修复类型 `maledict:mineral_repair` 接受 `material` 和每种精魂数量 `spirits`。指定动态输入时使用 `forge:partial_nbt` 匹配 Material，避免忽略材料或绑定剩余耐久。

客户端直接使用当前资源包中 Malum 的铁促符、碎裂铁促符与铁结点模型。绘制时按纹理亮度在五个材料色之间插值。默认从代表物品模型取色，材料定义中的 `palette` 可覆盖取色结果。

资源包可用 `assets/maledict/models/item/impetus/<命名空间>/<路径>/<物品名>.json` 指定优先显示的手绘模型。着色器不可用时回退到 `assets/maledict/textures/item/impetus/` 下的五层模板。
