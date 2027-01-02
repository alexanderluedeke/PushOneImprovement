package de.mossgrabers.controller.ableton.push;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.mossgrabers.controller.ableton.push.support.MockBitwig;
import de.mossgrabers.controller.ableton.push.support.MockPush1;
import de.mossgrabers.framework.controller.ButtonID;
import de.mossgrabers.framework.mode.Modes;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;


/**
 * The Volume button always opens Volume mode, only Shift + Volume opens Crossfader mode.
 * <p>
 * Each test starts in Track mode with Track 3 selected.
 */
@DisplayName("Volume button")
class VolumeButtonTest
{
    private static final ButtonID VOLUME = ButtonID.VOLUME;
    private static final ButtonID SHIFT  = ButtonID.SHIFT;

    private final MockBitwig bitwig = new MockBitwig (5, 3);
    private MockPush1        push;


    @BeforeEach
    void startInTrackModeWithTrack3 ()
    {
        this.push = new MockPush1 (this.bitwig);
        this.bitwig.selectTrack (3);
        this.push.settle ();

        assertEquals (Modes.TRACK, this.push.activeMode ());
    }


    @AfterEach
    void track3IsStillSelected ()
    {
        assertEquals ("Track 3", this.bitwig.selectedTrack ());
        assertEquals (List.of (), this.bitwig.getErrors ());
    }


    @Test
    @DisplayName("Volume: opens Volume mode")
    void volumeOpensVolumeMode ()
    {
        this.push.press (VOLUME);

        assertEquals (Modes.VOLUME, this.push.activeMode ());
    }


    @Test
    @DisplayName("Volume again: stays in Volume mode")
    void volumeStaysInVolumeMode ()
    {
        this.push.press (VOLUME, VOLUME);
        assertEquals (Modes.VOLUME, this.push.activeMode ());

        this.push.press (VOLUME);
        assertEquals (Modes.VOLUME, this.push.activeMode ());
    }


    @Test
    @DisplayName("Shift + Volume in Volume mode: opens Crossfader mode")
    void shiftVolumeOpensCrossfaderMode ()
    {
        this.push.press (VOLUME);
        this.pressShiftVolume ();

        assertEquals (Modes.CROSSFADER, this.push.activeMode ());
    }


    @Test
    @DisplayName("Shift + Volume in Track mode: opens Crossfader mode")
    void shiftVolumeOpensCrossfaderModeFromTrackMode ()
    {
        this.pressShiftVolume ();

        assertEquals (Modes.CROSSFADER, this.push.activeMode ());
    }


    @Test
    @DisplayName("Shift + Volume, Volume: back in Volume mode")
    void volumeReturnsFromCrossfaderMode ()
    {
        this.pressShiftVolume ();
        this.push.press (VOLUME);

        assertEquals (Modes.VOLUME, this.push.activeMode ());
    }


    private void pressShiftVolume ()
    {
        this.push.hold (SHIFT);
        this.push.press (VOLUME);
        this.push.release (SHIFT);
    }
}
