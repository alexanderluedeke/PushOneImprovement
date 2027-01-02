package de.mossgrabers.controller.ableton.push;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import de.mossgrabers.controller.ableton.push.controller.PushColorManager;
import de.mossgrabers.controller.ableton.push.support.MockBitwig;
import de.mossgrabers.controller.ableton.push.support.MockPush1;
import de.mossgrabers.framework.controller.ButtonID;
import de.mossgrabers.framework.mode.Modes;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Map;


/**
 * The setting "Mode after start" selects the mode which is active after the controller has started.
 */
@DisplayName("Mode after start")
class StartModeTest
{
    private static final String   SETTING        = "Mode after start";

    // Row 2 buttons 1 and 2 in User mode, the one of the shown remotes is white
    private static final int      WHITE          = PushColorManager.PUSH1_COLOR2_WHITE;
    private static final ButtonID PROJECT_REMOTE = ButtonID.ROW2_1;
    private static final ButtonID TRACK_REMOTE   = ButtonID.ROW2_2;

    private final MockBitwig bitwig = new MockBitwig (5, 3);


    @AfterEach
    void noErrorsWereLogged ()
    {
        assertEquals (List.of (), this.bitwig.getErrors ());
    }


    @Test
    @DisplayName("Default: starts in Track mode")
    void startsInTrackMode ()
    {
        this.bitwig.selectTrack (3);

        assertEquals (Modes.TRACK, new MockPush1 (this.bitwig).activeMode ());
    }


    @ParameterizedTest(name = "{0}: starts in this mode")
    @CsvSource(
    {
        "Track, TRACK",
        "Volume, VOLUME",
        "Device, DEVICE_PARAMS",
        "Clip, CLIP",
        "Track Remote, USER",
        "Project Remote, USER"
    })
    void startsInSelectedMode (final String label, final Modes mode)
    {
        this.bitwig.selectTrack (3);

        assertEquals (mode, this.start (label).activeMode ());
    }


    @Test
    @DisplayName("Track Remote: shows the track remotes")
    void showsTrackRemotes ()
    {
        this.bitwig.selectTrack (3);

        final MockPush1 push = this.start ("Track Remote");

        assertEquals (WHITE, push.lightValue (TRACK_REMOTE));
        assertNotEquals (WHITE, push.lightValue (PROJECT_REMOTE));
    }


    @Test
    @DisplayName("Project Remote: shows the project remotes")
    void showsProjectRemotes ()
    {
        this.bitwig.selectTrack (3);

        final MockPush1 push = this.start ("Project Remote");

        assertEquals (WHITE, push.lightValue (PROJECT_REMOTE));
        assertNotEquals (WHITE, push.lightValue (TRACK_REMOTE));
    }


    @Test
    @DisplayName("The Display Mode setting in the Debug section is ignored")
    void debugSettingIsIgnored ()
    {
        this.bitwig.selectTrack (3);

        final MockPush1 push = new MockPush1 (this.bitwig, Map.of (SETTING, "Volume", "Display Mode", "TRACK"));

        assertEquals (Modes.VOLUME, push.activeMode ());
    }


    @Test
    @DisplayName("Changing the setting doesn't switch the mode")
    void changeHasNoEffectBeforeNextStart ()
    {
        this.bitwig.selectTrack (3);
        final MockPush1 push = this.start ("Volume");

        push.changeSetting (SETTING, "Device");

        assertEquals (Modes.VOLUME, push.activeMode ());
    }


    @Test
    @DisplayName("Master track selected: starts in Master mode")
    void masterTrackStartsInMasterMode ()
    {
        this.bitwig.selectMasterTrack ();

        assertEquals (Modes.MASTER, this.start ("Volume").activeMode ());
    }


    private MockPush1 start (final String label)
    {
        return new MockPush1 (this.bitwig, Map.of (SETTING, label));
    }
}
