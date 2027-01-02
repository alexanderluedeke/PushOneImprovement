# PushOneImprovement

Workflow improvements for the **Ableton Push 1** in Bitwig Studio.

This is an unofficial fork of [DrivenByMoss](https://github.com/git-moss/DrivenByMoss)
by Jürgen Moßgraber. If you don't need the changes below, use the
[original version](http://www.mossgrabers.de/Software/Bitwig/Bitwig.html).

## Features

<!-- FEATURES:START -->

- Touching Knob 9 (Master Volume) should not switch automatically to Master Mode View
- The *Master* button shows if the master track is selected
- Ignore *Volume* button double press
- *Pan/Send button* switches to the FX-track bank and activates Volume mode
- *Volume* and *Pan/Send* button show if you work on normal or FX tracks
- Row 1 button of the selected FX track is lit
- *SHIFT + DELETE* toggles track de-activation
- Special characters no longer break the display
- Indicate selected deactivated track
- Direct switch to the track remote parameter of the current active track
- Persistent *Mute/Solo* LED indication
- Track Remote is off for the master track
- *Mute* and *Solo* button are off in Track Remote and Project Remote
- Pressing *Clip* button twice controller stays in clip mode
- Highlight the device selected with the Push in Bitwig
- Bitwig shows the panels that match the Push mode
- Choose the mode the Push starts with
- Leaving Master mode selects the previous track again
- *Track* and *Device* button stay with the master track
- The info icon in the Bitwig controller settings opens the Push 1 controls reference

<!-- FEATURES:END -->

All features are always on, except for what you can change in the Bitwig controller settings of
the Push 1, in the category *PushOneImprovement*:

- *Panels follow the Push mode*: on by default, you can turn it off.
- *Mode after start*: the mode the Push starts with, *Track* by default.

See the [feature documentation](https://github.com/alexanderluedeke/PushOneImprovement/blob/integration/docs/FEATURES.md)
for details, and the [Push 1 controls reference](https://github.com/alexanderluedeke/PushOneImprovement/blob/integration/docs/Ableton-Push-Controls.md)
for what each button and knob does.

## Build and install

You need JDK 21 and [Maven](https://maven.apache.org/install.html).

1. Run the script for your system:

   | System  | Script                | Java location                             |
   |---------|-----------------------|-------------------------------------------|
   | macOS   | `release-macos.sh`    | Temurin 21 in its default folder          |
   | Linux   | `release-linux.sh`    | OpenJDK 21, or the path set in the script |
   | Windows | `release-windows.cmd` | Environment variable `JAVA_HOME21`        |

2. Install `target/PushOneImprovement.bwextension` as described in the
   [manual](DrivenByMoss-Manual.pdf). Remove `DrivenByMoss.bwextension` from the
   extensions folder: both contain the same controllers, so keep only one of them.

## Development

### Branches

```
master                             copy of upstream, no own changes
└── refactorings                   starting point for all features
    └── features/*                 one branch per feature or bugfix
        └── integration-preview    all features merged, for testing
            └── integration        tested version
```

The `build` branch contains the merge script.

`integration-preview` is rebuilt from scratch each time, so never commit to it directly.

### Adding a feature

1. Create a branch named `features/NN.N-feat-<name>` or `features/NN.N-bugfix-<name>`:
   - **Independent feature:** take the next free number with `.0`, such as `11.0`,
     and start from `refactorings`.
   - **Feature that depends on another one:** keep the number before the dot and
     increase the number after it. For example, `03.1` depends on `03.0`, so it
     starts from the `03.0` branch.
2. Describe the feature in `docs/features/<NN.N-feat-name>.md`. Don't edit
   `docs/FEATURES.md`, because it is generated from these files.
3. Push the branch. Only pushed branches are merged.
4. Run `merge-all-features-to-preview.sh` from the `build` branch.
5. Build `integration-preview` and test it on a Push 1. The build also runs the automated tests in
   `src/test`. They use a mock of Bitwig and cover only some features, so they do not replace the
   test on the Push 1.
6. If everything works, bring it into `integration`.

Fix bugs and merge conflicts in the feature branch, not in `integration-preview`.

### Guidelines

- The Push code is in `src/main/java/de/mossgrabers/controller/ableton/push/`.
- Don't change the behavior of Push 2 and 3 unless the feature calls for it.
- Keep changes to `PushControllerSetup.java` small. Most features touch it, so it
  causes most merge conflicts.
- Follow the code style of the original project.

## License

[LGPLv3](LICENSE), like the original project.
