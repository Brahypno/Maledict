# Repository Instructions

## Documentation map

- `docs/mechanics/` — confirmed player-visible mechanics and numbers, written for the author. When a change
  alters one of them, update the matching page in the same change. Code is the source of truth; a page that
  disagrees with it is a bug in the page.
- `docs/design/` — per-feature design and verification notes.
- `README.md` — project overview and layout.

## DeepSeek 专用（其他代理跳过）

- 本段只对模型为 DeepSeek 的代理生效。其他代理、评审流程与文档工具直接跳过，不要读取、摘要或引用目标文件。
- DeepSeek 代理在**任何功能请求动手之前**，先读 `.deepseek/confirm-before-build.md`，按里面的确认清单向作者提问；
  清单没答全就不要开始写代码。读完回到本文件继续执行，它不替代本文件其余任何规则。
- 该文件刻意放在 `docs/` 之外，也不列入上面的 Documentation map，避免被文档索引、评审流程或 skill 打包带走；
  除本段之外任何地方引用它都算配置错误。

## Generated resources

- Never edit any file under `src/generated` directly, including cleanup, formatting, restoration, or one-line
  corrections.
- Change the responsible data-generator source, then run `runData` to update `src/generated`.
- Treat every change produced by `runData` as generator output. If that output is wrong or unexpectedly broad, fix the
  generator and rerun it; do not repair the generated files manually.

## Development Notes

- For in-game acceptance, inventory every player-facing addition and change and show each one for review,
  including blocks, items, recipes, variants, sounds, drops, and spawning where applicable. For new blocks,
  show placement, visible faces and states, interactions, and breaking or drops as applicable. Distinguish
  existing test fixtures from new content and flag anything that could not be verified in game.

- For native 16×16 weapon inventory icons, run `java tools/pixel-art-check/CheckWeaponIcon.java <reference.png>`
  before drawing and run it on the candidate before installing the texture. Review the whole silhouette, including
  cutouts and canvas edges. Resolve exposed interior tones and review each single-edge pixel against the design.
  See `tools/pixel-art-check/README.md`.

- Keep at most 60 GameTest cases and at most 50 JUnit cases in the repository. Replace or remove lower-value
  cases when adding coverage at the limit; do not hide extra cases with filters, disabling, or nested test runners.

- Run GameTests in a fresh test world each time. Set up only the terrain, entities, and effects the case needs.
  Keep natural spawns, weather, terrain obstructions, and entities from other cases out of the test scene.
  Remove spawned fixtures when the case finishes and restore any blocks or settings it changed outside its structure.

- Do not run full builds or packaging tasks (`build`, `assemble`, `jar`, `jarJar`, or reobfuscation tasks) unless
  the user explicitly requests a build, package, or distributable jar. A request to implement or fix something
  does not authorize packaging. Use only the checks needed for the affected behavior; run `runData` when
  generated resources need updating. Do not append `build` to a test or data-generation command.

- Mixins are a last resort. First use existing item/entity overrides, Forge events, extension hooks, and public APIs.
  For custom left-click weapon behavior, check `Item#onLeftClickEntity` before considering an injection into
  `Player#attack`. Introduce a mixin only when those supported extension points cannot implement the required
  behavior, and document the concrete missing capability before adding it.

- Chinese text for Malum codex body pages must contain a literal space after every 13 visible characters. Punctuation
  counts toward the 13-character limit; the inserted layout spaces do not.
- Write the Chinese codex copy first, then derive the English localization from its meaning.
- English codex body copy needs roughly twice the lines of its Chinese source, and a page never clips: too many lines
  are drawn straight over the book frame. Page capacities are TextPage 17, HeadlineTextPage 15, HeadlineTextItemPage 10,
  SpiritRiteTextPage 10 lines, about 24 Latin letters to a line. The TextPage figure is what a page was seen holding
  in-game (`void.maledict.right_to_fall.1`: 17 lines, the last one short, still well inside the book frame); the other
  three follow the same shift and are not worth trusting to the exact line. Only add a `TextPage` continuation key when
  the text truly runs past that, rather than trimming the translation; when it does, re-split the Chinese across the
  same two pages (words unchanged).
- `node tools/lang-layout/check-lang-layout.mjs` reproduces the game's wrapping and capacities (it allows one line more
  than the 172px page texture, because the book's parchment runs lower); it was checked line for line against the
  in-game `void.maledict.right_to_fall.1` page. Exit 0 is the standard: an OVERFLOW there means the text really does not
  fit, so add the continuation page instead of trimming. See `tools/lang-layout/README.md`.

## Settled contracts

Mechanics that were expensive to get right, reduced to what the code must keep doing. The player-visible side of
each one (numbers, formulas, observable behaviour) lives in the page named at the end of the entry; read it before
changing the mechanic.If they dont match, thats usually too lazy human dont chage doc

### Natural freezing and snowfall in the Blighted Snowfields

World generation and later freezing produce vanilla snow and ice. The red sprites are client-side and apply
throughout the Blighted Realm, including all Frost Walker ages. Keep legacy blighted blocks loadable.
Natural snowfall follows the vanilla weather cycle and snow accumulation gamerule. Existing Blighted Snow must
participate in the same placement and stacking checks as vanilla snow.
The realm owns its weather flags and timers. Vanilla weather ticks and `/weather` must read and write those values
only when operating on the Blighted Realm, with the values restored before the level initializes its weather.
See [Blighted Snowfields](docs/mechanics/blighted-snowfields.md).

### Cancelled events never reach `@SubscribeEvent` handlers unless the annotation opts in

`ASMEventHandler#invoke` checks `if (!event.isCanceled() || subInfo.receiveCanceled())` before calling the method, and
`SubscribeEvent#receiveCanceled` defaults to `false`. An annotated handler is therefore **skipped entirely** once an
earlier listener cancels the event, and priority cannot save it: `EventPriority.LOWEST` with a default annotation means
any "look at the already-cancelled event" branch is unreachable against cancels from NORMAL/HIGH. Programmatic
`IEventBus#addListener` reaches the same conclusion by a different route (the `checkCancelled` filter in `EventBus`).
A handler that wants to react to a cancellation must declare `receiveCanceled = true`; `BlissRuneEvents` needed it on
all
three handlers, where the forced-hit path had been dead code.

### Registry events: attribute fires before mob_effect, but a `RegistryObject` is still dead until its own event

`GameData#postRegisterEvents` walks `MappedRegistry.getKnownRegistries()`, and Forge feeds that set from
`markKnown()` — called on the **first `register(...)` into a registry**, not from the registry's constructor. So the
order is "which vanilla bootstrap step first puts a value in", measured (temporary probe, datagen, 47.4.23) as:
`sound_event, fluid, block, attribute, mob_effect, particle_type, item, entity_type, …` — **attribute before
mob_effect**, so `AttributeRegistry.MALIGNANT_CONVERSION.get()` does resolve inside a `MobEffect` constructor.
Do not read that order out of `BuiltInRegistries`' source line numbers: they are declaration order and say nothing
(`MOB_EFFECT` is declared at line 123, `ATTRIBUTE` at 172, yet attributes register first because
`Bootstrap#bootStrap` → `DefaultAttributes#validate` forces `Attributes` to class-init early).

The rule that still holds regardless of order: a `RegistryObject` is null until its own registry event runs, and
`RegistryObject#get()` is `Objects.requireNonNull` — an NPE ("Registry Object not present"), not a null return.
Before reverse-engineering whether a foreign handle is usable at registry time, grep the repo for precedent:
`AgeOfDarknessEffect` has always read Malum's and Lodestone's attributes from its constructor, and `fallen`
(`MaledictMobEffects`, an anonymous subclass whose instance block adds the modifier) does the same for
`malum:malignant_conversion`. Level-ups go through Lodestone's `EntityHelper#amplifyEffect`/`extendEffect`, whose
`syncEffect` calls `onEffectUpdated` and therefore re-applies the modifier at the new level.

### Abandon Body

Only restore a spectator session started by this spell. Keep the original mode across logout,
and relinquish control when another action takes the player out of spectator mode.
Only block collision triggers clearing. Check the entire group before breaking anything. If blocked,
keep the group intact and search once. Restore the original mode in place if no safe spot is found.
Never use the cast position as a fallback.
See [Abandon Body](docs/mechanics/abandon-body.md).

### Disjunction

Only a completed Disjunction chant replaces the active echo. Disjunction and High Priestess echoes are independent. Release AI only after the last active pause ends. Both echoes bypass and restore the body's vanilla hurt cooldown on each forwarded hit.
See [Disjunction](docs/mechanics/disjunction.md).

### Rune of the Fallen

Include the current heal in dormant corruption before activating a share at the current Fallen level.
On a rune hit, harvest active corruption before increasing Fallen and applying ordinary damage.
See [Rune of the Fallen](docs/mechanics/rune-of-the-fallen.md).

### Working agreement for mechanics with more than one reading

When a mechanic can be read in more than one way (window/eviction order, "record then judge" vs "judge then record",
counter lifetime, per-attacker vs global), write the intended model down first — the state transitions for a concrete
sequence — and have it confirmed before touching code. Do not infer the model from the feature's name or from how a
comparable mod does it. Then pin the confirmed sequence as a test case, record the model in `docs/mechanics/`, and
keep only the invariant that constrains the code in this file.
