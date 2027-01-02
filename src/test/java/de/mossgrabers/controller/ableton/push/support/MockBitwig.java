package de.mossgrabers.controller.ableton.push.support;

import de.mossgrabers.framework.controller.color.ColorManager;
import de.mossgrabers.framework.controller.valuechanger.IValueChanger;
import de.mossgrabers.framework.daw.AbstractModel;
import de.mossgrabers.framework.daw.DataSetup;
import de.mossgrabers.framework.daw.IApplication;
import de.mossgrabers.framework.daw.IArranger;
import de.mossgrabers.framework.daw.IBrowser;
import de.mossgrabers.framework.daw.IClipLauncherNavigator;
import de.mossgrabers.framework.daw.IGroove;
import de.mossgrabers.framework.daw.IHost;
import de.mossgrabers.framework.daw.IMixer;
import de.mossgrabers.framework.daw.IProject;
import de.mossgrabers.framework.daw.ITransport;
import de.mossgrabers.framework.daw.ModelSetup;
import de.mossgrabers.framework.daw.clip.INoteClip;
import de.mossgrabers.framework.daw.data.ICursorDevice;
import de.mossgrabers.framework.daw.data.ICursorLayer;
import de.mossgrabers.framework.daw.data.ICursorTrack;
import de.mossgrabers.framework.daw.data.IDevice;
import de.mossgrabers.framework.daw.data.IDrumDevice;
import de.mossgrabers.framework.daw.data.IMasterTrack;
import de.mossgrabers.framework.daw.data.ISlot;
import de.mossgrabers.framework.daw.data.ISpecificDevice;
import de.mossgrabers.framework.daw.data.ITrack;
import de.mossgrabers.framework.daw.data.bank.IDeviceBank;
import de.mossgrabers.framework.daw.data.bank.IMarkerBank;
import de.mossgrabers.framework.daw.data.bank.IParameterBank;
import de.mossgrabers.framework.daw.data.bank.ISceneBank;
import de.mossgrabers.framework.daw.data.bank.ISlotBank;
import de.mossgrabers.framework.daw.data.bank.ITrackBank;
import de.mossgrabers.framework.daw.constants.DeviceID;
import de.mossgrabers.framework.daw.resource.ChannelType;
import de.mossgrabers.framework.observer.IItemSelectionObserver;
import de.mossgrabers.framework.parameter.IFocusedParameter;
import de.mossgrabers.framework.parameter.IParameter;
import de.mossgrabers.framework.scale.Scales;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;


/**
 * A mock of Bitwig with some tracks, FX tracks and the master track. It is a simplified, working
 * Bitwig, which remembers the selected track. It is not a mock created with a library like Mockito.
 * <p>
 * As in Bitwig, a selection is not reported immediately but a moment later. Time is simulated, tests
 * do not have to wait.
 */
public class MockBitwig
{
    private static final int  PAGE_SIZE       = 8;

    // Assumption, not measured in Bitwig
    private static final long SELECTION_DELAY = 10;


    /** The panels which can be shown and hidden. */
    public enum Panel
    {
        INSPECTOR("inspector"),
        DEVICES("device_panel"),
        PROJECT("song_panel");


        private final String actionName;


        private Panel (final String actionName)
        {
            this.actionName = actionName;
        }
    }


    /** Something which has to be executed at a point in time. */
    private record Task (long time, Runnable runnable)
    {
        // Intentionally empty
    }


    private final List<Task>   tasks           = new ArrayList<> ();
    private final List<String> errors          = new ArrayList<> ();
    private long               now             = 0;

    private final MockBank     tracks;
    private final MockBank     fxTracks;
    private final MockTrack    master          = new MockTrack ("Master", ChannelType.MASTER, -1, 0);
    private final IMasterTrack masterTrack     = DefaultMock.of (IMasterTrack.class, this.master);

    private MockTrack          selected;
    private MockTrack          requested;

    private boolean            hasMutedTrack   = false;
    private boolean            hasSoloedTrack  = false;

    private boolean            wasSelectionDeleted = false;
    private final Set<String>  recordedTracks  = new HashSet<> ();

    private final Set<Panel>   visiblePanels   = EnumSet.noneOf (Panel.class);
    // Null if the tracks have the focus
    private Panel              focusedPanel    = null;

    private int                numDevices        = 0;
    private int                selectedDevice    = 1;
    private boolean            isDeviceHighlighted = false;

    private final MockRemote   projectRemote   = new MockRemote ();
    private final MockRemote   trackRemote     = new MockRemote ();


    public MockBitwig (final int numTracks, final int numFxTracks)
    {
        this.tracks = new MockBank ("Track", ChannelType.AUDIO, numTracks, 0);
        // Bitwig counts the position of the FX tracks after all other tracks
        this.fxTracks = new MockBank ("FX", ChannelType.EFFECT, numFxTracks, numTracks);
    }


    /**
     * Select a track as with the mouse in Bitwig.
     *
     * @param number The number of the track, starts with 1
     */
    public void selectTrack (final int number)
    {
        this.tracks.items.get (number - 1).select ();
    }


    public void selectFxTrack (final int number)
    {
        this.fxTracks.items.get (number - 1).select ();
    }


    public void selectMasterTrack ()
    {
        this.master.select ();
    }


    /**
     * Set the volume of the master track.
     *
     * @param volume The text which Bitwig shows, e.g. "-14.4 dB"
     */
    public void setMasterVolume (final String volume)
    {
        this.master.volume = volume;
    }


    /**
     * Was the volume of the master track changed with the Push? The mock does not calculate the new
     * volume, use setMasterVolume for that.
     *
     * @return True if it was changed
     */
    public boolean wasMasterVolumeChanged ()
    {
        return this.master.wasVolumeChanged;
    }


    /**
     * Mute and solo some track of the project, which one does not matter.
     */
    public void muteAndSoloSomeTrack ()
    {
        this.hasMutedTrack = true;
        this.hasSoloedTrack = true;
    }


    public void renameTrack (final int number, final String name)
    {
        this.tracks.items.get (number - 1).name = name;
    }


    /**
     * Add a parameter to the remote controls of the project.
     *
     * @param number The number of the knob, 1 to 8
     * @param name The name of the parameter
     * @param value The text which Bitwig shows, e.g. "-14.4 dB"
     */
    public void setProjectRemote (final int number, final String name, final String value)
    {
        this.projectRemote.set (number, name, value);
    }


    /**
     * Add a parameter to the remote controls of the track. They are the same for all tracks.
     *
     * @param number The number of the knob, 1 to 8
     * @param name The name of the parameter
     * @param value The text which Bitwig shows, e.g. "-14.4 dB"
     */
    public void setTrackRemote (final int number, final String name, final String value)
    {
        this.trackRemote.set (number, name, value);
    }


    /**
     * Arm a track for recording.
     *
     * @param number The number of the track, starts with 1
     */
    public void armTrack (final int number)
    {
        this.tracks.items.get (number - 1).isRecArm = true;
    }


    public boolean isTrackArmed (final int number)
    {
        return this.tracks.items.get (number - 1).isRecArm;
    }


    /**
     * Activate or deactivate a track as with its context menu in Bitwig.
     *
     * @param number The number of the track, starts with 1
     * @param isActivated True to activate it
     */
    public void setTrackActivated (final int number, final boolean isActivated)
    {
        this.tracks.items.get (number - 1).isActivated = isActivated;
    }


    public boolean isTrackActivated (final int number)
    {
        return this.tracks.items.get (number - 1).isActivated;
    }


    /**
     * Was the selection deleted with the Delete button? The mock does not remove anything.
     *
     * @return True if it was deleted
     */
    public boolean wasSelectionDeleted ()
    {
        return this.wasSelectionDeleted;
    }


    /**
     * Get the tracks on which the recording of a clip was started. The mock does not create the clip.
     *
     * @return The names of the tracks
     */
    public Set<String> getRecordedTracks ()
    {
        return this.recordedTracks;
    }


    public boolean hasMutedTrack ()
    {
        return this.hasMutedTrack;
    }


    public boolean hasSoloedTrack ()
    {
        return this.hasSoloedTrack;
    }


    /**
     * Show or hide a panel as with the mouse in Bitwig. All panels are hidden at the start.
     *
     * @param panel The panel
     * @param isVisible True to show it
     */
    public void setPanelVisible (final Panel panel, final boolean isVisible)
    {
        if (isVisible)
            this.visiblePanels.add (panel);
        else
            this.visiblePanels.remove (panel);
        this.focusedPanel = null;
    }


    /**
     * Click into a visible panel, which gives it the focus.
     *
     * @param panel The panel
     */
    public void clickPanel (final Panel panel)
    {
        if (!this.visiblePanels.contains (panel))
            throw new IllegalArgumentException ("The panel is hidden: " + panel);
        this.focusedPanel = panel;
    }


    public Set<Panel> getVisiblePanels ()
    {
        return this.visiblePanels;
    }


    /**
     * Set the number of devices. They are the same for all tracks, the first one is selected.
     *
     * @param number The number of devices, up to 8
     */
    public void setDevices (final int number)
    {
        this.numDevices = number;
        this.selectedDevice = 1;
        this.isDeviceHighlighted = false;
    }


    /**
     * Get the selected device.
     *
     * @return The number of the device, starts with 1
     */
    public int selectedDevice ()
    {
        return this.selectedDevice;
    }


    /**
     * Is the selected device clearly highlighted, as after a click?
     *
     * @return True if it is highlighted
     */
    public boolean isDeviceHighlighted ()
    {
        return this.isDeviceHighlighted;
    }


    private void selectDevice (final int number)
    {
        if (this.selectedDevice != number)
            this.isDeviceHighlighted = false;
        this.selectedDevice = number;
    }


    /**
     * Mute some track of the project or unmute all, which one does not matter.
     *
     * @param hasMute True if there is a muted track
     */
    public void setMutedTrack (final boolean hasMute)
    {
        this.hasMutedTrack = hasMute;
    }


    /**
     * Solo some track of the project or unsolo all, which one does not matter.
     *
     * @param hasSolo True if there is a soloed track
     */
    public void setSoloedTrack (final boolean hasSolo)
    {
        this.hasSoloedTrack = hasSolo;
    }


    /**
     * Get the name of the selected track.
     *
     * @return E.g. "Track 3", "FX 2" or "Master"
     */
    public String selectedTrack ()
    {
        return this.selected == null ? "none" : this.selected.name;
    }


    public List<String> getErrors ()
    {
        return this.errors;
    }


    /**
     * Let time pass and execute everything that is due.
     *
     * @param milliseconds The time to pass
     */
    void advance (final long milliseconds)
    {
        final long end = this.now + milliseconds;
        while (true)
        {
            Task next = null;
            for (final Task task: this.tasks)
            {
                if (task.time <= end && (next == null || task.time < next.time))
                    next = task;
            }
            if (next == null)
                break;
            this.tasks.remove (next);
            this.now = next.time;
            next.runnable.run ();
        }
        this.now = end;
    }


    void schedule (final Runnable runnable, final long delay)
    {
        this.tasks.add (new Task (this.now + delay, runnable));
    }


    private void requestSelection (final MockTrack track)
    {
        this.requested = track;
        this.schedule ( () -> {
            // Another track was selected in the meantime
            if (this.requested != track || this.selected == track)
                return;
            final MockTrack previous = this.selected;
            this.selected = track;
            if (previous != null)
                previous.notifySelection (false);
            track.notifySelection (true);
        }, SELECTION_DELAY);
    }


    /** A track. Used as well for the FX tracks and the master track. */
    public class MockTrack
    {
        private String                             name;
        private final ChannelType                  type;
        private final int                          index;
        private final int                          position;
        private final List<IItemSelectionObserver> observers = new ArrayList<> ();
        private String                             volume           = "";
        private boolean                            wasVolumeChanged = false;
        private boolean                            isActivated      = true;
        private boolean                            isRecArm         = false;
        private final ISlotBank                    slotBank         = DefaultMock.of (ISlotBank.class, new MockSlotBank ());


        MockTrack (final String name, final ChannelType type, final int index, final int position)
        {
            this.name = name;
            this.type = type;
            this.index = index;
            this.position = position;
        }


        public boolean doesExist ()
        {
            return true;
        }


        public boolean isActivated ()
        {
            return this.isActivated;
        }


        public void setIsActivated (final boolean value)
        {
            this.isActivated = value;
        }


        public boolean isRecArm ()
        {
            return this.isRecArm;
        }


        public void setRecArm (final boolean value)
        {
            this.isRecArm = value;
        }


        public ISlotBank getSlotBank ()
        {
            return this.slotBank;
        }


        public String getName ()
        {
            return this.name;
        }


        public ChannelType getType ()
        {
            return this.type;
        }


        public int getIndex ()
        {
            return this.index;
        }


        public int getPosition ()
        {
            return this.position;
        }


        public String getVolumeStr ()
        {
            return this.volume;
        }


        public String getVolumeStr (final int limit)
        {
            return this.volume.substring (0, Math.min (limit, this.volume.length ()));
        }


        public void changeVolume (final int control)
        {
            this.wasVolumeChanged = true;
        }


        public boolean isSelected ()
        {
            return MockBitwig.this.selected == this;
        }


        public void select ()
        {
            MockBitwig.this.requestSelection (this);
        }


        public void addSelectionObserver (final IItemSelectionObserver observer)
        {
            this.observers.add (observer);
        }


        private void notifySelection (final boolean isSelected)
        {
            // An observer might add further ones
            List.copyOf (this.observers).forEach (observer -> observer.call (this.index, isSelected));
        }
    }


    /** The clip slots of a track, all of them are empty. */
    public static class MockSlotBank
    {
        private final ISlot slot = DefaultMock.of (ISlot.class, new MockSlot ());


        public ISlot getItem (final int index)
        {
            return this.slot;
        }
    }


    /** An empty clip slot. */
    public static class MockSlot
    {
        public boolean doesExist ()
        {
            return true;
        }
    }


    /** The application, knows if something was deleted and the actions for the panels. */
    public class MockApplication
    {
        /** Bitwig ignores an unknown action, here it is an error to find typing mistakes. */
        public void invokeAction (final String id)
        {
            final MockBitwig bitwig = MockBitwig.this;
            if ("focus_track_header_area".equals (id))
            {
                bitwig.focusedPanel = null;
                return;
            }

            if ("select_item_at_cursor".equals (id))
            {
                // Acts on the panel with the focus
                if (bitwig.focusedPanel == Panel.DEVICES && bitwig.numDevices > 0)
                    bitwig.isDeviceHighlighted = true;
                return;
            }

            for (final Panel panel: Panel.values ())
            {
                final boolean isVisible = bitwig.visiblePanels.contains (panel);
                if (("focus_or_toggle_" + panel.actionName).equals (id))
                {
                    // Hides the panel if it already has the focus
                    final boolean show = !isVisible || bitwig.focusedPanel != panel;
                    bitwig.setPanelVisible (panel, show);
                    if (show)
                        bitwig.focusedPanel = panel;
                    return;
                }
                if (("toggle_" + panel.actionName).equals (id))
                {
                    bitwig.setPanelVisible (panel, !isVisible);
                    return;
                }
            }

            bitwig.errors.add ("Unknown action: " + id);
        }


        public void deleteSelection ()
        {
            MockBitwig.this.wasSelectionDeleted = true;
        }
    }


    /** The track which is selected, whichever it is. */
    public class MockCursorTrack
    {
        public boolean doesExist ()
        {
            return MockBitwig.this.selected != null;
        }


        public int getPosition ()
        {
            return this.doesExist () ? MockBitwig.this.selected.position : -1;
        }


        public int getIndex ()
        {
            return this.getPosition () % PAGE_SIZE;
        }


        public String getName ()
        {
            return MockBitwig.this.selectedTrack ();
        }


        public IParameterBank getParameterBank ()
        {
            return MockBitwig.this.trackRemote.bank;
        }
    }


    /** The normal or the FX tracks. There is only 1 page, scrolling is not supported. */
    public class MockBank
    {
        private final List<MockTrack> items      = new ArrayList<> ();
        private final List<ITrack>    trackMocks = new ArrayList<> ();
        private final ITrackBank      bank       = DefaultMock.of (ITrackBank.class, this);


        MockBank (final String name, final ChannelType type, final int size, final int firstPosition)
        {
            if (size > PAGE_SIZE)
                throw new IllegalArgumentException ("Only 1 page is supported.");
            for (int i = 0; i < size; i++)
            {
                final MockTrack track = new MockTrack (name + " " + (i + 1), type, i, firstPosition + i);
                this.items.add (track);
                this.trackMocks.add (DefaultMock.of (ITrack.class, track));
            }
            // Tracks which do not exist
            while (this.trackMocks.size () < PAGE_SIZE)
                this.trackMocks.add (DefaultMock.of (ITrack.class));
        }


        public int getPageSize ()
        {
            return PAGE_SIZE;
        }


        public int getItemCount ()
        {
            return this.items.size ();
        }


        public ITrack getItem (final int index)
        {
            return this.trackMocks.get (index);
        }


        public Optional<ITrack> getSelectedItem ()
        {
            return this.trackMocks.stream ().filter (ITrack::isSelected).findFirst ();
        }


        public List<ITrack> getSelectedItems ()
        {
            return this.trackMocks.stream ().filter (ITrack::isSelected).toList ();
        }


        /** Same logic and delay as in AbstractItemBank. */
        public void selectItemAtPosition (final int position)
        {
            if (position >= 0 && position < this.getItemCount ())
                MockBitwig.this.schedule ( () -> this.getItem (position % PAGE_SIZE).select (), 75);
        }


        public void addSelectionObserver (final IItemSelectionObserver observer)
        {
            this.items.forEach (track -> track.addSelectionObserver (observer));
        }
    }


    /** The 8 remote controls of the project or the track. There is only 1 page. */
    public static class MockRemote
    {
        private final List<IParameter> parameters = new ArrayList<> ();
        private final IParameterBank   bank       = DefaultMock.of (IParameterBank.class, this);


        MockRemote ()
        {
            // Parameters which do not exist
            while (this.parameters.size () < PAGE_SIZE)
                this.parameters.add (DefaultMock.of (IParameter.class));
        }


        private void set (final int number, final String name, final String value)
        {
            this.parameters.set (number - 1, DefaultMock.of (IParameter.class, new MockParameter (name, value)));
        }


        public IParameter getItem (final int index)
        {
            return this.parameters.get (index);
        }
    }


    /** A parameter with a fixed value. */
    public static class MockParameter
    {
        private final String name;
        private final String value;


        MockParameter (final String name, final String value)
        {
            this.name = name;
            this.value = value;
        }


        public boolean doesExist ()
        {
            return true;
        }


        public String getName ()
        {
            return this.name;
        }


        public String getDisplayedValue ()
        {
            return this.value;
        }


        public String getDisplayedValue (final int limit)
        {
            return this.value.substring (0, Math.min (limit, this.value.length ()));
        }
    }


    /** A device of the selected track. */
    public class MockDevice
    {
        private final int number;


        MockDevice (final int number)
        {
            this.number = number;
        }


        public boolean doesExist ()
        {
            return this.number <= MockBitwig.this.numDevices;
        }


        public int getIndex ()
        {
            return this.number - 1;
        }


        public String getName ()
        {
            return this.doesExist () ? "Device " + this.number : "";
        }


        public void select ()
        {
            if (this.doesExist ())
                MockBitwig.this.selectDevice (this.number);
        }
    }


    /** The devices of the selected track. */
    public class MockDeviceBank
    {
        public IDevice getItem (final int index)
        {
            return DefaultMock.of (IDevice.class, new MockDevice (index + 1));
        }
    }


    /** The device which is selected, whichever it is. */
    public class MockCursorDevice
    {
        private final IDeviceBank deviceBank = DefaultMock.of (IDeviceBank.class, new MockDeviceBank ());


        public boolean doesExist ()
        {
            return MockBitwig.this.numDevices > 0;
        }


        public int getIndex ()
        {
            return MockBitwig.this.selectedDevice - 1;
        }


        public String getName ()
        {
            return this.doesExist () ? "Device " + MockBitwig.this.selectedDevice : "";
        }


        public void select ()
        {
            // It is already selected
        }


        public IDeviceBank getDeviceBank ()
        {
            return this.deviceBank;
        }
    }


    /** The project with its remote controls. Knows only if there are muted and soloed tracks. */
    public class MockProject
    {
        public boolean hasMute ()
        {
            return MockBitwig.this.hasMutedTrack;
        }


        public boolean hasSolo ()
        {
            return MockBitwig.this.hasSoloedTrack;
        }


        public void clearMute ()
        {
            MockBitwig.this.hasMutedTrack = false;
        }


        public void clearSolo ()
        {
            MockBitwig.this.hasSoloedTrack = false;
        }


        public IParameterBank getParameterBank ()
        {
            return MockBitwig.this.projectRemote.bank;
        }
    }


    /** Uses the original code for everything which is not specific to Bitwig. */
    class MockModel extends AbstractModel
    {
        MockModel (final IHost host, final ColorManager colorManager, final IValueChanger valueChanger, final Scales scales, final ModelSetup modelSetup)
        {
            super (modelSetup, new DataSetup (host, valueChanger, colorManager), scales);

            this.application = DefaultMock.of (IApplication.class, new MockApplication ());
            this.mixer = DefaultMock.of (IMixer.class);
            this.transport = DefaultMock.of (ITransport.class);
            this.groove = DefaultMock.of (IGroove.class);
            this.project = DefaultMock.of (IProject.class, new MockProject ());
            this.browser = DefaultMock.of (IBrowser.class);
            this.arranger = DefaultMock.of (IArranger.class);
            this.markerBank = DefaultMock.of (IMarkerBank.class);
            this.trackBank = MockBitwig.this.tracks.bank;
            this.effectTrackBank = MockBitwig.this.fxTracks.bank;
            this.currentTrackBank = this.trackBank;
            this.masterTrack = MockBitwig.this.masterTrack;
            this.cursorTrack = DefaultMock.of (ICursorTrack.class, new MockCursorTrack ());
            this.cursorDevice = DefaultMock.of (ICursorDevice.class, new MockCursorDevice ());
            this.cursorLayer = DefaultMock.of (ICursorLayer.class);
            this.drumDevice = DefaultMock.of (IDrumDevice.class);
            this.additionalDrumDevices.put (Integer.valueOf (64), DefaultMock.of (IDrumDevice.class));
            this.clipLauncherNavigator = DefaultMock.of (IClipLauncherNavigator.class);
            for (final DeviceID deviceID: DeviceID.values ())
                this.specificDevices.put (deviceID, DefaultMock.of (ISpecificDevice.class));
        }


        @Override
        public boolean isCursorDeviceOnMasterTrack ()
        {
            return MockBitwig.this.master.isSelected ();
        }


        @Override
        public ISceneBank getSceneBank (final int numScenes)
        {
            return this.getSceneBank ();
        }


        @Override
        public ISlotBank getSlotBank (final int numSlots)
        {
            return DefaultMock.of (ISlotBank.class);
        }


        @Override
        public INoteClip getNoteClip (final int cols, final int rows)
        {
            return DefaultMock.of (INoteClip.class);
        }


        @Override
        public INoteClip getCursorClip ()
        {
            return DefaultMock.of (INoteClip.class);
        }


        @Override
        public Optional<IFocusedParameter> getFocusedParameter ()
        {
            return Optional.empty ();
        }


        @Override
        public void createNoteClip (final ITrack track, final ISlot slot, final int lengthInBeats, final boolean overdub)
        {
            // Not used
        }


        @Override
        public void recordNoteClip (final ITrack track, final ISlot slot)
        {
            MockBitwig.this.recordedTracks.add (track.getName ());
        }


        @Override
        public void ensureClip ()
        {
            // Not used
        }


        @Override
        public void cleanup ()
        {
            // Not used
        }
    }
}
