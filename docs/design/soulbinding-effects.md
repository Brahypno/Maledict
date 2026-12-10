# 拘魂特效的工具落点

NeoForge 的 `RenderHandEvent` 在第一人称挥动、装备进度和物品模型变换应用前触发。`RenderPlayerEvent` 也没有第三人称持物层的最终物品矩阵。重算这些变换会漏掉模型自身或其他渲染器应用的偏移。拘魂工具可以来自其他模组，因此在 `ItemRenderer` 完成 `ClientHooks.handleCameraTransforms` 后采样持有模型的中心。第一人称使用单独的投影，采样点先投影到屏幕坐标，再反投影到世界粒子使用的坐标。
