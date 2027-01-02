package de.mossgrabers.controller.ableton.push;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
 * The Scale button opens Track Remote and the User button opens Project Remote. Shift + Scale opens
 * the scales.
 * <p>
 * Each test starts in Track mode with Track 3 selected.
 */
@DisplayName("Scale and User button")
class TrackRemoteButtonTest
{
    private static final ButtonID SCALE = ButtonID.SCALES;
    private static final ButtonID USER  = ButtonID.SETUP;
    private static final ButtonID SHIFT = ButtonID.SHIFT;

    private final MockBitwig bitwig = new MockBitwig (5, 3);
    private MockPush1        push;


    @BeforeEach
    void startInTrackModeWithTrack3 ()
    {
        this.bitwig.setTrackRemote (1, "Cutoff", "440 Hz");
        this.bitwig.setProjectRemote (1, "Energy", "50 %");

        this.push = new MockPush1 (this.bitwig);
        this.bitwig.selectTrack (3);
        this.push.settle ();

        assertEquals (Modes.TRACK, this.push.activeMode ());
        this.assertLights (Light.DIM, Light.DIM);
    }


    @AfterEach
    void noErrorsWereLogged ()
    {
        assertEquals (List.of (), this.bitwig.getErrors ());
    }


    @Test
    @DisplayName("Scale: opens Track Remote, again: stays there")
    void scaleOpensTrackRemote ()
    {
        this.push.press (SCALE);
        this.assertTrackRemote ();

        this.push.press (SCALE);
        this.assertTrackRemote ();
    }


    @Test
    @DisplayName("User: opens Project Remote, again: stays there")
    void userOpensProjectRemote ()
    {
        this.push.press (USER);
        this.assertProjectRemote ();

        this.push.press (USER);
        this.assertProjectRemote ();
    }


    @Test
    @DisplayName("Scale and User switch between Track Remote and Project Remote")
    void switchesBetweenRemotes ()
    {
        this.push.press (SCALE, USER);
        this.assertProjectRemote ();

        this.push.press (SCALE);
        this.assertTrackRemote ();
    }


    @Test
    @DisplayName("Scale and User open their own remote, whichever was shown before")
    void opensOwnRemoteFromOtherMode ()
    {
        this.push.press (SCALE, ButtonID.DEVICE, USER);
        this.assertProjectRemote ();

        this.push.press (ButtonID.DEVICE, SCALE);
        this.assertTrackRemote ();
    }


    @Test
    @DisplayName("Shift + Scale: opens the scales, from Track mode and from Track Remote")
    void shiftScaleOpensScales ()
    {
        this.pressShiftScale ();
        this.assertScales ();

        this.push.press (SCALE);
        this.assertTrackRemote ();

        this.pressShiftScale ();
        this.assertScales ();
    }


    @Test
    @DisplayName("Scales, hold Shift: shows the scale layout, release it: back to Track mode, as in DrivenByMoss")
    void shiftShowsScaleLayout ()
    {
        this.pressShiftScale ();

        this.push.hold (SHIFT);
        assertEquals (Modes.SCALE_LAYOUT, this.push.activeMode ());

        this.push.release (SHIFT);
        assertEquals (Modes.TRACK, this.push.activeMode ());
    }


    private void pressShiftScale ()
    {
        this.push.hold (SHIFT);
        this.push.press (SCALE);
        this.push.release (SHIFT);
    }


    private void assertTrackRemote ()
    {
        assertEquals (Modes.USER, this.push.activeMode ());
        assertEquals ("Cutoff", this.push.displayCell (1, 1));
        this.assertLights (Light.BRIGHT, Light.DIM);
    }


    private void assertProjectRemote ()
    {
        assertEquals (Modes.USER, this.push.activeMode ());
        assertEquals ("Energy", this.push.displayCell (1, 1));
        this.assertLights (Light.DIM, Light.BRIGHT);
    }


    private void assertScales ()
    {
        assertEquals (Modes.SCALES, this.push.activeMode ());
        this.assertLights (Light.BRIGHT, Light.DIM);
    }


    private void assertLights (final Light scale, final Light user)
    {
        assertEquals (scale, this.push.light (SCALE), "Scale button light");
        assertEquals (user, this.push.light (USER), "User button light");
    }
}
