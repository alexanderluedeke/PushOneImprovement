package de.mossgrabers.controller.ableton.push;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.mossgrabers.controller.ableton.push.controller.PushColorManager;
import de.mossgrabers.controller.ableton.push.support.MockBitwig;
import de.mossgrabers.controller.ableton.push.support.MockPush1;
import de.mossgrabers.framework.controller.ButtonID;
import de.mossgrabers.framework.mode.Modes;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;


/**
 * The Row 1 button of a deactivated track is green and dim if the track is selected, otherwise it is
 * off.
 * <p>
 * Each test starts in Track mode with Track 3 selected. Track 2 and 3 are deactivated.
 */
@DisplayName("Row 1 light of a deactivated track")
class DeactivatedTrackLightTest
{
    private static final int OFF            = PushColorManager.PUSH1_COLOR_BLACK;
    private static final int DEACTIVATED    = PushColorManager.PUSH1_COLOR_GREEN_LO;
    private static final int SELECTED       = PushColorManager.PUSH1_COLOR_ORANGE_HI;
    private static final int OTHER          = PushColorManager.PUSH1_COLOR_YELLOW_LO;
    private static final int SELECTED_ARMED = PushColorManager.PUSH1_COLOR_RED_HI;
    private static final int OTHER_ARMED    = PushColorManager.PUSH1_COLOR_RED_LO;

    private final MockBitwig bitwig         = new MockBitwig (4, 3);
    private MockPush1        push;


    @BeforeEach
    void startInTrackModeWithDeactivatedTracks ()
    {
        this.push = new MockPush1 (this.bitwig);
        this.bitwig.selectTrack (3);
        this.bitwig.setTrackActivated (2, false);
        this.bitwig.setTrackActivated (3, false);
        this.push.settle ();

        assertEquals (Modes.TRACK, this.push.activeMode ());
        assertEquals ("Track 3", this.bitwig.selectedTrack ());
    }


    @AfterEach
    void noErrorsWereLogged ()
    {
        assertEquals (List.of (), this.bitwig.getErrors ());
    }


    @Test
    @DisplayName("Track and Volume mode: green if the track is selected, otherwise off")
    void selectedTrackIsGreen ()
    {
        this.assertRow1 (OTHER, OFF, DEACTIVATED, OTHER);

        this.push.press (ButtonID.VOLUME);
        assertEquals (Modes.VOLUME, this.push.activeMode ());
        this.assertRow1 (OTHER, OFF, DEACTIVATED, OTHER);
    }


    @Test
    @DisplayName("Select another track: green moves to a deactivated one, an active one is orange")
    void lightFollowsSelection ()
    {
        this.bitwig.selectTrack (2);
        this.push.settle ();
        this.assertRow1 (OTHER, DEACTIVATED, OFF, OTHER);

        this.bitwig.selectTrack (4);
        this.push.settle ();
        this.assertRow1 (OTHER, OFF, OFF, SELECTED);
    }


    @Test
    @DisplayName("Activate the tracks again: orange if the track is selected, otherwise yellow")
    void activatedTrackHasNormalLight ()
    {
        this.activateTracks ();

        this.assertRow1 (OTHER, OTHER, SELECTED, OTHER);
    }


    @Test
    @DisplayName("Armed tracks: not red while they are deactivated")
    void armedTrackIsNotRed ()
    {
        this.bitwig.armTrack (2);
        this.bitwig.armTrack (3);
        this.push.settle ();
        this.assertRow1 (OTHER, OFF, DEACTIVATED, OTHER);

        this.activateTracks ();
        this.assertRow1 (OTHER, OTHER_ARMED, SELECTED_ARMED, OTHER);
    }


    private void activateTracks ()
    {
        this.bitwig.setTrackActivated (2, true);
        this.bitwig.setTrackActivated (3, true);
        this.push.settle ();
    }


    /** Check Row 1 button 1 to 4. The others are off, there are only 4 tracks. */
    private void assertRow1 (final int... colors)
    {
        final List<Integer> expected = new ArrayList<> ();
        final List<Integer> lights = new ArrayList<> ();
        for (int i = 0; i < 8; i++)
        {
            expected.add (Integer.valueOf (i < colors.length ? colors[i] : OFF));
            lights.add (Integer.valueOf (this.push.lightValue (ButtonID.get (ButtonID.ROW1_1, i))));
        }
        assertEquals (expected, lights, "Lights of Row 1 button 1 to 8");
    }
}
