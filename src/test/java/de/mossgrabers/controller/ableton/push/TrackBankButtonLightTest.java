package de.mossgrabers.controller.ableton.push;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.mossgrabers.controller.ableton.push.support.MockBitwig;
import de.mossgrabers.controller.ableton.push.support.MockPush1;
import de.mossgrabers.controller.ableton.push.support.MockPush1.Light;
import de.mossgrabers.framework.controller.ButtonID;
import de.mossgrabers.framework.mode.Modes;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;


/**
 * The lights of the Volume and Pan/Send buttons show if the normal or the FX tracks are active.
 * <p>
 * Each test starts in Volume mode with Track 3 selected.
 */
@DisplayName("Volume and Pan/Send button lights")
class TrackBankButtonLightTest
{
    private static final ButtonID VOLUME          = ButtonID.VOLUME;
    private static final ButtonID PAN_SEND        = ButtonID.PAN_SEND;
    private static final ButtonID TRACK           = ButtonID.TRACK;
    private static final ButtonID DEVICE          = ButtonID.DEVICE;
    private static final ButtonID CLIP            = ButtonID.CLIP;
    private static final ButtonID MASTER          = ButtonID.MASTERTRACK;
    private static final ButtonID PROJECT_REMOTE  = ButtonID.SETUP;
    // Only in Project Remote
    private static final ButtonID TO_TRACK_REMOTE = ButtonID.ROW2_2;

    private final MockBitwig bitwig = new MockBitwig (5, 3);
    private MockPush1        push;


    @BeforeEach
    void startInVolumeModeWithTrack3 ()
    {
        this.push = new MockPush1 (this.bitwig);
        this.bitwig.selectTrack (3);
        this.push.settle ();
        this.push.press (VOLUME);

        assertEquals (Modes.VOLUME, this.push.activeMode ());
        assertEquals ("Track 3", this.bitwig.selectedTrack ());
    }


    @AfterEach
    void noErrorsWereLogged ()
    {
        assertEquals (List.of (), this.bitwig.getErrors ());
    }


    @Test
    @DisplayName("Normal tracks: Volume is bright in Volume mode and blinks in the other track modes")
    void volumeShowsNormalTracks ()
    {
        this.assertLights (Light.BRIGHT, Light.DIM);

        this.assertInTrackModes (Light.BRIGHT_BLINKING_SLOWLY, Light.DIM);

        this.push.press (VOLUME);
        this.assertLights (Light.BRIGHT, Light.DIM);
    }


    @Test
    @DisplayName("FX tracks: Pan/Send is bright in Volume mode and blinks in the other track modes")
    void panSendShowsFxTracks ()
    {
        this.push.press (PAN_SEND);
        this.assertLights (Light.DIM, Light.BRIGHT);

        this.assertInTrackModes (Light.DIM, Light.BRIGHT_BLINKING_SLOWLY);

        this.push.press (PAN_SEND);
        this.assertLights (Light.DIM, Light.BRIGHT);
    }


    @Test
    @DisplayName("Press the blinking button: back in Volume mode with the same tracks")
    void blinkingButtonKeepsTracks ()
    {
        this.push.press (DEVICE, VOLUME);
        this.assertVolumeModeWith ("Track 1");

        this.push.press (PAN_SEND, DEVICE, PAN_SEND);
        this.assertVolumeModeWith ("FX 1");
    }


    @Test
    @DisplayName("Volume in Device mode of an FX track: back to the normal tracks")
    void volumeLeavesFxTracks ()
    {
        this.push.press (PAN_SEND, DEVICE, VOLUME);
        this.assertLights (Light.BRIGHT, Light.DIM);

        this.push.press (DEVICE);
        this.assertLights (Light.BRIGHT_BLINKING_SLOWLY, Light.DIM);
    }


    @Test
    @DisplayName("Shift + Pan/Send: Pan/Send is bright, nothing blinks")
    void nothingBlinksInPanMode ()
    {
        this.push.hold (ButtonID.SHIFT);
        this.push.press (PAN_SEND);
        this.push.release (ButtonID.SHIFT);

        assertEquals (Modes.PAN, this.push.activeMode ());
        this.assertLights (Light.DIM, Light.BRIGHT);
    }


    @Test
    @DisplayName("FX tracks, Shift + Pan/Send: Pan/Send is bright, nothing blinks")
    void nothingBlinksInPanModeWithFxTracks ()
    {
        this.push.press (PAN_SEND);
        this.push.hold (ButtonID.SHIFT);
        this.push.press (PAN_SEND);
        this.push.release (ButtonID.SHIFT);

        assertEquals (Modes.PAN, this.push.activeMode ());
        this.assertLights (Light.DIM, Light.BRIGHT);
    }


    @Test
    @DisplayName("Shift + Pan/Send, Track on normal tracks: Volume blinks")
    void volumeBlinksAfterPanMode ()
    {
        this.push.hold (ButtonID.SHIFT);
        this.push.press (PAN_SEND);
        this.push.release (ButtonID.SHIFT);
        this.push.press (TRACK);

        assertEquals (Modes.TRACK, this.push.activeMode ());
        this.assertLights (Light.BRIGHT_BLINKING_SLOWLY, Light.DIM);
    }


    @Test
    @DisplayName("FX track selected in Bitwig: the Push stays on the normal tracks, Volume blinks")
    void volumeBlinksAfterSelectingFxTrackInBitwig ()
    {
        this.push.press (DEVICE);
        this.bitwig.selectFxTrack (1);
        this.push.settle ();

        assertEquals ("FX 1", this.bitwig.selectedTrack ());
        assertEquals (Modes.DEVICE_PARAMS, this.push.activeMode ());
        this.assertLights (Light.BRIGHT_BLINKING_SLOWLY, Light.DIM);
    }


    @Test
    @DisplayName("Project Remote: both are dim")
    void bothAreDimInProjectRemote ()
    {
        this.push.press (PROJECT_REMOTE);

        assertEquals (Modes.USER, this.push.activeMode ());
        this.assertLights (Light.DIM, Light.DIM);
    }


    @Test
    @DisplayName("FX tracks, Project Remote: both are dim")
    void bothAreDimInProjectRemoteWithFxTracks ()
    {
        this.push.press (PAN_SEND, PROJECT_REMOTE);

        assertEquals (Modes.USER, this.push.activeMode ());
        this.assertLights (Light.DIM, Light.DIM);
    }


    @Test
    @DisplayName("Master track selected: both are dim")
    void bothAreDimWithMasterTrack ()
    {
        this.push.press (MASTER);
        assertEquals ("Master", this.bitwig.selectedTrack ());
        this.assertLights (Light.DIM, Light.DIM);

        this.push.press (DEVICE);
        assertEquals (Modes.DEVICE_PARAMS, this.push.activeMode ());
        assertEquals ("Master", this.bitwig.selectedTrack ());
        this.assertLights (Light.DIM, Light.DIM);

        this.push.press (CLIP);
        assertEquals (Modes.CLIP, this.push.activeMode ());
        assertEquals ("Master", this.bitwig.selectedTrack ());
        this.assertLights (Light.DIM, Light.DIM);
    }


    private void assertVolumeModeWith (final String firstTrack)
    {
        assertEquals (Modes.VOLUME, this.push.activeMode ());
        // The names of the tracks are in row 4
        assertTrue (this.push.displayRow (4).contains (firstTrack), this.push.displayRow (4));
    }


    private void assertInTrackModes (final Light volume, final Light panSend)
    {
        this.push.press (TRACK);
        assertEquals (Modes.TRACK, this.push.activeMode ());
        this.assertLights (volume, panSend);

        this.push.press (DEVICE);
        assertEquals (Modes.DEVICE_PARAMS, this.push.activeMode ());
        this.assertLights (volume, panSend);

        this.push.press (CLIP);
        assertEquals (Modes.CLIP, this.push.activeMode ());
        this.assertLights (volume, panSend);

        this.push.press (PROJECT_REMOTE, TO_TRACK_REMOTE);
        assertEquals (Modes.USER, this.push.activeMode ());
        this.assertLights (volume, panSend);
    }


    private void assertLights (final Light volume, final Light panSend)
    {
        assertEquals (volume, this.push.light (VOLUME), "Volume button light");
        assertEquals (panSend, this.push.light (PAN_SEND), "Pan/Send button light");
    }
}
