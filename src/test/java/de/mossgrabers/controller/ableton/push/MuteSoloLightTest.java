package de.mossgrabers.controller.ableton.push;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
 * The Mute and Solo buttons are bright if they are selected for the Row 2 buttons. Otherwise they
 * blink if a track of the project is muted or soloed.
 * <p>
 * Each test starts in Track mode with Track 3 selected. After the start, Mute is selected.
 */
@DisplayName("Mute and Solo button lights")
class MuteSoloLightTest
{
    private static final ButtonID MUTE      = ButtonID.MUTE;
    private static final ButtonID SOLO      = ButtonID.SOLO;
    private static final ButtonID STOP_CLIP = ButtonID.STOP_CLIP;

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
    @DisplayName("Mute selected: bright, with and without a muted track")
    void selectedMuteIsBright ()
    {
        this.push.press (MUTE);
        this.assertLights (Light.BRIGHT, Light.OFF);

        this.setMutedAndSoloed (true, false);
        this.assertLights (Light.BRIGHT, Light.OFF);
    }


    @Test
    @DisplayName("Solo selected: bright, with and without a soloed track")
    void selectedSoloIsBright ()
    {
        this.push.press (SOLO);
        this.assertLights (Light.OFF, Light.BRIGHT);

        this.setMutedAndSoloed (false, true);
        this.assertLights (Light.OFF, Light.BRIGHT);
    }


    @Test
    @DisplayName("Mute selected: Solo blinks while a track is soloed, and the other way round")
    void otherButtonBlinks ()
    {
        this.setMutedAndSoloed (true, true);

        this.push.press (MUTE);
        this.assertLights (Light.BRIGHT, Light.BRIGHT_BLINKING_SLOWLY);

        this.push.press (SOLO);
        this.assertLights (Light.BRIGHT_BLINKING_SLOWLY, Light.BRIGHT);
    }


    @Test
    @DisplayName("Stop Clip selected: Mute and Solo blink independently, off without a muted or soloed track")
    void buttonsBlinkIndependently ()
    {
        this.push.press (STOP_CLIP);
        this.assertLights (Light.OFF, Light.OFF);

        this.setMutedAndSoloed (true, false);
        this.assertLights (Light.BRIGHT_BLINKING_SLOWLY, Light.OFF);

        this.setMutedAndSoloed (true, true);
        this.assertLights (Light.BRIGHT_BLINKING_SLOWLY, Light.BRIGHT_BLINKING_SLOWLY);

        this.setMutedAndSoloed (false, true);
        this.assertLights (Light.OFF, Light.BRIGHT_BLINKING_SLOWLY);

        this.setMutedAndSoloed (false, false);
        this.assertLights (Light.OFF, Light.OFF);
    }


    @Test
    @DisplayName("Device and Clip mode: the lights are the same")
    void lightsAreTheSameInOtherModes ()
    {
        this.setMutedAndSoloed (true, true);
        this.push.press (MUTE);

        this.push.press (ButtonID.DEVICE);
        assertEquals (Modes.DEVICE_PARAMS, this.push.activeMode ());
        this.assertLights (Light.BRIGHT, Light.BRIGHT_BLINKING_SLOWLY);

        this.push.press (ButtonID.CLIP);
        assertEquals (Modes.CLIP, this.push.activeMode ());
        this.assertLights (Light.BRIGHT, Light.BRIGHT_BLINKING_SLOWLY);
    }


    private void setMutedAndSoloed (final boolean hasMute, final boolean hasSolo)
    {
        this.bitwig.setMutedTrack (hasMute);
        this.bitwig.setSoloedTrack (hasSolo);
        this.push.settle ();
    }


    private void assertLights (final Light mute, final Light solo)
    {
        assertEquals (mute, this.push.light (MUTE), "Mute button light");
        assertEquals (solo, this.push.light (SOLO), "Solo button light");
    }
}
