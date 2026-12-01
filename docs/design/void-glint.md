# 虚空 Glint 预览

在 Minecraft 1.21.1 用以下命令获取预览样品。标签值为 `1b` 时，标准模型物品会显示在表面流动的亮紫色波纹，波峰两侧有一层逐渐淡出的紫蓝残影。

```mcfunction
/give @s minecraft:diamond_sword[minecraft:custom_data={"maledict:void_glint":1b}]
/give @s minecraft:diamond_sword[minecraft:custom_data={"maledict:void_glint":1b},minecraft:enchantments={levels:{"minecraft:sharpness":1}}]
/give @s minecraft:diamond_sword[minecraft:enchantments={levels:{"minecraft:sharpness":1}}]
```

第二把剑保留锋利附魔，并以虚空 Glint 取代原版光带。第三把剑可用于对照。检查背包、第一人称、F5 第三人称与地上掉落四种视角，观察紫色波纹、剑身透明边缘，以及墙后被遮挡的掉落物。启用极佳画质时，可以额外检查附带半透明部件的标准模型。

## 通过附魔启用

数据包可以在 `data/maledict/tags/enchantment/void_glint.json` 填写会触发虚空 Glint 的附魔 ID。内置分组包含复视（`maledict:diplopia`）。标准模型物品只要带有任意一个命中 `#maledict:void_glint` 的附魔就会切换光效，附魔书按储存的附魔判定。物品的 `minecraft:custom_data` 开关也可以单独启用预览。

例如把锋利加入分组后，重载数据包，上面第三条命令生成的剑就会自动显示虚空 Glint。

```json
{
  "replace": false,
  "values": ["minecraft:sharpness"]
}
```

## 渲染接入

NeoForge 的烘焙模型钩子能提供基础渲染层，Shader 注册事件能提供着色器实例。选择 Glint 还需要同时访问物品栈和当前渲染层，NeoForge 在这里没有对应的扩展点。`ItemRenderer.render` 用 MixinExtras 的 `@WrapOperation` 接入缓冲选择，未命中时把调用交给原调用链。世界渲染用 `@Inject` 把覆层批次排在基础材质后、透明地形前。使用标准方块图集物品渲染层和客户端物品缓冲的模型走这条预览路径，其他材质与自定义渲染器沿用原路径。

覆层沿用原版的等深度测试，使用原贴图 UV 读取透明度。波峰约每 2.5 秒扫过一个周期，两个方向上的扰动让波峰持续弯曲。Shader 在同一次绘制中偏移采样两次同一波纹，以更宽的渐变叠出柔焦残影。它还会从同一张贴图重采样一份柔化、错位的颜色，让图标内部的纹理边界随波纹游动。重采样限定在每个面自己的图集区域内，显示范围裁在原模型表面内。整个效果随游戏的附魔光效强度滑块调整。

动画相位按实际经过的时间推进，打开暂停菜单时仍会流动。各波纹在 60 秒内走完整数个周期，跨过周期边界时连续。

波纹以贴图自身的左上角为原点。神侵恶刃在物品栏眨眼时会换用闭眼贴图，波纹沿着原位置继续流动，只有眼睛附近的折射会随贴图变化。
