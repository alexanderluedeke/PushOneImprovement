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
 * Mute and Solo are off and have no function in Track Remote and Project Remote. In all tests there
 * are muted and soloed tracks and Mute is selected.
 * <p>
 * Each test starts in Volume mode with Track 3 selected.
 */
@DisplayName("Mute and Solo in Track Remote and Project Remote")
class MuteSoloRemoteTest
{
    private static final ButtonID MUTE           = ButtonID.MUTE;
    private static final ButtonID SOLO           = ButtonID.SOLO;
    private static final ButtonID MASTER         = ButtonID.MASTERTRACK;
    private static final ButtonID VOLUME         = ButtonID.VOLUME;
    private static final ButtonID TRACK_REMOTE   = ButtonID.SCALES;
    private static final ButtonID PROJECT_REMOTE = ButtonID.SETUP;

    private final MockBitwig bitwig = new MockBitwig (5, 3);
    private MockPush1        push;


    @BeforeEach
    void startInVolumeModeWithTrack3 ()
    {
        this.push = new MockPush1 (this.bitwig);
        this.bitwig.selectTrack (3);
        this.push.settle ();
        this.push.press (VOLUME);

        assertEquals (Modes.VOLUME, this.push.activeMode ());
        assertEquals ("Track 3", this.bitwig.selectedTrack ());

        this.bitwig.muteAndSoloSomeTrack ();
        this.push.press (MUTE);
        this.assertMuteSolo (Light.BRIGHT, Light.BRIGHT_BLINKING_SLOWLY);
    }


    @AfterEach
    void noErrorsWereLogged ()
    {
        assertEquals (List.of (), this.bitwig.getErrors ());
    }


    @Test
    @DisplayName("Track Remote: off, pressing them does nothing")
    void offInTrackRemote ()
    {
        this.push.press (TRACK_REMOTE);
        assertEquals (Modes.USER, this.push.activeMode ());
        this.assertMuteSolo (Light.OFF, Light.OFF);

        this.push.press (SOLO);
        this.assertMuteSolo (Light.OFF, Light.OFF);

        // Mute is still selected
        this.push.press (VOLUME);
        this.assertMuteSolo (Light.BRIGHT, Light.BRIGHT_BLINKING_SLOWLY);
    }


    @Test
    @DisplayName("Project Remote: off, pressing them does nothing")
    void offInProjectRemote ()
    {
        this.push.press (PROJECT_REMOTE);
        assertEquals (Modes.USER, this.push.activeMode ());
        this.assertMuteSolo (Light.OFF, Light.OFF);

        this.push.press (SOLO);
        this.assertMuteSolo (Light.OFF, Light.OFF);

        // Mute is still selected
        this.push.press (VOLUME);
        this.assertMuteSolo (Light.BRIGHT, Light.BRIGHT_BLINKING_SLOWLY);
    }


    @Test
    @DisplayName("Track Remote: Select + Mute and Select + Solo clear all mutes and solos")
    void selectClearsInTrackRemote ()
    {
        this.push.press (TRACK_REMOTE);

        this.assertSelectClearsMuteAndSolo ();
    }


    @Test
    @DisplayName("Project Remote: Select + Mute and Select + Solo clear all mutes and solos")
    void selectClearsInProjectRemote ()
    {
        this.push.press (PROJECT_REMOTE);

        this.assertSelectClearsMuteAndSolo ();
    }


    @Test
    @DisplayName("Master mode: Mute and Solo can be selected")
    void workInMasterMode ()
    {
        this.push.press (MASTER, SOLO);
        assertEquals (Modes.MASTER, this.push.activeMode ());
        this.assertMuteSolo (Light.BRIGHT_BLINKING_SLOWLY, Light.BRIGHT);

        this.push.press (MUTE);
        this.assertMuteSolo (Light.BRIGHT, Light.BRIGHT_BLINKING_SLOWLY);
    }


    private void assertSelectClearsMuteAndSolo ()
    {
        assertEquals (Modes.USER, this.push.activeMode ());

        this.pressWithSelect (MUTE);
        assertFalse (this.bitwig.hasMutedTrack ());
        assertTrue (this.bitwig.hasSoloedTrack ());

        this.pressWithSelect (SOLO);
        assertFalse (this.bitwig.hasSoloedTrack ());

        // Mute is still selected
        this.push.press (VOLUME);
        this.assertMuteSolo (Light.BRIGHT, Light.OFF);
    }


    private void pressWithSelect (final ButtonID buttonID)
    {
        this.push.hold (ButtonID.SELECT);
        this.push.press (buttonID);
        this.push.release (ButtonID.SELECT);
    }


    private void assertMuteSolo (final Light mute, final Light solo)
    {
        assertEquals (mute, this.push.light (MUTE), "Mute button light");
        assertEquals (solo, this.push.light (SOLO), "Solo button light");
    }
}
