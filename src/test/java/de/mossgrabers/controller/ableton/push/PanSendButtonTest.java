package de.mossgrabers.controller.ableton.push;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
 * The Pan/Send button opens Volume mode with the FX tracks, the Volume button goes back to the
 * normal tracks. Shift + Pan/Send works as the Pan/Send button in DrivenByMoss.
 * <p>
 * Each test starts in Track mode with Track 3 selected.
 */
@DisplayName("Pan/Send button")
class PanSendButtonTest
{
    private static final ButtonID PAN_SEND = ButtonID.PAN_SEND;
    private static final ButtonID VOLUME   = ButtonID.VOLUME;
    private static final ButtonID TRACK    = ButtonID.TRACK;
    private static final ButtonID SHIFT    = ButtonID.SHIFT;

    private final MockBitwig bitwig = new MockBitwig (5, 3);
    private MockPush1        push;


    @BeforeEach
    void startInTrackModeWithTrack3 ()
    {
        this.push = new MockPush1 (this.bitwig);
        this.bitwig.selectTrack (3);
        this.push.settle ();

        this.assertNormalTracks (Modes.TRACK);
    }


    @AfterEach
    void noErrorsWereLogged ()
    {
        assertEquals (List.of (), this.bitwig.getErrors ());
    }


    @Test
    @DisplayName("Pan/Send: opens Volume mode with the FX tracks")
    void panSendOpensFxTracks ()
    {
        this.push.press (PAN_SEND);

        this.assertFxTracks (Modes.VOLUME);
    }


    @Test
    @DisplayName("Pan/Send in Volume mode: shows the FX tracks")
    void panSendSwitchesFromNormalTracks ()
    {
        this.push.press (VOLUME, PAN_SEND);

        this.assertFxTracks (Modes.VOLUME);
    }


    @Test
    @DisplayName("Pan/Send again: stays in Volume mode with the FX tracks")
    void panSendStaysOnFxTracks ()
    {
        this.push.press (PAN_SEND, PAN_SEND);
        this.assertFxTracks (Modes.VOLUME);

        this.push.press (PAN_SEND);
        this.assertFxTracks (Modes.VOLUME);
    }


    @Test
    @DisplayName("Pan/Send, Volume: back to the normal tracks")
    void volumeReturnsToNormalTracks ()
    {
        this.push.press (PAN_SEND, VOLUME);

        this.assertNormalTracks (Modes.VOLUME);
    }


    @Test
    @DisplayName("In Volume mode, the button of the shown tracks is bright, the other one dim")
    void buttonOfShownTracksIsBright ()
    {
        this.push.press (PAN_SEND);
        assertEquals (Light.BRIGHT, this.push.light (PAN_SEND));
        assertEquals (Light.DIM, this.push.light (VOLUME));

        this.push.press (VOLUME);
        assertEquals (Light.DIM, this.push.light (PAN_SEND));
        assertEquals (Light.BRIGHT, this.push.light (VOLUME));
    }


    @Test
    @DisplayName("Track, Track: stays on the same tracks")
    void trackDoesNotSwitchTracks ()
    {
        this.push.press (TRACK, TRACK);
        this.assertNormalTracks (Modes.TRACK);

        this.push.press (PAN_SEND, TRACK, TRACK);
        this.assertFxTracks (Modes.TRACK);
    }


    @Test
    @DisplayName("Shift + Pan/Send: opens Pan mode with the same tracks")
    void shiftPanSendOpensPanMode ()
    {
        this.pressShiftPanSend ();
        this.assertNormalTracks (Modes.PAN);

        this.push.press (PAN_SEND);
        this.pressShiftPanSend ();
        this.assertFxTracks (Modes.PAN);
    }


    private void pressShiftPanSend ()
    {
        this.push.hold (SHIFT);
        this.push.press (PAN_SEND);
        this.push.release (SHIFT);
    }


    private void assertNormalTracks (final Modes mode)
    {
        assertEquals (mode, this.push.activeMode ());
        assertTrue (this.display ().contains ("Track 1"), this.display ());
        assertFalse (this.display ().contains ("FX 1"), this.display ());
    }


    private void assertFxTracks (final Modes mode)
    {
        assertEquals (mode, this.push.activeMode ());
        assertTrue (this.display ().contains ("FX 1"), this.display ());
        assertFalse (this.display ().contains ("Track 1"), this.display ());
    }


    /** The tracks are in row 4. */
    private String display ()
    {
        return this.push.displayRow (4);
    }
}
