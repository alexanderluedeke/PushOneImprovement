package de.mossgrabers.controller.ableton.push.support;

import de.mossgrabers.controller.ableton.push.PushControllerSetup;
import de.mossgrabers.controller.ableton.push.PushVersion;
import de.mossgrabers.controller.ableton.push.support.MockBitwig.MockModel;
import de.mossgrabers.framework.command.core.ContinuousCommand;
import de.mossgrabers.framework.command.core.TriggerCommand;
import de.mossgrabers.framework.configuration.Configuration;
import de.mossgrabers.framework.configuration.ISettingsUI;
import de.mossgrabers.framework.configuration.IValueSetting;
import de.mossgrabers.framework.controller.ButtonID;
import de.mossgrabers.framework.controller.ContinuousID;
import de.mossgrabers.framework.controller.ISetupFactory;
import de.mossgrabers.framework.controller.OutputID;
import de.mossgrabers.framework.controller.color.ColorEx;
import de.mossgrabers.framework.controller.color.ColorManager;
import de.mossgrabers.framework.controller.hardware.AbstractHwButton;
import de.mossgrabers.framework.controller.hardware.BindType;
import de.mossgrabers.framework.controller.hardware.IHwButton;
import de.mossgrabers.framework.controller.hardware.IHwLight;
import de.mossgrabers.framework.controller.hardware.IHwRelativeKnob;
import de.mossgrabers.framework.controller.hardware.IHwSurfaceFactory;
import de.mossgrabers.framework.controller.valuechanger.IValueChanger;
import de.mossgrabers.framework.controller.valuechanger.RelativeEncoding;
import de.mossgrabers.framework.daw.IHost;
import de.mossgrabers.framework.daw.IModel;
import de.mossgrabers.framework.daw.ModelSetup;
import de.mossgrabers.framework.daw.constants.Capability;
import de.mossgrabers.framework.daw.data.IDeviceMetadata;
import de.mossgrabers.framework.daw.midi.ArpeggiatorMode;
import de.mossgrabers.framework.daw.midi.IMidiAccess;
import de.mossgrabers.framework.daw.midi.IMidiInput;
import de.mossgrabers.framework.daw.midi.IMidiOutput;
import de.mossgrabers.framework.mode.Modes;
import de.mossgrabers.framework.observer.IValueObserver;
import de.mossgrabers.framework.scale.Scales;
import de.mossgrabers.framework.utils.ButtonEvent;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;


/**
 * A mock Push 1 which is connected to a mock Bitwig. Buttons can be pressed and the lights of
 * the function buttons can be read. Everything in between is the real controller code.
 */
public class MockPush1
{
    /** The states of a function button light, as named in CLAUDE.md. */
    public enum Light
    {
        OFF,
        DIM,
        DIM_BLINKING_SLOWLY,
        DIM_BLINKING_FAST,
        BRIGHT,
        BRIGHT_BLINKING_SLOWLY,
        BRIGHT_BLINKING_FAST
    }


    /** The same as in HostImpl. */
    private static final Set<Capability>             CAPABILITIES    = EnumSet.of (Capability.NOTE_REPEAT_LENGTH, Capability.NOTE_REPEAT_SWING, Capability.NOTE_REPEAT_MODE, Capability.NOTE_REPEAT_OCTAVES, Capability.NOTE_REPEAT_IS_FREE_RUNNING, Capability.NOTE_REPEAT_USE_PRESSURE_TO_VELOCITY, Capability.NOTE_REPEAT_LATCH, Capability.QUANTIZE_INPUT_NOTE_LENGTH, Capability.QUANTIZE_AMOUNT, Capability.CUE_VOLUME, Capability.HAS_SLOT_CHAINS, Capability.HAS_DRUM_DEVICE, Capability.HAS_CROSSFADER, Capability.HAS_DEVICE_LAYERS, Capability.HAS_PINNING, Capability.HAS_PARAMETER_PAGE_SECTION, Capability.HAS_EFFECT_BANK, Capability.HAS_BROWSER_PREVIEW, Capability.MPE_PITCH_RANGE);

    private final MockBitwig                         bitwig;
    private final Map<String, Object>                savedSettings;
    private final Map<String, MockSetting>           settings        = new HashMap<> ();
    private final Map<Integer, Integer>              receivedCCs     = new HashMap<> ();
    private final Map<Integer, Integer>              receivedNotes   = new HashMap<> ();
    private final Map<Integer, String>               displayRows     = new HashMap<> ();
    private final Map<ContinuousID, MockKnob>        knobs           = new HashMap<> ();
    private final List<MockLight>                    lights          = new ArrayList<> ();
    private boolean                                  isCreatingButton = false;
    private final IHost                              host            = DefaultMock.of (IHost.class, new MockHost ());
    private final PushControllerSetup                setup;


    /**
     * Constructor. Starts the controller.
     *
     * @param bitwig The mock Bitwig
     */
    public MockPush1 (final MockBitwig bitwig)
    {
        this (bitwig, Map.of ());
    }


    /**
     * Constructor. Starts the controller with settings which were changed before the start.
     *
     * @param bitwig The mock Bitwig
     * @param savedSettings The labels and values of the changed settings
     */
    public MockPush1 (final MockBitwig bitwig, final Map<String, Object> savedSettings)
    {
        this.bitwig = bitwig;
        this.savedSettings = savedSettings;

        final ISettingsUI settingsUI = this.createSettings ();
        this.setup = new PushControllerSetup (this.host, DefaultMock.of (ISetupFactory.class, new MockFactory ()), settingsUI, settingsUI, PushVersion.VERSION_1);
        this.setup.init ();
        this.settle ();
        this.setup.startup ();
        this.settle ();
    }


    /**
     * Press and release buttons, one after the other.
     *
     * @param buttonIDs The buttons
     */
    public void press (final ButtonID... buttonIDs)
    {
        for (final ButtonID buttonID: buttonIDs)
        {
            final IHwButton button = this.setup.getSurface ().getButton (buttonID);
            button.trigger (ButtonEvent.DOWN);
            this.bitwig.advance (100);
            button.trigger (ButtonEvent.UP);
            this.settle ();
        }
    }


    /**
     * Press a button long and keep it pressed.
     *
     * @param buttonID The button
     */
    public void hold (final ButtonID buttonID)
    {
        final IHwButton button = this.setup.getSurface ().getButton (buttonID);
        button.trigger (ButtonEvent.DOWN);
        this.settle ();
        button.trigger (ButtonEvent.LONG);
        this.settle ();
    }


    public void release (final ButtonID buttonID)
    {
        this.setup.getSurface ().getButton (buttonID).trigger (ButtonEvent.UP);
        this.settle ();
    }


    /**
     * Touch a knob and keep it touched.
     *
     * @param knobID The knob
     */
    public void touchKnob (final ContinuousID knobID)
    {
        this.knobs.get (knobID).touchCommand.execute (ButtonEvent.DOWN, 127);
        this.settle ();
    }


    /**
     * Turn a knob one step to the right.
     *
     * @param knobID The knob
     */
    public void turnKnob (final ContinuousID knobID)
    {
        this.knobs.get (knobID).command.execute (1);
        this.settle ();
    }


    public void releaseKnob (final ContinuousID knobID)
    {
        this.knobs.get (knobID).touchCommand.execute (ButtonEvent.UP, 0);
        this.settle ();
    }


    /**
     * Get the text of a display row, as the Push 1 received it via MIDI.
     *
     * @param row The number of the row, 1 to 4
     * @return The 68 characters of the row
     */
    public String displayRow (final int row)
    {
        return this.displayRows.getOrDefault (Integer.valueOf (row), "");
    }


    /**
     * Get the text of a display cell.
     *
     * @param row The number of the row, 1 to 4
     * @param cell The number of the cell, 1 to 8, the same as the knob above it
     * @return The 8 characters of the cell, without spaces at the end
     */
    public String displayCell (final int row, final int cell)
    {
        // 2 cells are a block of 17 characters, with a space in between
        final int start = (cell - 1) / 2 * 17 + (cell - 1) % 2 * 9;
        return this.displayRow (row).substring (start, start + 8).stripTrailing ();
    }


    /**
     * Change a setting as in the controller settings of Bitwig.
     *
     * @param label The label of the setting
     * @param value The new value
     */
    public void changeSetting (final String label, final Object value)
    {
        final MockSetting setting = this.settings.get (label);
        if (setting == null)
            throw new IllegalArgumentException ("Unknown setting: " + label);
        setting.set (value);
        this.settle ();
    }


    /**
     * Get the light of a function button, as the Push 1 received it via MIDI.
     *
     * @param buttonID The button
     * @return The state of the light
     */
    public Light light (final ButtonID buttonID)
    {
        return Light.values ()[this.lightValue (buttonID)];
    }


    /**
     * Is the light of a button off? Works as well for the Row 1 and Row 2 buttons.
     *
     * @param buttonID The button
     * @return True if it is off
     */
    public boolean isOff (final ButtonID buttonID)
    {
        return this.lightValue (buttonID) == 0;
    }


    /**
     * Get the light of a button as it was sent via MIDI. For the Row 1 and Row 2 buttons this is a
     * color of the PushColorManager.
     *
     * @param buttonID The button
     * @return The value
     */
    public int lightValue (final ButtonID buttonID)
    {
        final MockButton button = (MockButton) this.setup.getSurface ().getButton (buttonID);
        final Integer value = this.receivedCCs.get (Integer.valueOf (button.control));
        if (value == null)
            throw new IllegalStateException ("No light was sent for " + buttonID);
        return value.intValue ();
    }


    /**
     * Get the button ID of a pad.
     *
     * @param column The column, 1 to 8 from left to right
     * @param row The row, 1 to 8 from top to bottom
     * @return The button ID
     */
    public static ButtonID pad (final int column, final int row)
    {
        return ButtonID.get (ButtonID.PAD1, (8 - row) * 8 + column - 1);
    }


    /**
     * Get the light of a pad as it was sent via MIDI, without the blinking.
     *
     * @param column The column, 1 to 8 from left to right
     * @param row The row, 1 to 8 from top to bottom
     * @return A color of the PushColorManager
     */
    public int padLightValue (final int column, final int row)
    {
        final Integer value = this.receivedNotes.get (Integer.valueOf (36 + (8 - row) * 8 + column - 1));
        if (value == null)
            throw new IllegalStateException ("No light was sent for the pad " + column + "/" + row);
        return value.intValue ();
    }


    public Modes activeMode ()
    {
        return this.setup.getSurface ().getModeManager ().getActiveID ();
    }


    /**
     * Give the controller and Bitwig some time to react. Bitwig calls flush regularly.
     */
    public void settle ()
    {
        for (int i = 0; i < 10; i++)
        {
            this.bitwig.advance (30);
            this.setup.flush ();
            this.lights.forEach (MockLight::update);
        }
    }


    @SuppressWarnings("unchecked")
    private ISettingsUI createSettings ()
    {
        return (ISettingsUI) Proxy.newProxyInstance (this.getClass ().getClassLoader (), new Class<?> []
        {
            ISettingsUI.class
        }, (proxy, method, args) -> this.createSetting (method, args));
    }


    private Object createSetting (final Method method, final Object [] args)
    {
        // The label is always the 1st parameter and the initial value the last one
        final String label = (String) args[0];
        final MockSetting setting = new MockSetting (this.savedSettings.getOrDefault (label, args[args.length - 1]));
        this.settings.put (label, setting);
        return DefaultMock.of (method.getReturnType (), IValueSetting.class.isAssignableFrom (method.getReturnType ()) ? setting : new Object ());
    }


    /** A setting. As in Bitwig, the initial value is reported after the initialisation. */
    public class MockSetting
    {
        private final List<IValueObserver<Object>> observers = new ArrayList<> ();
        private Object                             value;


        MockSetting (final Object value)
        {
            this.value = value;
        }


        @SuppressWarnings(
        {
            "unchecked",
            "rawtypes"
        })
        public void addValueObserver (final IValueObserver observer)
        {
            this.observers.add (observer);
            MockPush1.this.bitwig.schedule ( () -> observer.update (this.value), 0);
        }


        public void set (final Object newValue)
        {
            this.value = newValue;
            this.observers.forEach (observer -> observer.update (newValue));
        }


        public Object get ()
        {
            return this.value;
        }
    }


    /** The host, provides the time and collects errors. */
    public class MockHost
    {
        public void scheduleTask (final Runnable task, final long delay)
        {
            // Buttons measure the real time to correct their long press delay, which does not work
            // with a simulated time
            if (!MockPush1.this.isCreatingButton)
                MockPush1.this.bitwig.schedule (task, delay);
        }


        public boolean supports (final Capability capability)
        {
            return CAPABILITIES.contains (capability);
        }


        public void error (final String text)
        {
            MockPush1.this.bitwig.getErrors ().add (text);
        }


        public void error (final String text, final Throwable exception)
        {
            exception.printStackTrace ();
            MockPush1.this.bitwig.getErrors ().add (text + " " + exception);
        }


        public List<IDeviceMetadata> getInstrumentMetadata ()
        {
            return List.of (DefaultMock.of (IDeviceMetadata.class));
        }


        public List<IDeviceMetadata> getAudioEffectMetadata ()
        {
            return List.of (DefaultMock.of (IDeviceMetadata.class));
        }


        public IHwSurfaceFactory createSurfaceFactory (final double width, final double height)
        {
            return DefaultMock.of (IHwSurfaceFactory.class, new MockSurfaceFactory ());
        }
    }


    /** Creates the mock Bitwig model and MIDI ports. */
    public class MockFactory
    {
        public IModel createModel (final Configuration configuration, final ColorManager colorManager, final IValueChanger valueChanger, final Scales scales, final ModelSetup modelSetup)
        {
            return new MockModelHolder (colorManager, valueChanger, scales, modelSetup).model;
        }


        public List<ArpeggiatorMode> getArpeggiatorModes ()
        {
            return List.of (ArpeggiatorMode.values ());
        }


        public IMidiAccess createMidiAccess ()
        {
            return DefaultMock.of (IMidiAccess.class, new MockMidiAccess ());
        }
    }


    private class MockModelHolder
    {
        private final MockModel model;


        MockModelHolder (final ColorManager colorManager, final IValueChanger valueChanger, final Scales scales, final ModelSetup modelSetup)
        {
            this.model = MockPush1.this.bitwig.new MockModel (MockPush1.this.host, colorManager, valueChanger, scales, modelSetup);
        }
    }


    /** The MIDI connection to the Push 1. */
    public class MockMidiAccess
    {
        public IMidiOutput createOutput ()
        {
            return DefaultMock.of (IMidiOutput.class, new MockMidiOutput ());
        }
    }


    /** Remembers the last value of each button and pad light and the display text. */
    public class MockMidiOutput
    {
        public void sendCCEx (final int channel, final int cc, final int value)
        {
            MockPush1.this.receivedCCs.put (Integer.valueOf (cc), Integer.valueOf (value));
        }


        public void sendNoteEx (final int channel, final int note, final int velocity)
        {
            // The pads, other channels are for blinking
            if (channel == 0)
                MockPush1.this.receivedNotes.put (Integer.valueOf (note), Integer.valueOf (velocity));
        }


        public void sendSysex (final String data)
        {
            // The text of a display row: F0 47 7F 15 <18 + row> 00 45 00 <text> F7
            final String [] bytes = data.trim ().split (" +");
            if (bytes.length < 9 || !"45".equals (bytes[6]))
                return;
            final int row = Integer.parseInt (bytes[4], 16) - 0x18 + 1;
            final StringBuilder text = new StringBuilder ();
            for (int i = 8; i < bytes.length - 1; i++)
            {
                final int character = Integer.parseInt (bytes[i], 16);
                // Not allowed in a MIDI message: the Push 1 ignores it and keeps the old text
                if (character > 127)
                    return;
                text.append ((char) character);
            }
            MockPush1.this.displayRows.put (Integer.valueOf (row), text.toString ());
        }
    }


    /** Creates the buttons, knobs and lights. */
    public class MockSurfaceFactory
    {
        public IHwButton createButton (final int surfaceID, final ButtonID buttonID, final String label)
        {
            MockPush1.this.isCreatingButton = true;
            final MockButton button = new MockButton (MockPush1.this.host, label);
            MockPush1.this.isCreatingButton = false;
            return button;
        }


        public IHwRelativeKnob createRelativeKnob (final int surfaceID, final ContinuousID knobID, final String label)
        {
            final MockKnob knob = new MockKnob ();
            MockPush1.this.knobs.put (knobID, knob);
            return DefaultMock.of (IHwRelativeKnob.class, knob);
        }


        public IHwRelativeKnob createRelativeKnob (final int surfaceID, final ContinuousID knobID, final String label, final RelativeEncoding encoding)
        {
            return this.createRelativeKnob (surfaceID, knobID, label);
        }


        public IHwLight createLight (final int surfaceID, final OutputID outputID, final IntSupplier supplier, final IntConsumer sendValueConsumer, final IntFunction<ColorEx> stateToColorFunction, final IHwButton button)
        {
            final MockLight light = new MockLight (supplier, sendValueConsumer);
            MockPush1.this.lights.add (light);
            final IHwLight lightMock = DefaultMock.of (IHwLight.class, light);
            if (button != null)
                button.addLight (lightMock);
            return lightMock;
        }
    }


    /** A light. Its value is sent if it changed. */
    public static class MockLight
    {
        private final IntSupplier supplier;
        private final IntConsumer sendValueConsumer;
        private int               lastValue = Integer.MIN_VALUE;


        MockLight (final IntSupplier supplier, final IntConsumer sendValueConsumer)
        {
            this.supplier = supplier;
            this.sendValueConsumer = sendValueConsumer;
        }


        public void update ()
        {
            final int value = this.supplier.getAsInt ();
            if (value == this.lastValue)
                return;
            this.lastValue = value;
            this.sendValueConsumer.accept (value);
        }


        public void forceFlush ()
        {
            this.lastValue = Integer.MIN_VALUE;
        }
    }


    /** A knob. Only supports commands, not the parameters which modes bind to Knob 1 to 8. */
    public static class MockKnob
    {
        private ContinuousCommand command;
        private TriggerCommand    touchCommand;


        public void bind (final ContinuousCommand continuousCommand)
        {
            this.command = continuousCommand;
        }


        public void bindTouch (final TriggerCommand triggerCommand, final IMidiInput input, final BindType type, final int channel, final int control)
        {
            this.touchCommand = triggerCommand;
        }
    }


    /** A button. Uses the original code, except for the connection to the hardware. */
    private static class MockButton extends AbstractHwButton
    {
        private int control = -1;


        MockButton (final IHost host, final String label)
        {
            super (host, label);
        }


        @Override
        public void bind (final TriggerCommand triggerCommand)
        {
            this.command = triggerCommand;
        }


        @Override
        public void bind (final IMidiInput input, final BindType type, final int channel, final int control)
        {
            this.control = control;
        }


        @Override
        public void bind (final IMidiInput input, final BindType type, final int channel, final int control, final int value)
        {
            this.control = control;
        }


        @Override
        public void unbind ()
        {
            // Not used
        }


        @Override
        public void rebind ()
        {
            // Not used
        }


        @Override
        public void setBounds (final double x, final double y, final double width, final double height)
        {
            // Not used
        }
    }
}
