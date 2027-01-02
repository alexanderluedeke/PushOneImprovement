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
 * The Clip button opens Clip mode, pressing it again stays there.
 * <p>
 * Each test starts in Track mode with Track 3 selected.
 */
@DisplayName("Clip button")
class ClipButtonTest
{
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
    void noErrorsWereLogged ()
    {
        assertEquals (List.of (), this.bitwig.getErrors ());
    }


    @Test
    @DisplayName("Clip: opens Clip mode, again and again: stays there")
    void clipStaysInClipMode ()
    {
        for (int i = 0; i < 3; i++)
        {
            this.push.press (ButtonID.CLIP);
            assertEquals (Modes.CLIP, this.push.activeMode ());
        }
    }


    @Test
    @DisplayName("Clip, Clip, Volume: opens Volume mode")
    void volumeLeavesClipMode ()
    {
        this.push.press (ButtonID.CLIP, ButtonID.CLIP, ButtonID.VOLUME);

        assertEquals (Modes.VOLUME, this.push.activeMode ());
    }


    @Test
    @DisplayName("Clip, Clip, Track: opens Track mode")
    void trackLeavesClipMode ()
    {
        this.push.press (ButtonID.CLIP, ButtonID.CLIP, ButtonID.TRACK);

        assertEquals (Modes.TRACK, this.push.activeMode ());
    }
}
