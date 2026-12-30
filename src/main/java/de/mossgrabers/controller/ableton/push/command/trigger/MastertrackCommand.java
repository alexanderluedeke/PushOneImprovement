// Written by Jürgen Moßgraber - mossgrabers.de
// (c) 2017-2026
// Licensed under LGPLv3 - http://www.gnu.org/licenses/lgpl-3.0.txt

package de.mossgrabers.controller.ableton.push.command.trigger;

import de.mossgrabers.controller.ableton.push.PushConfiguration;
import de.mossgrabers.controller.ableton.push.controller.PushControlSurface;
import de.mossgrabers.framework.command.core.AbstractTriggerCommand;
import de.mossgrabers.framework.daw.IModel;
import de.mossgrabers.framework.daw.data.ITrack;
import de.mossgrabers.framework.daw.data.bank.ITrackBank;
import de.mossgrabers.framework.featuregroup.ModeManager;
import de.mossgrabers.framework.mode.Modes;
import de.mossgrabers.framework.utils.ButtonEvent;

import java.util.Optional;


/**
 * Command to display the master mode.
 *
 * @author Jürgen Moßgraber
 */
public class MastertrackCommand extends AbstractTriggerCommand<PushControlSurface, PushConfiguration>
{
    /**
     * The track which was selected when the Master button was pressed.
     *
     * @param bank The bank of the track, either the normal or the FX tracks
     * @param index The index of the track on the bank page, -1 if none was selected
     * @param position The position of the track, to notice if the page was scrolled
     */
    private record PreviousTrack (ITrackBank bank, int index, int position)
    {
        // Intentionally empty
    }


    private boolean       quitMasterMode                = false;
    private int           selectedTrackBeforeMasterMode = -1;

    // Only Push 1, null if the master track was not selected with the Master button
    private PreviousTrack previousTrack                 = null;


    /**
     * Constructor.
     *
     * @param model The model
     * @param surface The surface
     */
    public MastertrackCommand (final IModel model, final PushControlSurface surface)
    {
        super (model, surface);

        if (this.surface.getConfiguration ().isPushModern ())
            return;

        this.surface.getModeManager ().addChangeListener ( (oldMode, newMode) -> this.handleModeChange (oldMode, newMode));
        this.model.getMasterTrack ().addSelectionObserver ( (index, isSelected) -> {
            if (!isSelected)
                this.previousTrack = null;
        });
    }


    /** {@inheritDoc} */
    @Override
    public void executeNormal (final ButtonEvent event)
    {
        // Avoid accidentally leaving the browser
        final ModeManager modeManager = this.surface.getModeManager ();
        if (modeManager.isActive (Modes.BROWSER))
            return;

        switch (event)
        {
            case DOWN:
                this.quitMasterMode = false;
                break;

            case UP:
                this.handleButtonUp (modeManager);
                break;

            case LONG:
                this.quitMasterMode = true;
                modeManager.setTemporary (Modes.FRAME);
                break;
        }
    }


    /** {@inheritDoc} */
    @Override
    public void executeShifted (final ButtonEvent event)
    {
        if (event == ButtonEvent.DOWN)
            this.model.getTransport ().returnToArrangement ();
    }


    private void handleButtonUp (final ModeManager modeManager)
    {
        if (this.quitMasterMode)
        {
            modeManager.restore ();
            return;
        }

        if (Modes.MASTER.equals (modeManager.getActiveID ()))
        {
            // Push 1 stays in Master mode, use the Volume or Pan/Send button to leave it
            if (this.surface.getConfiguration ().isPushModern () && this.selectedTrackBeforeMasterMode >= 0)
                this.model.getCurrentTrackBank ().getItem (this.selectedTrackBeforeMasterMode).select ();
            return;
        }

        this.storePreviousTrack ();
        modeManager.setActive (Modes.MASTER);
        this.model.getMasterTrack ().select ();
        final ITrack cursorTrack = this.model.getCursorTrack ();
        this.selectedTrackBeforeMasterMode = cursorTrack.doesExist () ? cursorTrack.getIndex () : -1;
    }


    /**
     * Push 1: remember the selected track, before the master track gets selected.
     */
    private void storePreviousTrack ()
    {
        // Keep the track if the master track is still selected, e.g. when returning from Device mode
        if (this.surface.getConfiguration ().isPushModern () || this.model.getMasterTrack ().isSelected ())
            return;

        final ITrackBank bank = this.model.getCurrentTrackBank ();
        final Optional<ITrack> track = bank.getSelectedItem ();
        this.previousTrack = track.isPresent () ? new PreviousTrack (bank, track.get ().getIndex (), track.get ().getPosition ()) : new PreviousTrack (bank, -1, -1);
    }


    /**
     * Push 1: select the previous track again when a mode which shows the tracks gets active, e.g.
     * Volume mode. Other modes like Device mode keep the master track selected, to edit its devices.
     *
     * @param oldMode The mode which was active before, null at startup
     * @param newMode The mode which got active
     */
    private void handleModeChange (final Modes oldMode, final Modes newMode)
    {
        // Do not change the selection at startup
        if (oldMode == null || !Modes.isMixMode (newMode) || this.surface.getModeManager ().isTemporary () || !this.model.getMasterTrack ().isSelected ())
            return;

        // There is no previous track if the master track was selected in Bitwig
        final PreviousTrack track = this.previousTrack == null ? new PreviousTrack (this.model.getCurrentTrackBank (), -1, -1) : this.previousTrack;

        // Delayed, to select the track after the button command has finished
        this.surface.scheduleTask ( () -> this.selectPreviousTrack (track), 0);
    }


    /**
     * Push 1: select the previous track. If it is not on the current page, e.g. because of a switch
     * between the normal and the FX tracks, the first track of the page is selected.
     *
     * @param track The track to select
     */
    private void selectPreviousTrack (final PreviousTrack track)
    {
        final ITrackBank bank = this.model.getCurrentTrackBank ();
        if (bank == track.bank () && track.index () >= 0)
        {
            final ITrack item = bank.getItem (track.index ());
            if (item.doesExist () && item.getPosition () == track.position ())
            {
                item.select ();
                return;
            }
        }

        final ITrack firstItem = bank.getItem (0);
        if (firstItem.doesExist ())
            firstItem.select ();
    }
}
