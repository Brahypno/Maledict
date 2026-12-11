# 精魂祭坛特效录制

在 Windows 仓库根目录运行。需要项目配置的 Java 17 和一个支持 `gfxcapture` 的 FFmpeg。默认预览神侵恶刃配方及两座符文木方尖碑。

```powershell
.\tools\altar-preview\Record-AltarPreview.ps1 -Offline
```

指定另一个 Malum 精魂灌注配方、方尖碑数量或 FFmpeg 路径：

```powershell
.\tools\altar-preview\Record-AltarPreview.ps1 `
  -Recipe maledict:spirit_infusion/incursus_blade -Obelisks 1 `
  -Ffmpeg 'C:\Tools\ffmpeg\bin\ffmpeg.exe' -Offline
```

每次运行都在 `build/altar-preview/` 下新建一个独立的单人世界。录制场景会读取指定配方、布置祭坛和材料，再由 Malum 完成合成。关闭客户端后，运行目录会保留 `altar-preview.mp4`、`capture.log` 与 `logs/latest.log`。视频是 720p、30 fps，采用 Minecraft 窗口采集，画面为静音。

录下一款祭坛特效时，在对应配方接入合成进度、真实的基座抽取和产物交付，再用 `-Recipe` 录制。对照观看灌注、抽取、最后一轮和出货，可用 `-Obelisks 0` 检查无塔布局。预览会核对成品数量及材料消耗，画面时机与构图以录像为准。
