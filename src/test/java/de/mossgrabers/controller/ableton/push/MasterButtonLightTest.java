package de.mossgrabers.controller.ableton.push;

import static org.junit.jupiter.api.Assertions.assertEquals;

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

import java.util.List;


/**
 * The light of the Master button shows if the master track is selected.
 * <p>
 * Each test starts in Volume mode with Track 3 selected.
 */
@DisplayName("Master button light")
class MasterButtonLightTest
{
    private static final ButtonID MASTER         = ButtonID.MASTERTRACK;
    private static final ButtonID DEVICE         = ButtonID.DEVICE;
    private static final ButtonID VOLUME         = ButtonID.VOLUME;
    private static final ButtonID PROJECT_REMOTE = ButtonID.SETUP;

    private static final ContinuousID KNOB_9 = ContinuousID.MASTER_KNOB;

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
    @DisplayName("Track 3 selected: dim")
    void isDimIfAnotherTrackIsSelected ()
    {
        assertEquals (Light.DIM, this.push.light (MASTER));
    }


    @Test
    @DisplayName("Master mode: blinks slowly")
    void blinksInMasterMode ()
    {
        this.push.press (MASTER);

        assertEquals ("Master", this.bitwig.selectedTrack ());
        assertEquals (Light.BRIGHT_BLINKING_SLOWLY, this.push.light (MASTER));
    }


    @Test
    @DisplayName("Device mode with the devices of the master track: blinks slowly")
    void blinksInDeviceMode ()
    {
        this.push.press (MASTER, DEVICE);

        assertEquals ("Master", this.bitwig.selectedTrack ());
        assertEquals (Light.BRIGHT_BLINKING_SLOWLY, this.push.light (MASTER));
    }


    @Test
    @DisplayName("Project Remote with the master track selected: blinks slowly")
    void blinksInProjectRemote ()
    {
        this.push.press (MASTER, PROJECT_REMOTE);

        assertEquals ("Master", this.bitwig.selectedTrack ());
        assertEquals (Light.BRIGHT_BLINKING_SLOWLY, this.push.light (MASTER));
    }


    @Test
    @DisplayName("Master track selected in Bitwig: blinks slowly")
    void blinksAfterSelectionInBitwig ()
    {
        this.bitwig.selectMasterTrack ();
        this.push.settle ();

        assertEquals (Light.BRIGHT_BLINKING_SLOWLY, this.push.light (MASTER));
    }


    @Test
    @DisplayName("Master, Device, Master: back in Master mode, still blinks slowly")
    void blinkingButtonReturnsToMasterMode ()
    {
        this.push.press (MASTER, DEVICE);
        assertEquals (Modes.DEVICE_PARAMS, this.push.activeMode ());

        this.push.press (MASTER);

        assertEquals (Modes.MASTER, this.push.activeMode ());
        assertEquals ("Master", this.bitwig.selectedTrack ());
        assertEquals (Light.BRIGHT_BLINKING_SLOWLY, this.push.light (MASTER));
    }


    @Test
    @DisplayName("Turn Knob 9 with Track 3 selected: blinks slowly until the knob is released")
    void blinksWhileKnob9IsTurned ()
    {
        this.push.touchKnob (KNOB_9);
        assertEquals (Light.DIM, this.push.light (MASTER));

        this.push.turnKnob (KNOB_9);
        assertEquals (Light.BRIGHT_BLINKING_SLOWLY, this.push.light (MASTER));

        this.push.releaseKnob (KNOB_9);
        assertEquals (Light.DIM, this.push.light (MASTER));
    }


    @Test
    @DisplayName("Turn and release Knob 9 with the master track selected: still blinks slowly")
    void stillBlinksAfterKnob9IsReleased ()
    {
        this.push.press (MASTER, DEVICE);

        this.push.touchKnob (KNOB_9);
        this.push.turnKnob (KNOB_9);
        this.push.releaseKnob (KNOB_9);

        assertEquals (Light.BRIGHT_BLINKING_SLOWLY, this.push.light (MASTER));
    }


    @Test
    @DisplayName("Master, Track 2 selected in Bitwig: dim again")
    void isDimAfterSelectingAnotherTrack ()
    {
        this.push.press (MASTER);
        this.bitwig.selectTrack (2);
        this.push.settle ();

        assertEquals (Light.DIM, this.push.light (MASTER));
    }


    @Test
    @DisplayName("Hold Master with Track 3 selected: bright in Frame mode")
    void isBrightInFrameMode ()
    {
        this.push.hold (MASTER);
        assertEquals (Modes.FRAME, this.push.activeMode ());
        assertEquals (Light.BRIGHT, this.push.light (MASTER));

        this.push.release (MASTER);
        assertEquals (Modes.VOLUME, this.push.activeMode ());
        assertEquals (Light.DIM, this.push.light (MASTER));
    }


    @Test
    @DisplayName("Hold Master with the master track selected: still blinks slowly in Frame mode")
    void blinksInFrameModeWithMasterTrack ()
    {
        this.push.press (MASTER, DEVICE);

        this.push.hold (MASTER);

        assertEquals (Modes.FRAME, this.push.activeMode ());
        assertEquals (Light.BRIGHT_BLINKING_SLOWLY, this.push.light (MASTER));
    }
}
