## Rules for Claude

- Check the current branch before editing. Never edit or commit on
  `integration-preview` or `integration`.
- Never run the merge script, push, or update `integration` unless asked.
- Automated tests in `src/test` cover only some features, and they run against a
  mock of Bitwig (`MockBitwig`, `MockPush1`). Don't claim a feature works because
  it builds or the tests pass: list the manual test steps for the Push 1, too.
- After changing Push code, run the tests with Java 21: `mvn -o test`.
- Put a test into the feature branch that introduces the rule it checks, never
  into a separate branch for tests: one test file per feature, which checks only
  the rules of that feature, so it passes on its branch alone. If a test needs
  another feature, skip it while that one isn't merged. Changes to the mock
  belong in `refactorings`.
- Never edit `docs/FEATURES.md`: it's generated.
- Never edit `docs/Ableton-Push-Controls.md`: the merge script copies it from
  `Ableton-Push-Controls.md` on the `build` branch. Edit it there.
- Put every setting that switches a feature of this fork on or off in the
  `PushOneImprovement` category (`CATEGORY_PUSH_ONE_IMPROVEMENT` in
  `PushConfiguration`), never in an original one such as *Workflow*. Name that
  category in the feature doc, too.

## Hardware glossary (Push 1)

Use these names in feature docs, commit messages and answers.

| Hardware (top to bottom) | Name | Name in code |
|---|---|---|
| 8 encoders above the display | Knob 1–8 | `ContinuousID.KNOB1…8` |
| 9th encoder, far right | Knob 9 (Master Volume) | `MASTER_KNOB`, `PUSH_KNOB9` |
| 2 small encoders, far left | Tempo knob, Swing knob | `TEMPO`, `PUSH_SMALL_KNOB2` |
| Display | Display row 1–4, each split into 8 display cells (cell n is above Knob n) | `Push1Display` |
| 1st button row under the display | Row 1 buttons (Row 1 button 1–8) | `ROW1_1…8` |
| 2nd button row under the display | Row 2 buttons (Row 2 button 1–8) | `ROW2_1…8` |
| 8×8 grid | Pads (pad grid) | `PadGrid` |
| 8 buttons right of the pads, printed 1/4 … 1/32t | Scene buttons (Scene button 1–8) | `SCENE1…8` |
| Black buttons on the right side | Function buttons; name a single one by its printed label, e.g. Master button, Session button, Note button | `MASTERTRACK`, `SESSION`, `NOTE`, … |
| 4 arrows, bottom right | Arrow buttons (Up, Down, Left, Right) | `ARROW_UP/DOWN/LEFT/RIGHT` |

- Say "Row 1" and "Row 2", not "upper" and "lower" or a name that says what
  the buttons do: what they do depends on the mode.
- Scene buttons are not part of the pad grid.

### Button lights (Push 1)

Describe a light as colour + brightness + blinking, e.g. "yellow, dim" or
"green, bright, blinking slowly". Brightness words:

| Say | Code | Meaning |
|---|---|---|
| off | `OFF`, `BLACK` | not lit |
| dim | `ON`, `_LO` | lit at low brightness ("on" in the code means dim) |
| bright | `HI`, `_MD` (yellow) | lit at full brightness ("highlighted") |
| blinking slowly / fast | `_SBLINK` / `_FBLINK`, `_BLINK` / `_BLINK_FAST` | dim or bright, blinking |

Don't say "on" or "lit": it's unclear whether that means dim or bright.

What each button type can show (from `PushColorManager`, the `PUSH1_*` values):

- Row 1 buttons and scene buttons: red, orange, yellow or green, each
  dim or bright, steady or blinking slowly or fast. The value is
  colour base + state: red 1, orange 7, yellow 13, green 19; then +0 dim,
  +1 dim blinking slowly, +2 dim blinking fast, +3 bright, +4 bright blinking
  slowly, +5 bright blinking fast. Constants: `PUSH1_COLOR_*` (Row 1),
  `PUSH1_COLOR_SCENE_*` (scene buttons).
- Row 2 buttons and pads: the colour palette (`PUSH1_COLOR2_*`, 0–127):
  white, greys and many colours, most in a `_LO`, plain and `_HI` variant,
  plus the Bitwig track colours. Name the colour, e.g. "white" or "blue, dim".
- Function buttons, arrow buttons, Tap Tempo: one fixed colour per button,
  set by the hardware (see `MONOCHROME_BUTTONS`). The value sets only
  brightness and blinking: 0 off, 1 dim, 2 dim blinking slowly, 3 dim
  blinking fast, 4 bright, 5 bright blinking slowly, 6 bright blinking fast.
  Example: the Master button is dim (1), bright in Frame mode (4), and blinks
  slowly (5) while the master track is selected, e.g. in Master mode, or while
  the scene buttons show the master volume meter.

## Modes and views

The Push code splits the controls between two kinds of feature group. Exactly
one of each is active at a time.

| | Controls | Code |
|---|---|---|
| Mode | Display, Knob 1–8, Row 1 and Row 2 buttons | `IMode`, `ModeManager`, IDs in `Modes` |
| View | Pads, scene buttons | `IView`, `ViewManager`, IDs in `Views` |

- A function button usually switches the mode (e.g. the Volume button selects
  `Modes.VOLUME`, the Device button `Modes.DEVICE_PARAMS`) or the view (e.g.
  the Session button selects `Views.SESSION`, the Note button a play view).
- `setTemporary` switches to a mode or view for a short time (e.g. while a
  button is held); `restore` goes back to the one before. The default mode
  is `Modes.TRACK`.
- Modes are registered in `PushControllerSetup.createModes`, views in
  `createViews`.
- Where the modes are:
  - [Shared modes](https://github.com/alexanderluedeke/PushOneImprovement/tree/integration/src/main/java/de/mossgrabers/framework/mode)
    (framework, used by all controllers)
  - [Push modes](https://github.com/alexanderluedeke/PushOneImprovement/tree/integration/src/main/java/de/mossgrabers/controller/ableton/push/mode)
  - [Push views](https://github.com/alexanderluedeke/PushOneImprovement/tree/integration/src/main/java/de/mossgrabers/controller/ableton/push/view)
  - [`ModeManager`, `ViewManager` and the base classes](https://github.com/alexanderluedeke/PushOneImprovement/tree/integration/src/main/java/de/mossgrabers/framework/featuregroup)

## Bitwig actions

[Bitwig actions](https://bitwigbuddy.centomila.com/guide/bitwig-actions)
(unofficial, from the BitwigBuddy project) lists the action IDs for
`IApplication.invokeAction`, one page per category. Check it before adding a
setting that lets the user choose an action.

- Many actions work on the focused panel, so it often takes two steps: focus the
  panel (e.g. `focus_or_toggle_device_panel`), then run the generic action (e.g.
  `select_item_at_cursor`).
- `focus_or_toggle_*` hides a panel that already has the focus. Focus something
  else first, see `DeviceParamsMode.highlightSelectedDevice`.
- IDs that look like display names (e.g. `Select next item`) are real IDs. An
  unknown ID does nothing and gives no error, so test each one in Bitwig.
- The header elements in the Device Panel (project, track) can't be selected:
  tested with the API, the selection actions and the arrow keys.
