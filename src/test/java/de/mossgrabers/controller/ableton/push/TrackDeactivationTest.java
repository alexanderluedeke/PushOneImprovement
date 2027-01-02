package de.mossgrabers.controller.ableton.push;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.mossgrabers.controller.ableton.push.controller.PushColorManager;
import de.mossgrabers.controller.ableton.push.support.MockBitwig;
import de.mossgrabers.controller.ableton.push.support.MockPush1;
import de.mossgrabers.framework.controller.ButtonID;
import de.mossgrabers.framework.mode.Modes;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;


/**
 * Shift + Delete deactivates the selected track and activates it again, only in Track and Volume
 * mode. A deactivated track keeps its record arm but does not show it.
 * <p>
 * Each test starts in Track mode with Track 3 selected and armed. The Row 1 light of a deactivated
 * track is not checked here, it belongs to another feature.
 */
@DisplayName("Track deactivation with Shift + Delete")
class TrackDeactivationTest
{
    private static final int OFF      = PushColorManager.PUSH1_COLOR2_BLACK;
    private static final int ARMED    = PushColorManager.PUSH1_COLOR2_RED_LO;

    private final MockBitwig bitwig   = new MockBitwig (5, 3);
    private MockPush1        push;


    @BeforeEach
    void startInTrackModeWithArmedTrack3 ()
    {
        this.push = new MockPush1 (this.bitwig);
        this.bitwig.selectTrack (3);
        this.bitwig.armTrack (3);
        this.push.settle ();

        assertEquals (Modes.TRACK, this.push.activeMode ());
        assertEquals ("Track 3", this.bitwig.selectedTrack ());
        assertTrue (this.bitwig.isTrackActivated (3));
    }


    @AfterEach
    void noErrorsWereLogged ()
    {
        assertEquals (List.of (), this.bitwig.getErrors ());
    }


    @Test
    @DisplayName("Track mode: deactivates only the selected track, again: activates it")
    void togglesInTrackMode ()
    {
        this.assertToggles ();
    }


    @Test
    @DisplayName("Volume mode: deactivates only the selected track, again: activates it")
    void togglesInVolumeMode ()
    {
        this.push.press (ButtonID.VOLUME);
        assertEquals (Modes.VOLUME, this.push.activeMode ());

        this.assertToggles ();
    }


    @Test
    @DisplayName("Device and Clip mode: does nothing")
    void doesNothingInOtherModes ()
    {
        this.push.press (ButtonID.DEVICE);
        assertEquals (Modes.DEVICE_PARAMS, this.push.activeMode ());
        this.pressShiftDelete ();
        this.assertNothingChanged ();

        this.push.press (ButtonID.CLIP);
        assertEquals (Modes.CLIP, this.push.activeMode ());
        this.pressShiftDelete ();
        this.assertNothingChanged ();
    }


    @Test
    @DisplayName("None of the shown tracks is selected: does nothing")
    void doesNothingWithoutSelectedTrack ()
    {
        this.bitwig.selectFxTrack (1);
        this.push.settle ();
        assertEquals ("FX 1", this.bitwig.selectedTrack ());

        this.pressShiftDelete ();

        this.assertNothingChanged ();
    }


    @Test
    @DisplayName("Shift released before Delete: deactivates the track, deletes nothing")
    void shiftReleasedFirst ()
    {
        this.push.hold (ButtonID.SHIFT);
        this.push.hold (ButtonID.DELETE);
        this.push.release (ButtonID.SHIFT);
        this.push.release (ButtonID.DELETE);

        assertFalse (this.bitwig.isTrackActivated (3));
        assertFalse (this.bitwig.wasSelectionDeleted ());
    }


    @Test
    @DisplayName("Delete without Shift: deletes, the track stays active")
    void deleteStillDeletes ()
    {
        this.push.press (ButtonID.DELETE);

        assertTrue (this.bitwig.wasSelectionDeleted ());
        assertTrue (this.bitwig.isTrackActivated (3));
    }


    @Test
    @DisplayName("The record arm is kept")
    void recordArmIsKept ()
    {
        this.pressShiftDelete ();
        assertTrue (this.bitwig.isTrackArmed (3));

        this.pressShiftDelete ();
        assertTrue (this.bitwig.isTrackArmed (3));
    }


    @Test
    @DisplayName("Session view: the empty slots of an armed track are red, but off while it is deactivated")
    void deactivatedTrackHasNoRedPads ()
    {
        this.push.press (ButtonID.SESSION);
        this.assertPads (ARMED);

        this.pressShiftDelete ();
        this.assertPads (OFF);

        this.pressShiftDelete ();
        this.assertPads (ARMED);
    }


    @Test
    @DisplayName("Session view: an empty slot of an armed track records, but not while it is deactivated")
    void deactivatedTrackDoesNotRecord ()
    {
        this.push.press (ButtonID.SESSION);
        this.pressShiftDelete ();
        this.push.press (MockPush1.pad (3, 1));
        assertEquals (Set.of (), this.bitwig.getRecordedTracks ());

        this.pressShiftDelete ();
        this.push.press (MockPush1.pad (3, 1));
        assertEquals (Set.of ("Track 3"), this.bitwig.getRecordedTracks ());
    }


    @Test
    @DisplayName("Row 2 button: off while the track is deactivated, for mute and for solo")
    void deactivatedTrackHasNoRow2Light ()
    {
        this.push.press (ButtonID.MUTE);
        this.assertRow2IsOffWhileDeactivated ();

        this.push.press (ButtonID.SOLO);
        this.assertRow2IsOffWhileDeactivated ();
    }


    private void assertToggles ()
    {
        this.pressShiftDelete ();
        for (int i = 1; i <= 5; i++)
            assertEquals (Boolean.valueOf (i != 3), Boolean.valueOf (this.bitwig.isTrackActivated (i)), "Track " + i);

        this.pressShiftDelete ();
        this.assertNothingChanged ();
    }


    private void assertNothingChanged ()
    {
        for (int i = 1; i <= 5; i++)
            assertTrue (this.bitwig.isTrackActivated (i), "Track " + i);
        assertFalse (this.bitwig.wasSelectionDeleted ());
    }


    private void assertPads (final int color)
    {
        for (int row = 1; row <= 8; row++)
        {
            assertEquals (color, this.push.padLightValue (3, row), "Track 3, pad row " + row);
            assertEquals (OFF, this.push.padLightValue (2, row), "Track 2, pad row " + row);
        }
    }


    private void assertRow2IsOffWhileDeactivated ()
    {
        assertFalse (this.push.isOff (ButtonID.ROW2_3));

        this.pressShiftDelete ();
        assertTrue (this.push.isOff (ButtonID.ROW2_3));
        assertFalse (this.push.isOff (ButtonID.ROW2_2));

        this.pressShiftDelete ();
        assertFalse (this.push.isOff (ButtonID.ROW2_3));
    }


    private void pressShiftDelete ()
    {
        this.push.hold (ButtonID.SHIFT);
        this.push.press (ButtonID.DELETE);
        this.push.release (ButtonID.SHIFT);
    }
}
