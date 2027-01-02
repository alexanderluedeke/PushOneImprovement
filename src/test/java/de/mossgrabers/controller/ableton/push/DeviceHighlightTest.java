package de.mossgrabers.controller.ableton.push;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.mossgrabers.controller.ableton.push.support.MockBitwig;
import de.mossgrabers.controller.ableton.push.support.MockBitwig.Panel;
import de.mossgrabers.controller.ableton.push.support.MockPush1;
import de.mossgrabers.framework.controller.ButtonID;
import de.mossgrabers.framework.mode.Modes;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;


/**
 * Selecting a device with a Row 1 button and the Device button highlight the device in Bitwig as
 * after a click.
 * <p>
 * Each test starts in Track mode with Track 3 selected. It has 3 devices, the first one is selected
 * but not highlighted. The Device Panel is hidden.
 */
@DisplayName("Highlight the selected device")
class DeviceHighlightTest
{
    private final MockBitwig bitwig = new MockBitwig (5, 3);
    private MockPush1        push;


    @BeforeEach
    void startInTrackModeWithDevices ()
    {
        this.bitwig.setDevices (3);
        this.push = new MockPush1 (this.bitwig);
        this.bitwig.selectTrack (3);
        this.push.settle ();
        this.bitwig.setPanelVisible (Panel.DEVICES, false);

        assertEquals (Modes.TRACK, this.push.activeMode ());
        assertFalse (this.bitwig.isDeviceHighlighted ());
    }


    @AfterEach
    void noErrorsWereLogged ()
    {
        assertEquals (List.of (), this.bitwig.getErrors ());
    }


    @Test
    @DisplayName("Device: shows the Device Panel and highlights the device")
    void deviceButtonHighlights ()
    {
        this.push.press (ButtonID.DEVICE);

        assertEquals (Modes.DEVICE_PARAMS, this.push.activeMode ());
        this.assertHighlighted (1);
    }


    @Test
    @DisplayName("Device again: the Device Panel stays visible")
    void deviceButtonKeepsPanel ()
    {
        this.push.press (ButtonID.DEVICE, ButtonID.DEVICE);

        this.assertHighlighted (1);
    }


    @Test
    @DisplayName("Device again after hiding the Device Panel: shows it and highlights the device")
    void deviceButtonShowsPanelAgain ()
    {
        this.push.press (ButtonID.DEVICE);
        this.bitwig.setPanelVisible (Panel.DEVICES, false);

        this.push.press (ButtonID.DEVICE);

        this.assertHighlighted (1);
    }


    @Test
    @DisplayName("Row 1 button: selects and highlights its device, the Device Panel stays visible")
    void row1Highlights ()
    {
        this.push.press (ButtonID.DEVICE, ButtonID.ROW1_2);
        this.assertHighlighted (2);

        this.push.press (ButtonID.ROW1_3);
        this.assertHighlighted (3);
    }


    @Test
    @DisplayName("Row 1 button with a hidden Device Panel: shows it and highlights the device")
    void row1ShowsPanel ()
    {
        this.push.press (ButtonID.DEVICE);
        this.bitwig.setPanelVisible (Panel.DEVICES, false);

        this.push.press (ButtonID.ROW1_2);

        this.assertHighlighted (2);
    }


    @Test
    @DisplayName("Row 1 button of the selected device: shows its parameter pages, Row 1 selects no device")
    void row1OfSelectedDeviceShowsPages ()
    {
        this.push.press (ButtonID.DEVICE, ButtonID.ROW1_1, ButtonID.ROW1_2);

        assertEquals (Modes.DEVICE_PARAMS, this.push.activeMode ());
        assertEquals (1, this.bitwig.selectedDevice ());
    }


    @Test
    @DisplayName("Track without devices, Device: opens Device mode, highlights nothing")
    void nothingIsHighlightedWithoutDevices ()
    {
        this.bitwig.setDevices (0);

        this.push.press (ButtonID.DEVICE);

        assertEquals (Modes.DEVICE_PARAMS, this.push.activeMode ());
        assertFalse (this.bitwig.isDeviceHighlighted ());
    }


    private void assertHighlighted (final int device)
    {
        assertEquals (device, this.bitwig.selectedDevice ());
        assertTrue (this.bitwig.isDeviceHighlighted ());
        assertTrue (this.bitwig.getVisiblePanels ().contains (Panel.DEVICES));
    }
}
