# 动态矿物促符（Forge 1.20.1）

Malum 的 JEI 修复分类从 List<Item> 构造默认输入栈，随后用该栈推导产物，没有接受带 NBT 输入的接口。客户端只为 MineralRepair 替换该局部列表。

Malum 6646111 的 SpiritCrucibleCoreBlockEntity.craft 在耐久耗尽时直接取碎裂物品的默认栈，getCrackedVariant 没有输入栈参数。SpiritRepairRecipe.getRepairRecipeOutput 的 overrideRepairResult 只返回 Item，三参数 ItemStack 构造器接收的是能力数据。两处均没有传递材料 NBT 的事件。仅在这两处为动态促符复制 Material，避免携带耗尽的 Damage。

原生锡灌注要求锡锭、聚焦要求锡粒。两者可能只有一个生效，因此在条件配方解析之外也按注册的 Malum 促符与结点配对检查黑名单。

## 验证

### 贴图与创造栏

统计 Malum 6646111 的 12 组原生金属图标，忽略全透明像素。完整促符与结点各有 8～9 种颜色，碎裂促符有 8～11 种。铁的三种形态均有 8 色。客户端引用这三个已烘焙模型，绘制时将纹理亮度映射到材料的五色渐变，保留原图明暗层次。模型与图集由 Malum 和当前资源包提供，项目中只保存原创回退模板。

以下为加载 Re-Avaritia 的实际创造栏。每三个槽位依次放碎裂促符、完整促符、结点。首图前两行是 Malum 原生物品，其后为动态变体。

![原生矿物和动态矿物交界](dynamic-impetus.png)
![重载排除紫水晶后的页尾](dynamic-impetus-excluded.png)

### 分档与无尽之锭

在临时世界加载本机 Re-Avaritia 7445855。其 `data/avaritia/recipes/infinity_ingot.json` 输出 `avaritia:infinity_ingot`，`data/minecraft/recipes/infinity_ingot_from_infinity_nugget.json` 指定九粒合一锭。该版本未提供无尽之锭的 Forge 分材料标签。可选物品标签使材料数从 11 增至 12，创意栏和 JEI 均有 36 个变体。重载排除紫水晶后均为 33 个。

测试界面从客户端收到的灌注、聚焦配方读取实际数量和时间。无尽档消耗 42 锭、聚焦 6300 刻、每次损失 14 耐久。烧炼配方结果是 1 个 `avaritia:infinity_nugget`。

![六档灌注与聚焦成本](dynamic-impetus-tiers.png)

### 未安装 Re-Avaritia 时的重载

在独立平坦世界记录材料和配方数，排除标签由临时测试数据包提供。

| 读取位置 | 初次登录 | 数据包排除紫水晶碎片后重载 |
| --- | ---: | ---: |
| 材料定义 | 11 | 10 |
| 创意栏变体 | 33 | 30 |
| JEI 物品变体 | 33 | 30 |
| JEI 可见灌注 | 10 | 9 |
| JEI 可见聚焦 | 11 | 10 |
| JEI 可见修复 | 11 | 10 |

灌注少一条与 `malum:hidden_items/void` 中的折辉铅铋共晶相符，未强制显示被 Malum 隐藏的配方。

服务端沿用 BlightedOresTest 矿物场景。用只剩一点耐久的沉辉铋促符直接调用坩埚 craft，检查掉落、碎裂、修复结果和熔炉匹配。测试资源用砖与下界砖模拟同一标签的两个产物。未实际操作多人客户端、第三方机器、完整祭坛与修复塔交互，也未在游戏中换装手绘资源包。
