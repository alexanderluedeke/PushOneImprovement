package de.mossgrabers.controller.ableton.push;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.mossgrabers.controller.ableton.push.controller.PushColorManager;
import de.mossgrabers.controller.ableton.push.support.MockBitwig;
import de.mossgrabers.controller.ableton.push.support.MockPush1;
import de.mossgrabers.controller.ableton.push.support.MockPush1.Light;
import de.mossgrabers.framework.controller.ButtonID;
import de.mossgrabers.framework.controller.ContinuousID;
import de.mossgrabers.framework.mode.Modes;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;


/**
 * Knob 9 changes the master volume without leaving the current mode. While it is turned, the scene
 * buttons show the volume as a meter.
 * <p>
 * Each test starts in Track mode with Track 3 selected and the master fader at half its height.
 */
@DisplayName("Master volume with Knob 9")
class MasterVolumeKnobTest
{
    private static final ContinuousID KNOB_9 = ContinuousID.MASTER_KNOB;
    private static final ButtonID     MASTER = ButtonID.MASTERTRACK;

    private final MockBitwig bitwig = new MockBitwig (5, 3);
    private MockPush1        push;
    private String           sceneButtonsBefore;


    @BeforeEach
    void startInTrackModeWithTrack3 ()
    {
        this.bitwig.setMasterVolume ("-14.4 dB");
        this.push = new MockPush1 (this.bitwig);
        this.bitwig.selectTrack (3);
        this.push.settle ();
        this.sceneButtonsBefore = this.sceneButtons ();

        assertEquals (Modes.TRACK, this.push.activeMode ());
        assertEquals ("Track 3", this.bitwig.selectedTrack ());
    }


    @AfterEach
    void noErrorsWereLogged ()
    {
        assertEquals (List.of (), this.bitwig.getErrors ());
    }


    @Test
    @DisplayName("Touch: stays in Track mode and shows nothing")
    void touchingShowsNothing ()
    {
        this.push.touchKnob (KNOB_9);

        assertEquals (Modes.TRACK, this.push.activeMode ());
        this.assertVolumeIsNotShown ();
        assertFalse (this.bitwig.wasMasterVolumeChanged ());
    }


    @Test
    @DisplayName("Turn: changes the master volume and stays in Track mode")
    void turningStaysInTrackMode ()
    {
        this.touchAndTurn ();

        assertTrue (this.bitwig.wasMasterVolumeChanged ());
        assertEquals (Modes.TRACK, this.push.activeMode ());
        assertEquals ("Track 3", this.bitwig.selectedTrack ());
    }


    @Test
    @DisplayName("Turn: the volume is in the top right corner of the display")
    void turningShowsVolumeOnDisplay ()
    {
        this.touchAndTurn ();

        assertTrue (this.push.displayRow (1).endsWith (" -14.4 dB"), this.push.displayRow (1));
    }


    @Test
    @DisplayName("Turn: the Master button blinks slowly")
    void turningLetsMasterButtonBlink ()
    {
        this.touchAndTurn ();

        assertEquals (Light.BRIGHT_BLINKING_SLOWLY, this.push.light (MASTER));
    }


    /**
     * The meter has one character for each scene button, from the bottom to the top: # is yellow,
     * bright, + is yellow, dim and . is off.
     */
    @ParameterizedTest(name = "{0}: {1} ({2})")
    @CsvSource(
    {
        "-inf dB,  ........, bottom of the fader",
        "-45.0 dB, +......., 1/16 of the fader height",
        "-32.1 dB, ##......, 1/4 of the fader height",
        "-14.4 dB, ####...., 1/2 of the fader height",
        "-12.0 dB, ####+..., 9/16 of the fader height",
        "-4.7 dB,  ######.., 3/4 of the fader height",
        "+6.0 dB,  ########, top of the fader"
    })
    @DisplayName("Turn: the scene buttons show the height of the master fader")
    void meterShowsFaderHeight (final String volume, final String meter, final String description)
    {
        this.bitwig.setMasterVolume (volume);

        this.touchAndTurn ();

        assertEquals (meter, this.sceneButtons ());
    }


    @Test
    @DisplayName("Keep turning: the meter and the display follow the volume")
    void meterFollowsVolume ()
    {
        this.touchAndTurn ();
        assertEquals ("####....", this.sceneButtons ());

        this.bitwig.setMasterVolume ("-4.7 dB");
        this.push.turnKnob (KNOB_9);

        assertEquals ("######..", this.sceneButtons ());
        assertTrue (this.push.displayRow (1).endsWith (" -4.7 dB"), this.push.displayRow (1));
    }


    @Test
    @DisplayName("Release: the volume disappears, still in Track mode")
    void releasingHidesVolume ()
    {
        this.touchAndTurn ();
        this.push.releaseKnob (KNOB_9);

        assertEquals (Modes.TRACK, this.push.activeMode ());
        this.assertVolumeIsNotShown ();
    }


    @Test
    @DisplayName("Touch again after a release: shows nothing until the knob is turned")
    void touchingAgainShowsNothing ()
    {
        this.touchAndTurn ();
        this.push.releaseKnob (KNOB_9);
        this.push.touchKnob (KNOB_9);

        this.assertVolumeIsNotShown ();
    }


    @Test
    @DisplayName("Turn in Master mode: no meter, since the mode shows the volume")
    void noMeterInMasterMode ()
    {
        this.push.press (MASTER);
        assertEquals (Modes.MASTER, this.push.activeMode ());
        final String before = this.sceneButtons ();

        this.touchAndTurn ();

        assertTrue (this.bitwig.wasMasterVolumeChanged ());
        assertEquals (Modes.MASTER, this.push.activeMode ());
        assertEquals (before, this.sceneButtons ());
    }


    @Test
    @DisplayName("Select + turn: changes the zoom, not the volume, and shows nothing")
    void zoomingShowsNothing ()
    {
        this.push.hold (ButtonID.SELECT);
        this.touchAndTurn ();

        assertFalse (this.bitwig.wasMasterVolumeChanged ());
        assertEquals (this.sceneButtonsBefore, this.sceneButtons ());
    }


    private void touchAndTurn ()
    {
        this.push.touchKnob (KNOB_9);
        this.push.turnKnob (KNOB_9);
    }


    private void assertVolumeIsNotShown ()
    {
        assertEquals (this.sceneButtonsBefore, this.sceneButtons ());
        assertFalse (this.push.displayRow (1).contains ("dB"), this.push.displayRow (1));
        assertEquals (Light.DIM, this.push.light (MASTER));
    }


    /** Get the lights of the scene buttons, from the bottom to the top. */
    private String sceneButtons ()
    {
        final StringBuilder lights = new StringBuilder ();
        for (int i = 7; i >= 0; i--)
        {
            final int value = this.push.lightValue (ButtonID.get (ButtonID.SCENE1, i));
            if (value == PushColorManager.PUSH1_COLOR_SCENE_YELLOW_HI)
                lights.append ('#');
            else if (value == PushColorManager.PUSH1_COLOR_SCENE_YELLOW)
                lights.append ('+');
            else if (value == PushColorManager.PUSH1_COLOR_BLACK)
                lights.append ('.');
            else
                lights.append ('?');
        }
        return lights.toString ();
    }
}
