// Written by Jürgen Moßgraber - mossgrabers.de
// (c) 2017-2026
// Licensed under LGPLv3 - http://www.gnu.org/licenses/lgpl-3.0.txt

package de.mossgrabers.controller.ableton.push;

import de.mossgrabers.controller.ableton.push.controller.PushControlSurface;
import de.mossgrabers.controller.ableton.push.mode.device.UserMode;
import de.mossgrabers.framework.daw.IApplication;
import de.mossgrabers.framework.daw.IModel;
import de.mossgrabers.framework.featuregroup.ModeManager;
import de.mossgrabers.framework.mode.Modes;


/**
 * Push 1: show and hide panels of Bitwig depending on the active mode.
 * <p>
 * Checked on every flush rather than on mode changes, because User mode switches between Project
 * and Track Remote controls without a mode change.
 */
public class ModePanels
{
    /** The panels to show for a mode: Inspector Panel, Device Panel, Project Panel. */
    private enum Layout
    {
        TRACK(true, true, false),
        VOLUME(true, true, true),
        DEVICE(false, true, false),
        TRACK_REMOTE(true, true, false),
        PROJECT_REMOTE(false, false, true),
        MASTER(false, true, true);


        private final boolean showInspector;
        private final boolean showDevicePanel;
        private final boolean showProjectPanel;


        private Layout (final boolean showInspector, final boolean showDevicePanel, final boolean showProjectPanel)
        {
            this.showInspector = showInspector;
            this.showDevicePanel = showDevicePanel;
            this.showProjectPanel = showProjectPanel;
        }
    }


    // IDs of Bitwig actions
    private static final String      ACTION_FOCUS_TRACK_HEADERS  = "focus_track_header_area";
    private static final String      ACTION_FOCUS_INSPECTOR      = "focus_or_toggle_inspector";
    private static final String      ACTION_TOGGLE_INSPECTOR     = "toggle_inspector";
    private static final String      ACTION_FOCUS_DEVICE_PANEL   = "focus_or_toggle_device_panel";
    private static final String      ACTION_TOGGLE_DEVICE_PANEL  = "toggle_device_panel";
    private static final String      ACTION_FOCUS_PROJECT_PANEL  = "focus_or_toggle_song_panel";
    private static final String      ACTION_TOGGLE_PROJECT_PANEL = "toggle_song_panel";

    private final PushControlSurface surface;
    private final IModel             model;
    private final PushConfiguration  configuration;
    private Layout                   lastLayout                  = null;


    /**
     * Constructor.
     *
     * @param surface The control surface
     * @param model The model
     * @param configuration The configuration
     */
    public ModePanels (final PushControlSurface surface, final IModel model, final PushConfiguration configuration)
    {
        this.surface = surface;
        this.model = model;
        this.configuration = configuration;
    }


    /**
     * Show and hide the panels for the active mode, if the mode changed since the last call.
     */
    public void update ()
    {
        if (!this.configuration.isPanelsFollowMode ())
        {
            // Apply the layout when the setting is turned on
            this.lastLayout = null;
            return;
        }

        final ModeManager modeManager = this.surface.getModeManager ();
        final Layout layout = getLayout (modeManager);

        // Don't apply the layout again when returning from a temporary mode without a layout
        if (layout == this.lastLayout || layout == null && modeManager.isTemporary ())
            return;
        this.lastLayout = layout;

        // Other modes leave the panels as they are
        if (layout == null)
            return;

        final IApplication application = this.model.getApplication ();
        setPanelVisible (application, layout.showInspector, ACTION_FOCUS_INSPECTOR, ACTION_TOGGLE_INSPECTOR);
        setPanelVisible (application, layout.showProjectPanel, ACTION_FOCUS_PROJECT_PANEL, ACTION_TOGGLE_PROJECT_PANEL);
        setPanelVisible (application, layout.showDevicePanel, ACTION_FOCUS_DEVICE_PANEL, ACTION_TOGGLE_DEVICE_PANEL);

        // In device modes the focus stays in the Device Panel, which keeps the device highlighted
        if (layout != Layout.DEVICE)
            application.invokeAction (ACTION_FOCUS_TRACK_HEADERS);
    }


    /**
     * Get the layout for the active mode.
     *
     * @param modeManager The mode manager
     * @return The layout or null if the mode has none
     */
    private static Layout getLayout (final ModeManager modeManager)
    {
        final Modes modeID = modeManager.getActiveID ();
        if (modeID == null)
            return null;

        if (Modes.isLayerMode (modeID))
            return Layout.DEVICE;

        switch (modeID)
        {
            case TRACK:
                return Layout.TRACK;

            case VOLUME:
                return Layout.VOLUME;

            case DEVICE_PARAMS, DEVICE_CHAINS:
                return Layout.DEVICE;

            case MASTER:
                return Layout.MASTER;

            case USER:
                return modeManager.get (Modes.USER) instanceof final UserMode userMode && userMode.isProjectRemote () ? Layout.PROJECT_REMOTE : Layout.TRACK_REMOTE;

            default:
                return null;
        }
    }


    /**
     * Show or hide a panel. Bitwig does not tell if a panel is visible, therefore it is always shown
     * first, which makes sure that toggling hides it.
     *
     * @param application The application
     * @param isVisible True to show the panel, false to hide it
     * @param focusActionID The ID of the "focus or toggle" action of the panel
     * @param toggleActionID The ID of the "toggle" action of the panel
     */
    private static void setPanelVisible (final IApplication application, final boolean isVisible, final String focusActionID, final String toggleActionID)
    {
        showPanel (application, focusActionID);
        if (!isVisible)
            application.invokeAction (toggleActionID);
    }


    /**
     * Show and focus a panel. The track headers are focused first, since the "focus or toggle"
     * action hides a panel which already has the focus.
     *
     * @param application The application
     * @param focusActionID The ID of the "focus or toggle" action of the panel
     */
    private static void showPanel (final IApplication application, final String focusActionID)
    {
        application.invokeAction (ACTION_FOCUS_TRACK_HEADERS);
        application.invokeAction (focusActionID);
    }
}
