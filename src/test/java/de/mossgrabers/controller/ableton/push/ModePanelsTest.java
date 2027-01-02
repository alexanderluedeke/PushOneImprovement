package de.mossgrabers.controller.ableton.push;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.mossgrabers.controller.ableton.push.support.MockBitwig;
import de.mossgrabers.controller.ableton.push.support.MockBitwig.Panel;
import de.mossgrabers.controller.ableton.push.support.MockPush1;
import de.mossgrabers.framework.controller.ButtonID;
import de.mossgrabers.framework.mode.Modes;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;


/**
 * Switching the mode shows and hides panels in Bitwig. For each mode, it does not matter which panels
 * were visible before.
 * <p>
 * Each test starts in Clip mode, which leaves the panels as they are.
 */
@DisplayName("Panels follow the Push mode")
class ModePanelsTest
{
    private static final String     SETTING  = "Panels follow the Push mode";

    private static final Set<Panel> ALL      = EnumSet.allOf (Panel.class);
    private static final Set<Panel> NONE     = EnumSet.noneOf (Panel.class);

    private static final Set<Panel> TRACK    = EnumSet.of (Panel.INSPECTOR, Panel.DEVICES);
    private static final Set<Panel> VOLUME   = ALL;
    private static final Set<Panel> DEVICE   = EnumSet.of (Panel.DEVICES);
    private static final Set<Panel> PROJECT  = EnumSet.of (Panel.PROJECT);
    private static final Set<Panel> MASTER   = EnumSet.of (Panel.DEVICES, Panel.PROJECT);

    private final MockBitwig        bitwig   = new MockBitwig (5, 3);
    private MockPush1               push;


    @BeforeEach
    void startInClipMode ()
    {
        this.push = new MockPush1 (this.bitwig);
        this.bitwig.selectTrack (3);
        this.push.settle ();
        this.push.press (ButtonID.CLIP);

        assertEquals (Modes.CLIP, this.push.activeMode ());
    }


    @AfterEach
    void noErrorsWereLogged ()
    {
        assertEquals (List.of (), this.bitwig.getErrors ());
    }


    @Test
    @DisplayName("Track mode: Inspector and Device Panel")
    void trackMode ()
    {
        this.assertPanels (TRACK, Modes.TRACK, ButtonID.TRACK);
    }


    @Test
    @DisplayName("Volume mode: all panels")
    void volumeMode ()
    {
        this.assertPanels (VOLUME, Modes.VOLUME, ButtonID.VOLUME);
    }


    @Test
    @DisplayName("Device mode: only the Device Panel")
    void deviceMode ()
    {
        this.assertPanels (DEVICE, Modes.DEVICE_PARAMS, ButtonID.DEVICE);
    }


    @Test
    @DisplayName("Master mode: Device and Project Panel")
    void masterMode ()
    {
        this.assertPanels (MASTER, Modes.MASTER, ButtonID.MASTERTRACK);
    }


    @Test
    @DisplayName("Project Remote: only the Project Panel, Track Remote: Inspector and Device Panel")
    void remoteModes ()
    {
        this.push.press (ButtonID.SETUP);
        for (final Set<Panel> before: List.of (ALL, NONE))
        {
            this.showPanels (before);
            this.push.press (ButtonID.ROW2_2);
            assertEquals (Modes.USER, this.push.activeMode ());
            assertEquals (TRACK, this.bitwig.getVisiblePanels (), "Track Remote");

            this.showPanels (before);
            this.push.press (ButtonID.ROW2_1);
            assertEquals (Modes.USER, this.push.activeMode ());
            assertEquals (PROJECT, this.bitwig.getVisiblePanels (), "Project Remote");
        }
    }


    @Test
    @DisplayName("Clip mode: leaves the panels as they are")
    void clipModeChangesNothing ()
    {
        for (final Set<Panel> before: List.of (ALL, NONE))
        {
            this.push.press (ButtonID.VOLUME);
            this.showPanels (before);

            this.push.press (ButtonID.CLIP);

            assertEquals (Modes.CLIP, this.push.activeMode ());
            assertEquals (before, this.bitwig.getVisiblePanels ());
        }
    }


    @Test
    @DisplayName("A panel hidden or shown with the mouse stays that way until the mode changes")
    void mouseWinsUntilModeChanges ()
    {
        this.push.press (ButtonID.TRACK);
        this.showPanels (PROJECT);
        this.push.settle ();
        assertEquals (PROJECT, this.bitwig.getVisiblePanels ());

        this.push.press (ButtonID.VOLUME);
        assertEquals (VOLUME, this.bitwig.getVisiblePanels ());
    }


    @Test
    @DisplayName("A panel which was clicked before stays visible")
    void clickedPanelStaysVisible ()
    {
        for (final Panel panel: Panel.values ())
        {
            this.showPanels (ALL);
            this.bitwig.clickPanel (panel);

            this.push.press (ButtonID.VOLUME);
            assertEquals (VOLUME, this.bitwig.getVisiblePanels (), "Clicked: " + panel);

            this.push.press (ButtonID.CLIP);
        }
    }


    @Test
    @DisplayName("Setting off: leaves the panels as they are, on again: shows the panels of the mode")
    void settingTurnsItOff ()
    {
        this.push.press (ButtonID.TRACK);
        this.push.changeSetting (SETTING, "Off");
        this.showPanels (PROJECT);

        this.push.press (ButtonID.VOLUME);
        assertEquals (PROJECT, this.bitwig.getVisiblePanels ());
        this.push.press (ButtonID.TRACK);
        assertEquals (PROJECT, this.bitwig.getVisiblePanels ());

        this.push.changeSetting (SETTING, "On");
        assertEquals (TRACK, this.bitwig.getVisiblePanels ());
    }


    private void assertPanels (final Set<Panel> expected, final Modes mode, final ButtonID buttonID)
    {
        for (final Set<Panel> before: List.of (ALL, NONE))
        {
            this.showPanels (before);

            this.push.press (buttonID);

            assertEquals (mode, this.push.activeMode ());
            assertEquals (expected, this.bitwig.getVisiblePanels ());

            this.push.press (ButtonID.CLIP);
            assertEquals (Modes.CLIP, this.push.activeMode ());
        }
    }


    private void showPanels (final Set<Panel> panels)
    {
        for (final Panel panel: Panel.values ())
            this.bitwig.setPanelVisible (panel, panels.contains (panel));
    }
}
