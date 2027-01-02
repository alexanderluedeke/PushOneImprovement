package de.mossgrabers.controller.ableton.push;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.mossgrabers.controller.ableton.push.support.MockBitwig;
import de.mossgrabers.controller.ableton.push.support.MockPush1;
import de.mossgrabers.controller.ableton.push.support.MockPush1.Light;
import de.mossgrabers.framework.controller.ButtonID;
import de.mossgrabers.framework.mode.Modes;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;


/**
 * Track, Device and Project Remote stay with the master track, Volume and Pan/Send leave it.
 * <p>
 * Each test starts in Volume mode with Track 3 selected.
 */
@DisplayName("Modes with the master track")
class MasterTrackModesTest
{
    private static final ButtonID MASTER         = ButtonID.MASTERTRACK;
    private static final ButtonID DEVICE         = ButtonID.DEVICE;
    private static final ButtonID VOLUME         = ButtonID.VOLUME;
    private static final ButtonID TRACK          = ButtonID.TRACK;
    private static final ButtonID PAN_SEND       = ButtonID.PAN_SEND;
    private static final ButtonID PROJECT_REMOTE = ButtonID.SETUP;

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
    @DisplayName("Master: opens Master mode")
    void masterOpensMasterMode ()
    {
        this.push.press (MASTER);

        this.assertMasterMode ();
    }


    @Test
    @DisplayName("Master, Master: stays in Master mode")
    void masterStaysInMasterMode ()
    {
        this.push.press (MASTER, MASTER);

        this.assertMasterMode ();
    }


    @Test
    @DisplayName("Master, Track: stays in Master mode")
    void trackStaysInMasterMode ()
    {
        this.push.press (MASTER, TRACK);

        this.assertMasterMode ();
    }


    @Test
    @DisplayName("Master, Device, Master: back in Master mode")
    void masterReturnsFromDeviceMode ()
    {
        this.push.press (MASTER, DEVICE, MASTER);

        this.assertMasterMode ();
    }


    @Test
    @DisplayName("Master, Device, Track: back in Master mode")
    void trackReturnsFromDeviceMode ()
    {
        this.push.press (MASTER, DEVICE, TRACK);

        this.assertMasterMode ();
    }


    @Test
    @DisplayName("Master, Project Remote, Track: back in Master mode")
    void trackReturnsFromProjectRemote ()
    {
        this.push.press (MASTER, PROJECT_REMOTE, TRACK);

        this.assertMasterMode ();
    }


    @Test
    @DisplayName("Master, Device: shows the devices of the master track")
    void deviceStaysWithMasterTrack ()
    {
        this.push.press (MASTER, DEVICE);

        this.assertState (Modes.DEVICE_PARAMS, "Master");
        assertEquals (Light.DIM, this.push.light (TRACK));
        assertEquals (Light.BRIGHT, this.push.light (DEVICE));
    }


    @Test
    @DisplayName("Master track selected in Bitwig: opens Master mode")
    void selectionInBitwigOpensMasterMode ()
    {
        this.bitwig.selectMasterTrack ();
        this.push.settle ();

        this.assertMasterMode ();
    }


    @Test
    @DisplayName("Master, Volume: restores the previously selected track")
    void volumeRestoresTrack ()
    {
        this.push.press (MASTER, VOLUME);

        this.assertState (Modes.VOLUME, "Track 3");
    }


    @Test
    @DisplayName("Master, Device, Volume: restores the previously selected track")
    void volumeRestoresTrackAfterDeviceMode ()
    {
        this.push.press (MASTER, DEVICE, VOLUME);

        this.assertState (Modes.VOLUME, "Track 3");
    }


    @Test
    @DisplayName("Master, Project Remote, Volume: restores the previously selected track")
    void volumeRestoresTrackAfterProjectRemote ()
    {
        this.push.press (MASTER, PROJECT_REMOTE, VOLUME);

        this.assertState (Modes.VOLUME, "Track 3");
    }


    @Test
    @DisplayName("Master, Shift + Pan/Send: restores the previously selected track")
    void panSendRestoresTrack ()
    {
        this.push.press (MASTER);
        this.push.hold (ButtonID.SHIFT);
        this.push.press (PAN_SEND);
        this.push.release (ButtonID.SHIFT);

        this.assertState (Modes.PAN, "Track 3");
    }


    @Test
    @DisplayName("Master, Volume, Track: Track mode with the previously selected track")
    void trackModeAfterLeavingWithVolume ()
    {
        this.push.press (MASTER, VOLUME, TRACK);

        this.assertState (Modes.TRACK, "Track 3");
        assertEquals (Light.BRIGHT, this.push.light (TRACK));
    }


    @Test
    @DisplayName("Master track selected in Bitwig, Volume: selects the 1st track of the page")
    void volumeAfterSelectionInBitwig ()
    {
        this.bitwig.selectMasterTrack ();
        this.push.settle ();

        this.push.press (VOLUME);

        this.assertState (Modes.VOLUME, "Track 1");
    }


    @Test
    @DisplayName("Master, Track 2 selected in Bitwig: leaves Master mode")
    void selectionInBitwigLeavesMasterMode ()
    {
        this.push.press (MASTER);
        this.bitwig.selectTrack (2);
        this.push.settle ();

        this.assertState (Modes.VOLUME, "Track 2");
    }


    @Test
    @DisplayName("FX 2, Master, Pan/Send for FX tracks: restores the previously selected FX track")
    void panSendRestoresFxTrack ()
    {
        this.needsPanSendForFxTracks ();
        this.push.press (PAN_SEND);
        this.bitwig.selectFxTrack (2);
        this.push.settle ();

        this.push.press (MASTER, PAN_SEND);

        this.assertState (Modes.VOLUME, "FX 2");
    }


    @Test
    @DisplayName("Master, Pan/Send for FX tracks, Volume: restores the previously selected track")
    void volumeRestoresTrackAfterFxTracks ()
    {
        this.needsPanSendForFxTracks ();

        this.push.press (MASTER, PAN_SEND, VOLUME);

        this.assertState (Modes.VOLUME, "Track 3");
    }


    @Test
    @DisplayName("Master, Pan/Send for FX tracks, Device, Volume: restores the previously selected track")
    void volumeRestoresTrackAfterFxTracksAndDeviceMode ()
    {
        this.needsPanSendForFxTracks ();

        this.push.press (MASTER, PAN_SEND, DEVICE, VOLUME);

        this.assertState (Modes.VOLUME, "Track 3");
    }


    @Test
    @DisplayName("Master, Pan/Send for FX tracks, Master, Volume: restores the previously selected track")
    void volumeRestoresTrackAfterMasterTwice ()
    {
        this.needsPanSendForFxTracks ();

        this.push.press (MASTER, PAN_SEND, MASTER, VOLUME);

        this.assertState (Modes.VOLUME, "Track 3");
    }


    @Test
    @DisplayName("FX 2, Master, Volume, Pan/Send for FX tracks: restores the previously selected FX track")
    void panSendRestoresFxTrackAfterNormalTracks ()
    {
        this.needsPanSendForFxTracks ();
        this.push.press (PAN_SEND);
        this.bitwig.selectFxTrack (2);
        this.push.settle ();

        this.push.press (MASTER, VOLUME, PAN_SEND);

        this.assertState (Modes.VOLUME, "FX 2");
    }


    @Test
    @DisplayName("Another track selected after restoring: Pan/Send and Volume return to that track")
    void restoredTrackIsNotUsedTwice ()
    {
        this.needsPanSendForFxTracks ();
        this.push.press (MASTER, PAN_SEND, VOLUME);
        this.bitwig.selectTrack (5);
        this.push.settle ();

        this.push.press (PAN_SEND, VOLUME);

        this.assertState (Modes.VOLUME, "Track 5");
    }


    /**
     * Pan/Send opens the FX tracks only with feature 03.1. Skips the test if that feature is not
     * merged.
     */
    private void needsPanSendForFxTracks ()
    {
        this.push.press (PAN_SEND);
        Assumptions.assumeTrue (Modes.VOLUME == this.push.activeMode (), "Needs feature 03.1");
        this.push.press (VOLUME);
        this.assertState (Modes.VOLUME, "Track 3");
    }


    private void assertMasterMode ()
    {
        this.assertState (Modes.MASTER, "Master");
        assertEquals (Light.BRIGHT, this.push.light (TRACK));
        assertEquals (Light.DIM, this.push.light (DEVICE));
    }


    private void assertState (final Modes mode, final String selectedTrack)
    {
        assertEquals (mode, this.push.activeMode (), "Active mode");
        assertEquals (selectedTrack, this.bitwig.selectedTrack (), "Selected track");
    }
}
