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
 * The display of the Push 1 can only show ASCII characters. Others, like ± or ä, are replaced, and
 * the texts next to them stay in their cells.
 * <p>
 * Each test starts in Project Remote with Track 3 selected.
 */
@DisplayName("Special characters on the display")
class SpecialCharactersOnDisplayTest
{
    private static final int NAMES  = 1;
    private static final int VALUES = 2;
    private static final int HEADER = 3;

    private final MockBitwig bitwig = new MockBitwig (5, 3);
    private MockPush1        push;


    @BeforeEach
    void startInProjectRemoteWithTrack3 ()
    {
        this.bitwig.setProjectRemote (1, "Cutoff", "440 Hz");
        this.bitwig.setProjectRemote (2, "Reso", "50 %");
        this.bitwig.setProjectRemote (3, "Drive", "3.0 dB");

        this.push = new MockPush1 (this.bitwig);
        this.bitwig.selectTrack (3);
        this.push.settle ();
        this.push.press (ButtonID.SETUP);

        assertEquals (Modes.USER, this.push.activeMode ());
        this.assertCells (NAMES, "Cutoff", "Reso", "Drive", "");
        this.assertCells (VALUES, "440 Hz", "50 %", "3.0 dB", "");
    }


    @AfterEach
    void noErrorsWereLogged ()
    {
        assertEquals (List.of (), this.bitwig.getErrors ());
    }


    @Test
    @DisplayName("Value with ±: is shown as +-, the values next to it stay in their cells")
    void plusMinusIsReplaced ()
    {
        this.bitwig.setProjectRemote (1, "Cutoff", "±0 Hz");
        this.bitwig.setProjectRemote (2, "Reso", "±0 %");
        this.push.settle ();

        this.assertCells (VALUES, "+-0 Hz", "+-0 %", "3.0 dB", "");
    }


    @Test
    @DisplayName("Value with ± which fills the cell: is cut off, the values next to it stay in their cells")
    void longValueIsCutOff ()
    {
        this.bitwig.setProjectRemote (1, "Cutoff", "±12.5 Hz");
        this.push.settle ();

        this.assertCells (VALUES, "+-12.5 H", "50 %", "3.0 dB", "");
    }


    @Test
    @DisplayName("Switch to Track Remote, values with ±: no value of Project Remote is left")
    void trackRemoteShowsItsOwnValues ()
    {
        this.bitwig.setTrackRemote (1, "Pitch", "±0 st");
        this.bitwig.setTrackRemote (2, "Mix", "100 %");

        this.push.press (ButtonID.ROW2_2);

        this.assertCells (NAMES, "Pitch", "Mix", "", "");
        this.assertCells (VALUES, "+-0 st", "100 %", "", "");
    }


    @Test
    @DisplayName("Track name with umlauts in Track Remote: they are replaced, the name stays in its 2 cells")
    void umlautsInTrackNameAreReplaced ()
    {
        this.bitwig.renameTrack (3, "Gitarre Übungsstück");

        this.push.press (ButtonID.ROW2_2);

        // 17 characters fit into 2 cells
        assertEquals ("Params : Track ->" + "Gitarre Uebungsst" + " ".repeat (34), this.push.displayRow (HEADER));
    }


    /** Check the first 4 cells and the length of the row. */
    private void assertCells (final int row, final String... texts)
    {
        for (int i = 0; i < texts.length; i++)
            assertEquals (texts[i], this.push.displayCell (row, i + 1), "Display row " + row + ", cell " + (i + 1));
        assertEquals (68, this.push.displayRow (row).length (), "Length of display row " + row);
    }
}
