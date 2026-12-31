package de.mossgrabers.controller.ableton.push;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.mossgrabers.controller.ableton.push.MockPush1.Light;
import de.mossgrabers.framework.controller.ButtonID;
import de.mossgrabers.framework.mode.Modes;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;


/**
 * The master track has no track remotes, only the project remotes. The Scale button is set to open
 * Track Remote.
 * <p>
 * Each test starts in Volume mode with Track 3 selected.
 */
@DisplayName("Track Remote with the master track")
class MasterTrackRemoteTest
{
    private static final ButtonID MASTER         = ButtonID.MASTERTRACK;
    private static final ButtonID DEVICE         = ButtonID.DEVICE;
    private static final ButtonID VOLUME         = ButtonID.VOLUME;
    private static final ButtonID TRACK_REMOTE   = ButtonID.SCALES;
    private static final ButtonID PROJECT_REMOTE = ButtonID.SETUP;
    private static final ButtonID ROW2_BUTTON2   = ButtonID.ROW2_2;

    private static final String   SCALE_SETTING  = "Scale button switches to Track Remote parameters";

    private final MockBitwig bitwig = new MockBitwig (5, 3);
    private MockPush1        push;


    @BeforeEach
    void startInVolumeModeWithTrack3 ()
    {
        this.push = new MockPush1 (this.bitwig);
        this.push.changeSetting (SCALE_SETTING, "On");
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
    @DisplayName("Track 3, Scale: opens Track Remote")
    void scaleOpensTrackRemote ()
    {
        this.push.press (TRACK_REMOTE);

        this.assertTrackRemoteOfTrack3 ();
    }


    @Test
    @DisplayName("Master, Scale: off, does nothing")
    void scaleDoesNothingInMasterMode ()
    {
        this.push.press (MASTER);
        assertEquals (Light.OFF, this.push.light (TRACK_REMOTE));

        this.push.press (TRACK_REMOTE);
        assertEquals (Modes.MASTER, this.push.activeMode ());
        assertEquals (Light.OFF, this.push.light (TRACK_REMOTE));
    }


    @Test
    @DisplayName("Master, Device, Scale: off, does nothing")
    void scaleDoesNothingInDeviceMode ()
    {
        this.push.press (MASTER, DEVICE, TRACK_REMOTE);

        assertEquals (Modes.DEVICE_PARAMS, this.push.activeMode ());
        assertEquals (Light.OFF, this.push.light (TRACK_REMOTE));
    }


    @Test
    @DisplayName("Master, Shift + Scale: opens the Scales view")
    void shiftScaleOpensScales ()
    {
        this.push.press (MASTER);
        this.push.hold (ButtonID.SHIFT);
        this.push.press (TRACK_REMOTE);
        this.push.release (ButtonID.SHIFT);

        assertEquals (Modes.SCALES, this.push.activeMode ());
    }


    @Test
    @DisplayName("Master, Scale with its original function: dim, opens the Scales view")
    void originalScaleButton ()
    {
        this.push.changeSetting (SCALE_SETTING, "Off");
        this.push.press (MASTER);
        assertEquals (Light.DIM, this.push.light (TRACK_REMOTE));

        this.push.press (TRACK_REMOTE);
        assertEquals (Modes.SCALES, this.push.activeMode ());
    }


    @Test
    @DisplayName("Master, User: opens Project Remote, the master track stays selected")
    void userOpensProjectRemote ()
    {
        this.push.press (MASTER, PROJECT_REMOTE);

        this.assertProjectRemoteOfMasterTrack ();
    }


    @Test
    @DisplayName("Track 3, Scale, Master, User: opens Project Remote, not Track Remote")
    void projectRemoteAfterTrackRemote ()
    {
        this.push.press (TRACK_REMOTE, MASTER, PROJECT_REMOTE);

        this.assertProjectRemoteOfMasterTrack ();
    }


    @Test
    @DisplayName("Master, User, Row 2 button 2: off, does nothing")
    void row2DoesNotSwitchToTrackRemote ()
    {
        this.push.press (MASTER, PROJECT_REMOTE);
        assertTrue (this.push.isOff (ROW2_BUTTON2));

        this.push.press (ROW2_BUTTON2);
        this.assertProjectRemoteOfMasterTrack ();
    }


    @Test
    @DisplayName("Track 3, User, Row 2 button 2: switches to Track Remote")
    void row2SwitchesToTrackRemote ()
    {
        this.push.press (PROJECT_REMOTE);
        assertFalse (this.push.isOff (ROW2_BUTTON2));

        this.push.press (ROW2_BUTTON2);
        this.assertTrackRemoteOfTrack3 ();
    }


    private void assertProjectRemoteOfMasterTrack ()
    {
        assertEquals (Modes.USER, this.push.activeMode ());
        assertEquals ("Master", this.bitwig.selectedTrack ());
        assertEquals (Light.BRIGHT, this.push.light (PROJECT_REMOTE));
        assertEquals (Light.OFF, this.push.light (TRACK_REMOTE));
    }


    private void assertTrackRemoteOfTrack3 ()
    {
        assertEquals (Modes.USER, this.push.activeMode ());
        assertEquals ("Track 3", this.bitwig.selectedTrack ());
        assertEquals (Light.DIM, this.push.light (PROJECT_REMOTE));
        assertEquals (Light.BRIGHT, this.push.light (TRACK_REMOTE));
    }
}
