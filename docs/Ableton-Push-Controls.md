# Ableton Push 1 — Controls Reference

> **Scope:** This document extracts and reorganises the Push 1 control information from the DrivenByMoss manual. The mappings described here are the mappings implemented by the **DrivenByMoss controller script for Bitwig Studio**. They are not a promise that the same button combinations behave identically in Ableton Live, in other control scripts, or in every firmware mode.
>
> **PushOneImprovement notes:** The text describes the original DrivenByMoss. Notes marked **PushOneImprovement** show where this project behaves differently.
>
> **Based on:** DrivenByMoss 26.7.0, PushOneImprovement source tree `eccdcee191`.
>
> **Primary sources:**
> - [Original PDF in PushOneImprovement](https://github.com/alexanderluedeke/PushOneImprovement/blob/master/DrivenByMoss-Manual.pdf)
> - [Source Markdown: Ableton/Ableton-Push.md](https://github.com/git-moss/DrivenByMoss-Documentation/blob/master/Ableton/Ableton-Push.md)
> - [Manual build script](https://github.com/git-moss/DrivenByMoss-Documentation/blob/master/Build.cmd)
> - [PushOneImprovement feature documentation](https://github.com/alexanderluedeke/PushOneImprovement/blob/integration/docs/FEATURES.md), for the PushOneImprovement notes

## Table of contents

- [1. Hardware overview](#1-hardware-overview)
- [2. Global button mappings](#2-global-button-mappings)
  - [Transport and recording](#transport-and-recording)
  - [Editing and clip operations](#editing-and-clip-operations)
  - [Metronome, note repeat and performance controls](#metronome-note-repeat-and-performance-controls)
  - [Navigation and general encoders](#navigation-and-general-encoders)
- [3. Device, track state and setup controls](#3-device-track-state-and-setup-controls)
  - [Navigation knobs](#navigation-knobs)
- [4. Track and mixer modes](#4-track-and-mixer-modes)
  - [Volume](#volume)
  - [Crossfader](#crossfader)
  - [Pan & Send](#pan--send)
  - [Track](#track)
  - [Clip](#clip)
  - [Track details](#track-details)
- [5. Device, Browser, Master and User modes](#5-device-browser-master-and-user-modes)
  - [Device mode](#device-mode)
  - [Browser mode](#browser-mode)
  - [Master mode](#master-mode)
  - [User mode](#user-mode)
- [6. Session, pad and sequencer button combinations](#6-session-pad-and-sequencer-button-combinations)
  - [Session mode](#session-mode)
  - [Sequencer functions common to most sequencers](#sequencer-functions-common-to-most-sequencers)
  - [Drum-specific controls](#drum-specific-controls)
- [7. Preferences that affect controls](#7-preferences-that-affect-controls)
- [8. Important qualifications](#8-important-qualifications)
- [Source section map](#source-section-map)

## 1. Hardware overview

Push 1 has dedicated `Volume`, `Pan & Send` and `Track` buttons, two small navigation knobs, and a ninth knob for master volume. Its second button row is used for track mute/solo/stop states.

## 2. Global button mappings

### Transport and recording

| Control | Function |
|---|---|
| `Play` | Starts or stops playback. Double-click moves the play cursor to the start of the song. The stop behaviour can be configured in the preferences. |
| `Shift + Play` | Toggles repeat/loop. |
| `Select + Play` | Toggles Punch In. |
| `Select + Shift + Play` | Toggles Punch Out. |
| `Record` | Starts or stops recording. |
| `Shift + Record` | Toggles launcher overdub. If the selected slot on the selected track is currently recording, this stops that recording instead. |
| `New` | Creates a new clip in the selected track/slot, starts playback and enables overdub. |
| `Shift + New` | Creates the clip in the same way, but does not activate launcher overdub. |
| `Automation` | Toggles Automation Write. Long-press to open the Automation dialog and change the automation mode. |
| `Shift + Automation` | Toggles the transport's clip-launcher automation-write state. |
| `Delete + Automation` | Resets automation overrides. |
| `Fixed Length` | Selects the MIDI clip length used by `New`. The upper row lets you create a clip of the selected length without storing that length as the persistent selection. |

### Editing and clip operations

| Control | Function |
|---|---|
| `Duplicate + Scene pad` | Duplicates a scene. |
| `Duplicate + Track Select` | Duplicates a track. |
| Hold `Duplicate` and select source clip, then destination clip | Copies a clip in Session mode. The source must contain content and the destination must be empty. Release `Duplicate` to complete the operation. |
| `Shift + Duplicate` | Creates a scene from the currently playing clips. |
| `Select + Duplicate` | Creates a new scene at the end of the scene list. |
| `Quantize` | Quantizes the currently selected clip. |
| `Shift + Quantize` or long-press `Quantize` | Opens the Quantize and Groove configuration modes. |
| `Double (Loop)` | Duplicates the content inside the selected clip; it does not duplicate the clip itself. |
| `Undo` | Undoes the last action. `Shift + Undo` performs Redo. |
| `Delete` | Performs the normal delete action. Holding it while touching an encoder resets that value to its default in all modes. Other Delete combinations are mode-dependent. |
| `Shift + Delete` | **PushOneImprovement:** deactivates the selected track, or activates it again. Only in Track and Volume mode, in other modes it does nothing. |

### Metronome, note repeat and performance controls

| Control | Function |
|---|---|
| `Metronome` | Toggles the metronome. Long-press to open metronome settings, including volume and pre-roll. |
| `Shift + Metronome` | Toggles metronome ticks. |
| `Tap Tempo` | Sets tempo by tapping. |
| `Repeat` | Toggles note repeat. Long-press to enter Note Repeat Mode and configure its settings. |
| `Repeat + Scene button` | Changes the note-repeat period. |
| `Shift + Note Repeat + Scene button` | Changes the note-repeat note length. |
| `Select + Note Repeat` | Toggles Fill Mode. |
| `Accent` | Enables the accent/fixed-velocity behaviour in Play and Sequencer modes. Long-press to change the fixed accent value. |
| `Scale` | Activates or deactivates Scale mode. **PushOneImprovement:** `Scale` opens Track Remote and stays there, and `Shift + Scale` activates Scale mode. To leave Scale mode, press and release `Shift`, or press another mode button. While the master track is selected, `Scale` then does nothing. |
| `Shift + Touchstrip` | Opens the touch-strip configuration. The strip can send pitch bend, a MIDI CC, or a mixed mode. In mixed mode, upward movement sends pitch bend and downward movement sends the selected MIDI CC. |
| `Shift + Track` | Toggles VU meters on/off. |
| Hold `Master` | Opens a screen for toggling perspectives and panels. |
| `Footswitch 1` | Sends sustain. |
| `Footswitch 2` | Executes the function selected in the controller preferences. |

### Navigation and general encoders

| Control | Function |
|---|---|
| `Knobs 1–8` | Value encoders. Hold `Shift` while turning an encoder for finer value changes. The parameter being controlled depends on the current mode. |
| `Arrow keys` | Navigate track/device/layer pages and scene banks. In the browser, left/right changes browser tabs. Exact navigation actions can be configured in the preferences. |
| `Browse` | Enters preset-selection mode for the selected device. If no device is selected, opens the browser to add a device. |
| `Add Track` | Opens the menu for inserting tracks. Favourite/preconfigured devices for this menu can be set in the preferences. |

## 3. Device, track state and setup controls

| Control | Function |
|---|---|
| `Add Effect` | Adds a device after the currently selected device. |
| `Shift + Add Effect` | Adds a device before the currently selected device. |
| `Select + Add Effect` | Opens the device favourites menu on the Device page. |
| `Shift + User` | Opens hardware settings such as pad sensitivity. These settings are also available in the script preferences. |
| `Mute` | Selects the mute state for the second row of buttons. The second row then toggles mute for the corresponding tracks. **PushOneImprovement:** does nothing in Track Remote and Project Remote (User mode). |
| `Solo` | Selects the solo state for the second row of buttons. **PushOneImprovement:** does nothing in Track Remote and Project Remote (User mode). |
| `Stop Clip` | Selects stop-clip state for the second row of buttons. In Stop mode, `Shift` with a second-row button triggers the alternative stop function (Bitwig only). |
| `Select + Stop Clip` | Stops all playing clips. |
| `Shift + Select + Stop Clip` | Executes the alternative stop-all-clips function (Bitwig only). |
| `Select + Mute` | Deactivates all mutes. |
| `Select + Solo` | Deactivates all solos. |

### Navigation knobs

| Control | Normal function | Modified function |
|---|---|---|
| **Small Knob 1** | Changes tempo. | `Shift` = fine tempo adjustment. `Select` = arrange loop start; add `Shift` for small adjustments. |
| **Small Knob 2** | Moves the play cursor. | `Shift` = fine adjustment. `Select` = arrange loop length; add `Shift` for small adjustments. |
| **Knob 9** | Changes Master Volume. | `Select + Knob 9` changes arranger zoom. |

## 4. Track and mixer modes

The following modes describe what the eight main encoders and button rows do. Use the dedicated mode buttons to enter them.

### Volume

- **Enter:** Press `Volume`.
- **Eight encoders:** Set the volume of the eight tracks in the current track bank. Hold `Shift` for fine adjustment.
- **First button row:** Selects tracks. With hierarchical track navigation enabled, press the selected group track again to enter the group. Long-press a track button to leave a group.
- **Record + first-row button:** Arms the corresponding track for recording.
- **Delete + first-row button:** Deletes the corresponding track.
- **Select + first-row button:** Selects multiple tracks (Reaper only).
- **Second button row:** Toggles mute, solo or stop-clip state, depending on whether `Mute`, `Solo` or `Stop Clip` is selected.
- **Navigation:** Left/right changes track bank. `Shift + Left/Right` moves the selected track.

### Crossfader

- **Enter:** Press `Volume` twice.
  - **PushOneImprovement:** press `Shift + Volume` instead. Pressing `Volume` again then stays in Volume mode.
- **Eight encoders:** Set the crossfader assignment for the eight tracks in the current track bank.
- Track-selection and button-row behaviour is the same as in Volume mode.

### Pan & Send

- **Enter:** Press `Pan & Send` (press repeatedly to cycle modes).
  - **PushOneImprovement:** press `Shift + Pan & Send` instead. `Pan & Send` alone then opens Volume mode for the FX tracks and stays there; press `Volume` to return to the normal tracks.
- **Eight encoders:** Control pan or Sends 1–6 for the eight tracks in the current track bank. Hold `Shift` for fine adjustment.
- **Enable/disable a send:** Hold `Shift`, also hold `Select`, then touch the encoder for the send.

### Track

- **Enter:** Press `Track`.
- Press the mode button twice to toggle between normal tracks and effect tracks.
  - **PushOneImprovement:** pressing `Track` again stays in Track mode with the same tracks.
  - **PushOneImprovement:** while the master track is selected, `Track` opens Master mode. To get to Track mode, press `Volume`, then `Track`.
- **Eight encoders:** Control volume, pan, crossfader and Sends 1–5 for the selected track. Hold `Shift` for fine adjustment.

### Clip

Press `Clip` to edit clip properties, including:

- Loop
- Play range
- Shuffle
- Accent

### Track details

In track modes, press and release `Select` to open Track Details. This view can edit track states such as enable, solo, mute, record arm and monitor, and can change the track colour. If a layer is selected, a similar view edits the layer. The note insert/edit MIDI channel can also be selected here. With `Shift` held, selecting an already selected group track toggles its expanded/collapsed state.

## 5. Device, Browser, Master and User modes

### Device mode

- **Enter:** Press `Device`.
- **First button row:** Selects devices or parameter banks. Combine a button with `Delete` to delete the device/bank item.
- **Eight encoders:** Control the selected device's eight parameters. Hold `Shift` for fine adjustment. Hold `Delete` and touch an encoder to reset its parameter.
- **Left/right buttons:** Select the previous/next device or parameter bank.
- **Left/right arrows:** Select the previous/next device or parameter page. `Shift + Left/Right` moves the selected device.
- **Second button row:**
  1. Enable/disable the device.
  2. Show/hide the plug-in Remote Controls section.
  3. Toggle extended/small device view.
  4. Enter Chains sub-devices for Bitwig devices with slots.
  5. Toggle between device navigation and parameter-bank navigation.
  6. Pin the device to the controller so DAW selection changes do not switch the controller to another device.
  7. Open/close the plug-in window or a Bitwig device pop-out window.
  8. Navigate up to Track mode.
- Select a group, layer or device with its first-row button. Long-press a first-row button to move up the hierarchy.
- `Mute + Device` toggles the selected device's enabled state.
- Press `Browse` to select another device patch. Hold `Shift` in Preset mode to scroll quickly.
- **Layer modes:** Use `Select + Volume`, `Select + Pan` or `Select + Track` to activate layer modes. Keep `Select` held and press `Pan` repeatedly for the Send modes.

### Browser mode

- **Enter:** Press `Browse`.
- **Encoders 1–7:** Change browser filters.
- **Encoder 8:** Changes the selected patch/result.
- **Tempo encoder:** Changes the value of the last selected browser column.
- **First button row:** Selects the previous patch/filter item.
- **Second button row:** Selects the next patch/filter item.
- `Shift +` the eighth button in the first row toggles preview.
- Left/right arrows switch browser tabs.
- `Delete + touch encoder` resets that filter to its default.
- Press `Browse` again to confirm. Use `Shift + Browse` to cancel.

### Master mode

- **Enter:** Press `Master`.
- **Eight encoders:** Control master-track volume and pan, plus Cue Volume and Cue Mix. Hold `Shift` for fine adjustment.
- The mode provides a control to enable/disable the audio engine.
- Buttons 7 and 8 switch to the previous/next open project.

### User mode

- **Enter:** Press `User`.
- Provides access to project and track parameters.
- **Eight encoders:** Change the value of a mapped parameter. Hold `Shift` for fine adjustment.
- Left/right buttons select the previous/next parameter page.
- First button row selects the parameter page.
- First two buttons in the second row toggle between Project and selected Track parameters.
  - **PushOneImprovement:** while the master track is selected, the second button (Track parameters) does nothing, because the master track has no track remotes.

## 6. Session, pad and sequencer button combinations

These are context-specific actions that are useful to keep alongside the general button reference.

### Session mode

- Press `Session` to enter Session mode. Keep the button held to switch back to Note mode when it is released.
- The grid pads launch or record clips, depending on the clip-launch settings.
- The `1/4` to `1/32t` buttons launch scenes.
- `Shift + Pad` triggers the alternative clip/scene action (Bitwig only).
- `Select + Pad` selects a clip or scene without launching it.
- `Shift + Select` opens the bird's-eye view; each pad represents an 8×8 block of clips.
- Up/down arrows scroll scenes. Hold `Shift` to scroll in blocks of eight.
- In Stop mode (press `Stop Clip`), `Shift +` a first-row button returns that track to the arrangement.
- Press `Fixed Length` to choose the length for new clips.
- Press `Clip` to show the current clip in the editor.
- The ribbon controls the crossfader. Hold `Shift` and touch the ribbon to centre the crossfader.
- `Delete + Pad` deletes a clip. `Delete + Scene pad` deletes a scene.

### Sequencer functions common to most sequencers

- Page left/right moves through the clip. Use the Device In/Out buttons for this navigation.
- Press a pad to enter or delete a note; the pad's velocity is set as well.
- To extend a note, hold its pad briefly and press the pad to its right.
- Hold `Duplicate`, select a source note and then press destination pad(s) to copy the note with its settings.
- Scene buttons change the grid resolution.
- `Shift + Pad` enables/increases note repeat by one step.
- `Shift + Select + Pad` enables/decreases note repeat by one step.
- `Select + Pad` selects a note for editing.
- `Mute + Pad` toggles a note's mute state in the step sequencer.
- Long-press a pad containing a note to enter note-edit mode. Select additional notes by pressing their pads; use `Select` with a note pad to add/remove notes from the edit selection. Pressing an empty pad exits note-edit mode.

### Drum-specific controls

- In Drum Sequencer mode, hold `Delete` and press a drum pad to delete the current clip's MIDI notes for that pad.
- Hold `Mute` or `Solo` and press a drum pad to mute/solo that drum pad.
- Hold `Select` while pressing a drum pad to select it without sounding it.
- `Browse + Drum Pad` opens the browser in Drum and Drum 64 views.
- The Push documentation also describes additional Drum 4, Drum 8, Drum 64 and XoX sequencer layouts; their pad-grid behaviour depends on the selected sequencer mode.

## 7. Preferences that affect controls

| Preference | Effect |
|---|---|
| **Knob Sensitivity Default** | Adjusts normal encoder speed/sensitivity. |
| **Knob Sensitivity Slow** | Adjusts encoder speed when `Shift` is held for fine adjustment. |
| **Stop automation recording on knob release** | Automatically switches automation recording off when an encoder is released after writing an automation value. |
| **Footswitch 2** | Selects the action executed by the second footswitch. Footswitch 1 remains sustain. |
| **Ribbon Mode / CC** | Selects what the touch-strip sends and, for CC mode, which MIDI CC it uses. |
| **Function if Note Repeat is active** | Determines whether the ribbon is used for note repeat while Note Repeat is active, or continues to use its selected mode. |
| **Cursor Keys Track/Scene Options** | Configures what the arrow keys do, including their `Shift` combinations. |
| **VU meters** | Enables/disables meter display; `Shift + Track` also toggles VU meters. |
| **Track navigation** | Flat mode displays all tracks; hierarchical mode shows groups/folders and lets you enter/leave them with the track-select buttons. |
| **Double click PLAY returns to zero** | Enables/disables moving the play cursor to the start of the song with a double-click on `Play`. |
| **Flip arranger and clip record/automation** | Swaps the normal and `Shift` functions of Record and Automation. |
| **Mode after start** | **PushOneImprovement:** selects the mode which is opened when the controller starts: *Track* (default), *Volume*, *Device*, *Clip*, *Track Remote* or *Project Remote*. If the master track is selected at the start, Master mode is opened instead. |

## 8. Important qualifications

- Several combinations are explicitly marked **Bitwig only** in the source manual. They should not be assumed to work in another DAW.
- The manual describes a DrivenByMoss control surface script. A control's behaviour can depend on the active mode, selected track/device, Bitwig preferences and project settings.

---

## Source section map

Use these headings in the [original source chapter](https://github.com/git-moss/DrivenByMoss-Documentation/blob/master/Ableton/Ableton-Push.md) to compare or extend this reference:

| This reference | Source chapter section |
|---|---|
| Global button mappings | `Global Features` |
| Device, track state and setup controls | `Push 1 specifics` |
| Mixer and track modes | `Edit Modes` |
| Device, Browser, Master and User | `Edit Modes` |
| Session and pad gestures | `Session Mode` |
| Sequencer gestures | `Sequencers` |
| Preferences | `Preferences Settings` |
