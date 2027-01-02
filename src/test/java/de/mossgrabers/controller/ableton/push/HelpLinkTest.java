package de.mossgrabers.controller.ableton.push;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.mossgrabers.bitwig.controller.ableton.push.Push1ControllerExtensionDefinition;
import de.mossgrabers.bitwig.controller.ableton.push.Push2ControllerExtensionDefinition;
import de.mossgrabers.bitwig.controller.ableton.push.Push3ControllerExtensionDefinition;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


/**
 * The info icon in the Bitwig controller settings opens the Push 1 controls reference. The other
 * controllers keep the DrivenByMoss manual.
 */
@DisplayName("Info icon in the controller settings")
class HelpLinkTest
{
    private static final String MANUAL = "DrivenByMoss-Manual.pdf";


    @Test
    @DisplayName("Push 1 opens the controls reference")
    void push1OpensControlsReference ()
    {
        assertEquals ("https://github.com/alexanderluedeke/PushOneImprovement/blob/integration/docs/Ableton-Push-Controls.md", new Push1ControllerExtensionDefinition ().getHelpFilePath ());
    }


    @Test
    @DisplayName("Push 2 and 3 still open the manual")
    void otherPushesOpenManual ()
    {
        assertEquals (MANUAL, new Push2ControllerExtensionDefinition ().getHelpFilePath ());
        assertEquals (MANUAL, new Push3ControllerExtensionDefinition ().getHelpFilePath ());
    }
}
