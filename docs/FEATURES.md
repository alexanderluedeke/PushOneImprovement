# Feature Documentation


---

### Touching Knob 9 (Master Volume) should not switch automatically to Master Mode View
Ableton Push One:

Touching Knob 9 (Master Volume) should not switch automatically to Master Mode View. This has the advantage that accidentally touching the button does not change the view, and that the Master Volume and, for example, the volume of a track can be adjusted at the same time.

While turning Knob 9, the master volume is shown without leaving the current mode:

- The 8 scene buttons right of the pads show the volume as a yellow meter, filled from the bottom button up. The meter follows the height of the master fader as Bitwig draws it: each button covers an eighth of the fader's height and lights dim from a quarter of it, bright from three quarters, so the meter rounds to the nearest half button. For example, at a quarter of the fader height buttons 1 and 2 are bright, at half the height buttons 1 to 4, at three quarters buttons 1 to 6.
- The volume value in dB is shown in the top right corner of the display.
- The Master button blinks slowly, as a hint that the scene buttons show the master volume.
- The indicator appears only once the volume is actually changed. Just touching the knob shows nothing.
- It disappears as soon as the knob is released.
- It is not shown in Master mode, which already shows the master volume.


---

### The *Master* button shows if the master track is selected

Ableton Push One:

| Master button | Meaning |
|---|---|
| bright, blinking slowly | The master track is selected, in Master mode or another mode, e.g. Device mode with the devices of the master track |
| bright | The *Master* button is held to show the Frame mode while another track is selected |
| dim | Another track is selected, like the other buttons which are not active |

- Press the blinking Master button in another mode to go back to Master mode.
- It also blinks slowly while Knob 9 (Master Volume) is turned and the scene buttons show the master volume.
- The modification applies to Push 1 only, leaving Push 2 and Push 3 unchanged.


---

### Ignore *Volume* button double press

Ableton Push One: 
1. Volume button: A normal press activates Volume View Mode. Further presses do nothing; they must not switch to Crossfader mode.
2. SHIFT + VOLUME: Opens Crossfader mode, preserving the existing functionality of the second press through this alternative shortcut.
3. Push 1 only: Push 2 and other controllers remain unchanged.


---

### *Pan/Send button* switches to the FX-track bank and activates Volume mode

Ableton Push One: 

- Repeated presses: stays in FX Volume mode; it does not switch back.
- SHIFT + Pan/Send: retains the original Pan/Send functionality.


---

### *Volume* and *Pan/Send* button show if you work on normal or FX tracks

Ableton Push One:

The *Volume* button stands for the normal tracks and the *Pan/Send* button for the FX tracks. After switching to another mode, the button of the tracks you work on blinks:

| | *Volume* button | *Pan/Send* button |
|---|---|---|
| Volume mode, normal tracks | bright | dim |
| Volume mode, FX tracks | dim | bright |
| Track, Device, Clip mode or Track Remote, normal tracks | bright, blinking slowly | dim |
| Track, Device, Clip mode or Track Remote, FX tracks | dim | bright, blinking slowly |
| Pan or Send mode (*SHIFT + Pan/Send*) | dim | bright |
| Project Remote | dim | dim |
| Master track selected, in Master, Device or Clip mode | dim | dim |

- Press the blinking button to go back to Volume mode with the same tracks. It is bright again.
- Only the lights change, the buttons work as before.
- The lights follow the tracks shown on the Push. Selecting an FX track with the mouse in Bitwig doesn't switch the Push to the FX tracks, so the *Volume* button keeps blinking.
- The modification applies to Push 1 only, leaving Push 2 and Push 3 unchanged.


---

### Row 1 button of the selected FX track is lit

Ableton Push:

In the track modes, e.g. Volume mode, the Row 1 button of the selected track is orange, bright, and the buttons of the other tracks are yellow, dim. With the FX tracks this didn't work: no button or the button of a wrong FX track was orange.

- The button of the selected FX track is now orange, bright, as for the normal tracks.
- If a normal track is selected while the Push shows the FX tracks, no button is orange.
- The bugfix applies to Push 2 and Push 3, too, since they use the same code.


---

### *SHIFT + DELETE* toggles track de-activation

Ableton Push One: 

- SHIFT + DELETE toggles track de-activation, but only in *Track* or *Volume* mode. In every other mode, *SHIFT + DELETE* does nothing.
- Deactivating a track keeps its record arm, so a re-activated track is armed again as before. While the track is deactivated:
    - Session view: the pads of its empty slots stay off, even if the track is armed (no red column). Pressing them does nothing.
    - Row 1 button: see "Indicate selected deactivated track" (green, dim if the track is selected, off otherwise).
    - Row 2 button: off. It doesn't show the mute or solo state.
- Normal *DELETE* continues to perform its existing deletion operation.
- If no track is selected, nothing happens.
- The modification applies to Push 1 only, leaving Push 2 and Push 3 unchanged.

---

### Special characters no longer break the display

Ableton Push One:

The display can't show characters like *±* or *ä*. If a text contained one, e.g. the value *±0 st* of a parameter, the Push ignored the whole display row and kept the old text. For example, Track Remote still showed the values of Project Remote.

- Such characters are replaced before they are sent, e.g. *±* with *+-* and *ä* with *ae*.
- If the text gets too long for its display cell, it is cut off. The texts next to it stay in their place.
- The bugfix applies to Push 1 only, leaving Push 2 and Push 3 unchanged.


---

### Indicate selected deactivated track

Ableton Push: If the selected track is deactivated the track is indicated by a green glowing button.

---

### Direct switch to the track remote parameter of the current active track

Ableton Push One: 
- *SCALE* button: Directly open Track Remote parameters
- *SCALE* button again: Stay in Track Remote view
- *SHIFT + SCALE*: Open the original Scales View
- *SHIFT* while in Scales View: Preserve the existing Scale Layout behaviour

---

### Persistent *Mute/Solo* LED indication

Ableton Push:

Project-wide mute and solo state are checked independently; the corresponding button blinks outside its mode, 
while an active Mute or Solo mode takes priority and stays steadily lit.

Behaviour
- When *Mute* mode is active, the Mute button is steadily illuminated regardless of whether any track is muted.
- When *Mute* mode is inactive, the Mute button slowly blinks if any track in the project is muted; otherwise it is off.
- When *Solo* mode is active, the Solo button is steadily illuminated regardless of whether any track is soloed.
- When *Solo* mode is inactive, the Solo button slowly blinks if any track in the project is soloed; otherwise it is off.
- *Mute* and *Solo* are independent and may blink at the same time.
- Removing all mutes or all solos stops the corresponding blinking automatically.


---

### Track Remote is off for the master track

Ableton Push One:

In Bitwig the master track has no track remotes, only the project remotes. While the master track is selected:

- *SCALE* button: off, pressing it does nothing. *SHIFT + SCALE* still opens the Scales View.
- *User* button: opens Project Remote, the master track stays selected.
- Row 2 button 2 in Project Remote, which switches to Track Remote: off, pressing it does nothing.
- The modification applies to Push 1 only, leaving Push 2 and Push 3 unchanged.


---

### *Mute* and *Solo* button are off in Track Remote and Project Remote

Ableton Push One:

The *Mute* and *Solo* buttons select if the Row 2 buttons mute or solo the tracks. In Track Remote and Project Remote the Row 2 buttons don't do that, therefore:

- *Mute* and *Solo* button: off, pressing them does nothing. They also don't blink if a track in the project is muted or soloed.
- After leaving Track Remote or Project Remote, both buttons show their state again. The selection of *Mute* or *Solo* is kept.
- *Select + Mute* and *Select + Solo* still clear all mutes or solos of the project.
- The modification applies to Push 1 only, leaving Push 2 and Push 3 unchanged.


---

### Pressing *Clip* button twice controller stays in clip mode

Ableton Push One:
- Press *Clip* from Track mode: Switch to Clip
- Press *Clip* again: Stay in Clip
- Press *Volume*: Switch to Volume
- Press *Track*: Switch to Track


---

### Highlight the device selected with the Push in Bitwig

Ableton Push One:

Selecting a device with a Row 1 button in Device mode selects it in Bitwig, but Bitwig only highlights it faintly. Clicking the device in Bitwig highlights it clearly.

- After a device is selected with a Row 1 button, the Device Panel gets the focus and the selected device is highlighted as after a click. If the Device Panel is hidden, it is shown.
- Pressing the Device button highlights the current device in the same way, also if Device mode is already active. If the track has no devices, nothing is highlighted.
- Pressing the Row 1 button of the selected device again works as before.
- The modification applies to Push 1 only, leaving Push 2 and Push 3 unchanged.


---

### Bitwig shows the panels that match the Push mode

Ableton Push One:

Switching the mode on the Push shows and hides panels in Bitwig:

| Mode | Inspector Panel | Device Panel | Project Panel |
|---|---|---|---|
| Track | shown | shown | hidden |
| Volume | shown | shown | shown |
| Device (including chains and layers) | hidden | shown | hidden |
| Track Remote (User mode) | shown | shown | hidden |
| Project Remote (User mode) | hidden | hidden | shown |
| Master | hidden | shown | shown |

- Other modes, e.g. Pan/Send or Clip mode, leave the panels as they are.
- The panels only change when the mode changes. A panel opened or closed with the mouse stays that way until then.
- Bitwig shows only one panel per area. The Device Panel replaces an open note or automation editor, the Project Panel replaces the browser. This also happens when the panel is hidden for a mode.
- Bitwig doesn't tell a controller if a panel is visible. To hide a panel, it is shown first, so it can flicker.
- Setup in the Bitwig controller settings of the Push 1: in *PushOneImprovement*, *Panels follow the Push mode* is *On* by default. Set it to *Off* to leave the panels as they are.
- The modification applies to Push 1 only, leaving Push 2 and Push 3 unchanged.


---

### Choose the mode the Push starts with

Ableton Push One:

- Setup in the Bitwig controller settings of the Push 1: in *PushOneImprovement*, set *Mode after start* to *Track* (default), *Volume*, *Device*, *Clip*, *Track Remote* or *Project Remote*.
- The mode is opened once when the controller starts, e.g. with Bitwig or after turning the controller off and on. Changing the setting has no effect until then.
- The Push never changes this setting itself. *Display Mode* in the *Debug* section is different: it is only for testing, and the *Track* button overwrites it.
- If the master track is selected in Bitwig when the controller starts, the Push shows Master mode instead.
- If *Panels follow the Push mode* is *On*, Bitwig shows the panels of the chosen mode after the start.
- The modification applies to Push 1 only, leaving Push 2 and Push 3 unchanged.


---

### Leaving Master mode selects the previous track again

Ableton Push One:

The *Master* button selects the master track. The track which was selected before is now selected again when you leave Master mode.

- Press *Volume* or *Pan/Send*: selects the previous track, also if you opened another mode in between, e.g. Device mode with the devices of the master track.
- If the previous track isn't on the current page any more, the first track of the page is selected.
- Press *Master* again in Master mode: stay in Master mode.
- The bugfix applies to Push 1 only, leaving Push 2 and Push 3 unchanged.


---

### *Track* and *Device* button stay with the master track

Ableton Push One:

The *Master* button shows that you work on the master track, the *Track* and *Device* buttons show which part of it you see:

| | *Master* button | *Track* button | *Device* button |
|---|---|---|---|
| Master mode | bright, blinking slowly | bright | dim |
| Device mode with the devices of the master track | bright, blinking slowly | dim | bright |

- Press *Device* in Master mode: shows the devices of the master track
- Press *Track* or *Master* there: back to Master mode
- Press *Track* or *Master* in Master mode: stay in Master mode
- Press *Volume* or *Pan/Send*: leave the master track and restore the previously selected track. If the master track was selected in Bitwig and not with the *Master* button, the first track of the current page is selected.
- Switching between the normal and the FX tracks keeps the previous track, too: after *Master*, *Pan/Send*, *Volume*, it is selected again. The same applies to an FX track after *Master*, *Volume*, *Pan/Send*.
- To get from Master mode to Track mode, press *Volume*, then *Track*.
- The modification applies to Push 1 only, leaving Push 2 and Push 3 unchanged.


---

### The info icon in the Bitwig controller settings opens the Push 1 controls reference

Ableton Push One:

- In the Bitwig controller settings, the info icon of the Push 1 opens the [Push 1 controls reference](https://github.com/alexanderluedeke/PushOneImprovement/blob/integration/docs/Ableton-Push-Controls.md) in the browser. Before, it opened the DrivenByMoss manual.
- It needs an internet connection and always shows the newest released version.
- All other controllers, including Push 2 and Push 3, still open the DrivenByMoss manual.

