// Written by Jürgen Moßgraber - mossgrabers.de
// (c) 2017-2026
// Licensed under LGPLv3 - http://www.gnu.org/licenses/lgpl-3.0.txt

package de.mossgrabers.controller.ableton.push;

import de.mossgrabers.controller.ableton.push.mode.device.UserMode;
import de.mossgrabers.framework.featuregroup.ModeManager;
import de.mossgrabers.framework.mode.Modes;
import de.mossgrabers.framework.utils.ButtonEvent;


/**
 * Push 1: the modes which can be activated after the controller has started.
 */
public enum StartMode
{
    /** Track mode. */
    TRACK("Track", Modes.TRACK),
    /** Volume mode. */
    VOLUME("Volume", Modes.VOLUME),
    /** Device mode. */
    DEVICE("Device", Modes.DEVICE_PARAMS),
    /** Clip mode. */
    CLIP("Clip", Modes.CLIP),
    /** The Track Remote controls of User mode. */
    TRACK_REMOTE("Track Remote", Modes.USER),
    /** The Project Remote controls of User mode. */
    PROJECT_REMOTE("Project Remote", Modes.USER);


    private final String label;
    private final Modes  modeID;


    private StartMode (final String label, final Modes modeID)
    {
        this.label = label;
        this.modeID = modeID;
    }


    /**
     * Get the label of the mode in the settings.
     *
     * @return The label
     */
    public String getLabel ()
    {
        return this.label;
    }


    /**
     * Get the labels of all modes.
     *
     * @return The labels
     */
    public static String [] getLabels ()
    {
        final StartMode [] modes = values ();
        final String [] labels = new String [modes.length];
        for (int i = 0; i < modes.length; i++)
            labels[i] = modes[i].label;
        return labels;
    }


    /**
     * Get the mode with the given label.
     *
     * @param label The label
     * @return The mode, Track if there is none with this label
     */
    public static StartMode lookup (final String label)
    {
        for (final StartMode mode: values ())
        {
            if (mode.label.equals (label))
                return mode;
        }
        return TRACK;
    }


    /**
     * Activate the mode. Master mode stays active, since it follows the selection of the master
     * track in Bitwig.
     *
     * @param modeManager The mode manager
     */
    public void activate (final ModeManager modeManager)
    {
        if (modeManager.isActive (Modes.MASTER))
            return;

        modeManager.setActive (this.modeID);

        // User mode starts with Project Remote, Row 2 button 2 switches to Track Remote
        if (this == TRACK_REMOTE && modeManager.get (Modes.USER) instanceof final UserMode userMode)
            userMode.onSecondRow (1, ButtonEvent.UP);
    }
}
