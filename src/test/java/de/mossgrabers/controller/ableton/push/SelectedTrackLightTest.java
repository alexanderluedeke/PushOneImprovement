package de.mossgrabers.controller.ableton.push;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

import java.util.ArrayList;
import java.util.List;


/**
 * The Row 1 button of the selected track is orange and bright, for the normal and for the FX tracks.
 * The buttons of the other tracks are yellow and dim.
 * <p>
 * There are 5 normal and 3 FX tracks. Each test starts in Volume mode with Track 3 selected.
 */
@DisplayName("Row 1 light of the selected track")
class SelectedTrackLightTest
{
    private static final int OFF      = PushColorManager.PUSH1_COLOR_BLACK;
    private static final int SELECTED = PushColorManager.PUSH1_COLOR_ORANGE_HI;
    private static final int OTHER    = PushColorManager.PUSH1_COLOR_YELLOW_LO;

    private final MockBitwig bitwig   = new MockBitwig (5, 3);
    private MockPush1        push;


    @BeforeEach
    void startInVolumeModeWithTrack3 ()
    {
        this.push = new MockPush1 (this.bitwig);
        this.bitwig.selectTrack (3);
        this.push.settle ();
        this.push.press (ButtonID.VOLUME);

        assertEquals (Modes.VOLUME, this.push.activeMode ());
        assertEquals ("Track 3", this.bitwig.selectedTrack ());
    }


    @AfterEach
    void noErrorsWereLogged ()
    {
        assertEquals (List.of (), this.bitwig.getErrors ());
    }


    @Test
    @DisplayName("Normal tracks: the button of the selected track is orange")
    void selectedTrackIsOrange ()
    {
        this.assertRow1 (OTHER, OTHER, SELECTED, OTHER, OTHER, OFF, OFF, OFF);

        this.bitwig.selectTrack (5);
        this.push.settle ();
        this.assertRow1 (OTHER, OTHER, OTHER, OTHER, SELECTED, OFF, OFF, OFF);
    }


    @Test
    @DisplayName("FX tracks: the button of the selected FX track is orange")
    void selectedFxTrackIsOrange ()
    {
        this.showFxTracks ();

        this.bitwig.selectFxTrack (1);
        this.push.settle ();
        this.assertRow1 (SELECTED, OTHER, OTHER, OFF, OFF, OFF, OFF, OFF);

        this.bitwig.selectFxTrack (3);
        this.push.settle ();
        this.assertRow1 (OTHER, OTHER, SELECTED, OFF, OFF, OFF, OFF, OFF);
    }


    @Test
    @DisplayName("FX tracks: select an FX track with its Row 1 button, the button gets orange")
    void fxTrackSelectedWithButtonIsOrange ()
    {
        this.showFxTracks ();

        this.push.press (ButtonID.ROW1_2);

        assertEquals ("FX 2", this.bitwig.selectedTrack ());
        this.assertRow1 (OTHER, SELECTED, OTHER, OFF, OFF, OFF, OFF, OFF);
    }


    @Test
    @DisplayName("FX tracks with a normal track selected: no button is orange")
    void normalTrackIsNotShownOnFxTracks ()
    {
        this.showFxTracks ();

        this.bitwig.selectTrack (2);
        this.push.settle ();

        this.assertRow1 (OTHER, OTHER, OTHER, OFF, OFF, OFF, OFF, OFF);
    }


    /**
     * Show the FX tracks in Volume mode. Which button does that depends on the merged features.
     */
    private void showFxTracks ()
    {
        // Feature 03.1
        this.push.press (ButtonID.PAN_SEND);
        // The original way: press Track again in Track mode
        if (!this.areFxTracksShown ())
            this.push.press (ButtonID.TRACK, ButtonID.TRACK, ButtonID.VOLUME);

        assertEquals (Modes.VOLUME, this.push.activeMode ());
        assertTrue (this.areFxTracksShown (), this.push.displayRow (4));
    }


    private boolean areFxTracksShown ()
    {
        return this.push.displayRow (4).contains ("FX 1");
    }


    private void assertRow1 (final Integer... colors)
    {
        final List<Integer> lights = new ArrayList<> ();
        for (int i = 0; i < 8; i++)
            lights.add (Integer.valueOf (this.push.lightValue (ButtonID.get (ButtonID.ROW1_1, i))));
        assertEquals (List.of (colors), lights, "Lights of Row 1 button 1 to 8");
    }
}
