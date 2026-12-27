# lang-layout — 法典正文排版核算

`check-lang-layout.mjs` 复刻 Malum `ArcanaCodexHelper#renderWrappingText` 的换行算法，把
`src/generated/resources/assets/maledict/lang/en_us.json` 与 `zh_cn.json` 里每一页法典正文的
行数和最宽行算出来，报告缺失的译文、超出页边或行数上限的正文，并提示占用页边留白的行。

```bash
node tools/lang-layout/check-lang-layout.mjs   # 退出码 0 = 全部放得下
```

`MaledictLanguage` 或 `MaledictCodexEntries` 改动、跑完 `runData` 之后跑一次即可。新增法典
页时，把新的 `...page.text.*` 键按页面类型补进脚本里的 `PAGES` 表。

## 排版模型（取自 Malum 1.20.1-1.6.7 反编译源码，不是猜的）

| 项 | 值 |
| --- | --- |
| 单页贴图 | 142 × 172（`EntryScreen` 画在 `guiLeft + 9 | 161`、`guiTop + 8`） |
| 折行宽度 | 130 px，按空格断词；`\n` 强制换行；行内每个词后面都补一个空格并计入宽度 |
| 行高 | `font.lineHeight + 1` = 10 px；画在第 i 行的字形占 `[y0 + 10i, y0 + 10i + 9)` |
| 正文起点 | `TextPage` y0=5、`HeadlineTextPage` y0=25、`HeadlineTextItemPage` y0=75、`SpiritRiteTextPage` y0=78 |
| 正文可用底边 | 182 px（见下条），不是页贴图的 172 |
| 页容量 | TextPage 17 行、HeadlineTextPage 15 行、HeadlineTextItemPage 10 行、SpiritRiteTextPage 10 行 |

正文可用底边比页贴图低一行的原因：书框贴图是 312 × 200，羊皮纸一直铺到 200 的底边，
而叠在上面的页贴图只有 172 高，两者差出来的那一截还能再放一行。实测页
`void.maledict.right_to_fall.1` 就是 17 行（最后一行只有 `fall.`，离书框还有余量），
本脚本按 17 行算之后跟游戏里逐行对得上，所以 `PAGE_BOTTOM` 取 182。

超出容量才会画到页框外面——Malum 自己的英文页也有 17–19 行的，但那不是本仓库的标准。

字形宽度用的是原版 `ascii.png` 的实测值（墨迹宽度 + 1 px 字距），可从
`~/.gradle/caches/forge_gradle/minecraft_repo/versions/1.20.1/client-extra/assets/minecraft/textures/font/ascii.png`
复算。坠光秘典沿用 Malum 的正文渲染。用原版字体在左右两页实测，包含全角标点的
13、14、15、16 字分别占 117、126、135、144 px。每 13 字加空格是写作约定。
Malum 在追加词尾空格前判断是否超过 130 px，整词换行后不会再拆字。15 字连写时
仍能显示，但可能在段首多出空行。正文从页内第 6 px 开始，右侧还有 136 px。
脚本对 131–136 px 的行提示占用留白，超出 136 px 才判为横向越界。

## 中英不齐长是常态

同一段话，英文的行数大约是中文的两倍——所以中文 6 行的页，英文可能 11 行。中文正文
按 13 字断句排得进首页时，英文往往接近页容量；真超过 17 行才要给条目补一页 `TextPage`
续页（`MaledictCodexEntries` 里加一行 `new TextPage(键 + ".2")`），中文把同一段话拆到
两页、字句不动。别为了塞进一页去删英文。
