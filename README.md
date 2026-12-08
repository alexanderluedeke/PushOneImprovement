# PushOneImprovement

Workflow improvements for the **Ableton Push 1** in Bitwig Studio.

This is an unofficial fork of [DrivenByMoss](https://github.com/git-moss/DrivenByMoss)
by Jürgen Moßgraber. If you don't need the changes below, use the
[original version](http://www.mossgrabers.de/Software/Bitwig/Bitwig.html).

## Features

- **Master knob:** touching it no longer switches to the Master view
- **Volume button:** pressing it again stays in Volume mode (optional)
- **Pan & Send button:** opens the volumes of the FX tracks (optional)
- **Shift + Delete:** activates or deactivates the selected track
- **Deactivated tracks:** shown by a green button when selected
- **Scale button:** opens the track remote parameters
- **Clip button:** pressing it again stays in Clip mode
- **Solo and Mute buttons:** blinking indication

Optional features are off by default. Turn them on with `Shift + User`.

See the [feature documentation](https://github.com/alexanderluedeke/PushOneImprovement/blob/integration/docs/FEATURES.md)
for details.

## Build and install

You need JDK 21 and [Maven](https://maven.apache.org/install.html).

1. Check out the tested version: `git checkout integration`
2. Run the script for your system:

   | System  | Script                | Java location                             |
   |---------|-----------------------|-------------------------------------------|
   | macOS   | `release-macos.sh`    | Temurin 21 in its default folder          |
   | Linux   | `release-linux.sh`    | OpenJDK 21, or the path set in the script |
   | Windows | `release-windows.cmd` | Environment variable `JAVA_HOME21`        |

3. Install `target/DrivenByMoss.bwextension` as described in the
   [manual](DrivenByMoss-Manual.pdf). It replaces the original DrivenByMoss extension.

## Development

### Branches

```
master                     copy of upstream, no own changes
└── refactorings           starting point for all features
    └── features/*         one branch per feature or bugfix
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
5. Build `integration-preview` and test it on a Push 1. There are no automated tests.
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
