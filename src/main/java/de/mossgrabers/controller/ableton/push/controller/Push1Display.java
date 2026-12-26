// Written by Jürgen Moßgraber - mossgrabers.de
// (c) 2017-2026
// Licensed under LGPLv3 - http://www.gnu.org/licenses/lgpl-3.0.txt

package de.mossgrabers.controller.ableton.push.controller;

import de.mossgrabers.controller.ableton.push.PushConfiguration;
import de.mossgrabers.framework.controller.display.AbstractTextDisplay;
import de.mossgrabers.framework.controller.display.Format;
import de.mossgrabers.framework.controller.display.ITextDisplay;
import de.mossgrabers.framework.daw.IHost;
import de.mossgrabers.framework.daw.data.IChannel;
import de.mossgrabers.framework.daw.midi.IMidiOutput;
import de.mossgrabers.framework.utils.Pair;
import de.mossgrabers.framework.utils.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * The display of Push 1.
 *
 * @author Jürgen Moßgraber
 */
public class Push1Display extends AbstractTextDisplay
{
    /** Push character codes for value bars - a dash. */
    public static final String     BARS_NON      = Character.toString ((char) 6);
    /** Push character codes for value bars - one bar. */
    public static final String     BARS_ONE      = Character.toString ((char) 3);
    /** Push character codes for value bars - two bars. */
    public static final String     BARS_TWO      = Character.toString ((char) 5);
    /** Push character codes for value bars - one bar to the left. */
    public static final String     BARS_ONE_L    = Character.toString ((char) 4);
    /** Push character codes for value bars - four dashes. */
    private static final String    NON_4         = BARS_NON + BARS_NON + BARS_NON + BARS_NON;
    /** Push character codes for value bars - the right arrow. */
    public static final String     SELECT_ARROW  = Character.toString ((char) 127);
    /** Push character for a degree sign. */
    public static final String     DEGREE        = Character.toString ((char) 9);
    /** Push character for a right arrow. */
    public static final String     RIGHT_ARROW   = Character.toString ((char) 30);
    /** Push character for a folder icon. */
    public static final String     FOLDER        = Character.toString ((char) 7);
    /** Push character for three rows. */
    public static final String     THREE_ROWS    = Character.toString ((char) 2);
    /** Push character for the division sign. */
    public static final String     DIVISION      = Character.toString ((char) 24);

    private static final String [] SYSEX_MESSAGE =
    {
        "F0 47 7F 15 18 00 45 00 ",
        "F0 47 7F 15 19 00 45 00 ",
        "F0 47 7F 15 1A 00 45 00 ",
        "F0 47 7F 15 1B 00 45 00 "
    };

    /** Number of characters of the volume indicator text in the top row. */
    private static final int       VOLUME_TEXT_LENGTH = 8;

    /**
     * The dB value at which each of the 16 steps of the volume meter on the scene buttons is
     * reached, from the bottom button upwards. Two steps per button: dim, then bright. The meter
     * rounds to the nearest step: step n is reached when the volume fader in Bitwig shows
     * (n - 0.5)/16 of its height, so a fader at a step's exact height is safely past it. Read in
     * Bitwig: 0 % is -inf dB, 25 % is -32.1 dB, 50 % is -14.4 dB, 75 % is -4.7 dB, 100 % is +6
     * dB. Between these points the dB value is interpolated linearly; below 25 % the amplitude
     * is, because the dB value drops to -inf there.
     */
    private static final double [] METER_STEPS_DB     =
    {
        -50.2, -40.6,                                 // Button 1 (bottom)
        -36.2, -33.3,                                 // Button 2: bright at a quarter of the fader height
        -29.9, -25.5,                                 // Button 3
        -21.0, -16.6,                                 // Button 4: bright at half the fader height
        -13.2, -10.8,                                 // Button 5
        -8.3, -5.9,                                   // Button 6: bright at three quarters
        -3.4, -0.7,                                   // Button 7
        2.0, 4.7                                      // Button 8 (top): bright near the maximum
    };

    /** Finds the number in a dB text such as "-12.3 dB". */
    private static final Pattern   DB_NUMBER          = Pattern.compile ("[-+]?\\d+(\\.\\d+)?");

    private final int              maxParameterValue;
    private IChannel               volumeIndicatorChannel;
    private boolean                isVolumeIndicatorTouched;


    /**
     * Constructor. 4 rows (0-3) with 4 blocks (0-3). Each block consists of 17 characters or 2
     * cells (0-7).
     *
     * @param host The host
     * @param maxParameterValue The maximum parameter value (upper bound)
     * @param output The MIDI output
     * @param configuration The Push configuration
     */
    public Push1Display (final IHost host, final int maxParameterValue, final IMidiOutput output, final PushConfiguration configuration)
    {
        super (host, output, 4 /* No of rows */, 8 /* No of cells */, 68 /* No of characters */);

        this.maxParameterValue = maxParameterValue;
    }


    /** {@inheritDoc} */
    @Override
    public void shutdown ()
    {
        this.clear ().setBlock (1, 1, "     Please start").setBlock (1, 2, this.host.getName () + " to play...").allDone ().flush ();
    }


    /**
     * Set whether the knob which controls the volume indicator is touched. Releasing the knob hides
     * the indicator.
     *
     * @param isTouched True if touched
     */
    public void setVolumeIndicatorTouched (final boolean isTouched)
    {
        this.isVolumeIndicatorTouched = isTouched;
        if (!isTouched)
            this.volumeIndicatorChannel = null;
    }


    /**
     * Show the volume of the given channel: its value in the top right corner of the display, and
     * as a meter on the scene buttons (see PushControllerSetup). Only has an effect while the knob
     * is touched, see {@link #setVolumeIndicatorTouched(boolean)}.
     *
     * @param channel The channel whose volume to show
     */
    public void showVolumeIndicator (final IChannel channel)
    {
        if (this.isVolumeIndicatorTouched)
            this.volumeIndicatorChannel = channel;
    }


    /**
     * Is the volume indicator currently shown?
     *
     * @return True if the volume value and the scene button meter are shown
     */
    public boolean isVolumeIndicatorActive ()
    {
        return this.volumeIndicatorChannel != null;
    }


    /**
     * Get the color of one scene button of the volume meter. The meter follows the height of the
     * volume fader in Bitwig in 16 steps (see METER_STEPS_DB), 2 per button, filled from the
     * bottom button upwards. A button is bright when both of its steps are reached, dim when only
     * the lower one is, and off otherwise.
     *
     * @param index The index of the scene button, 0 is the top one
     * @return The color index, or -1 if the volume indicator is not shown
     */
    public int getVolumeMeterColor (final int index)
    {
        final IChannel channel = this.volumeIndicatorChannel;
        if (channel == null)
            return -1;

        final double decibels = parseDecibels (channel.getVolumeStr ());
        int steps = 0;
        while (steps < METER_STEPS_DB.length && decibels >= METER_STEPS_DB[steps])
            steps++;

        final int fromBottom = 7 - index;
        if (steps >= 2 * fromBottom + 2)
            return PushColorManager.PUSH1_COLOR_SCENE_YELLOW_HI;
        if (steps == 2 * fromBottom + 1)
            return PushColorManager.PUSH1_COLOR_SCENE_YELLOW;
        return PushColorManager.PUSH1_COLOR_BLACK;
    }


    /**
     * Get the dB value from a volume text as Bitwig shows it, e.g. "-12.3 dB" or "-inf dB".
     *
     * @param text The volume text
     * @return The value in dB, negative infinity for silence or if the text has no number
     */
    private static double parseDecibels (final String text)
    {
        if (text == null)
            return Double.NEGATIVE_INFINITY;
        final String normalized = text.replace ('−', '-').replace (',', '.');
        if (normalized.contains ("inf") || normalized.contains ("∞"))
            return Double.NEGATIVE_INFINITY;
        final Matcher matcher = DB_NUMBER.matcher (normalized);
        return matcher.find () ? Double.parseDouble (matcher.group ()) : Double.NEGATIVE_INFINITY;
    }


    /** {@inheritDoc} */
    @Override
    public ITextDisplay done (final int row)
    {
        super.done (row);

        final IChannel channel = this.volumeIndicatorChannel;
        if (channel != null && row == 0)
            this.message[row] = this.addVolumeValue (this.message[row], channel);
        return this;
    }


    /**
     * Draw the volume value over the right end of the top row, with a blank in front of it to
     * separate it from the mode's content.
     *
     * @param text The text of the top row
     * @param channel The channel whose volume to show
     * @return The text with the volume value
     */
    private String addVolumeValue (final String text, final IChannel channel)
    {
        final String line = StringUtils.pad (text, this.noOfCharacters);
        final String value = StringUtils.pad (channel.getVolumeStr (VOLUME_TEXT_LENGTH), VOLUME_TEXT_LENGTH).trim ();
        final String rightAligned = " ".repeat (VOLUME_TEXT_LENGTH - value.length ()) + value;
        return line.substring (0, this.noOfCharacters - VOLUME_TEXT_LENGTH - 1) + " " + rightAligned;
    }


    /** {@inheritDoc} */
    @Override
    public ITextDisplay clearCell (final int row, final int column)
    {
        this.cells[row * this.noOfCells + column] = column % 2 == 0 ? "         " : "        ";
        return this;
    }


    /** {@inheritDoc} */
    @Override
    public ITextDisplay setBlock (final int row, final int block, final String value)
    {
        final int cell = 2 * block;
        // Convert before splitting and padding so expanded ASCII replacements stay within the block.
        final String asciiValue = StringUtils.fixASCII (value);
        if (asciiValue.length () > 9)
        {
            this.cells[row * 8 + cell] = asciiValue.substring (0, 9);
            this.cells[row * 8 + cell + 1] = StringUtils.pad (asciiValue.substring (9), 8, ' ');
        }
        else
        {
            this.cells[row * 8 + cell] = StringUtils.pad (asciiValue, 9, ' ');
            this.clearCell (row, cell + 1);
        }
        return this;
    }


    /** {@inheritDoc} */
    @Override
    public ITextDisplay setCell (final int row, final int cell, final int value, final Format format)
    {
        return this.setCell (row, cell, formatStr (value, format, this.maxParameterValue));
    }


    /** {@inheritDoc} */
    @Override
    public ITextDisplay setCell (final int row, final int cell, final String value)
    {
        // Convert before padding so replacements such as "±" -> "+-" do not increase the cell width.
        this.cells[row * 8 + cell] = StringUtils.pad (StringUtils.fixASCII (value), 8, ' ') + (cell % 2 == 0 ? " " : "");
        return this;
    }


    /** {@inheritDoc} */
    @Override
    protected String convertCharacterset (final String text)
    {
        final String t = text.replace (Push1Display.BARS_NON, "-").replace (Push1Display.BARS_ONE, "|").replace (Push1Display.BARS_TWO, "|").replace (Push1Display.BARS_ONE_L, "|").replace (Push1Display.SELECT_ARROW, ">").replace (Push1Display.RIGHT_ARROW, ">");
        final StringBuilder sb = new StringBuilder (t.length ());
        int beginIndex = 0;
        int endIndex = 17;
        for (int i = 0; i < 4; i++)
        {
            sb.append (t.substring (beginIndex, endIndex));
            beginIndex += 17;
            endIndex += 17;
            if (i != 3)
                sb.append (' ');
        }
        return sb.toString ();
    }


    /** {@inheritDoc} */
    @Override
    public void writeLine (final int row, final String text, final String previousText)
    {
        final String asciiText = StringUtils.fixASCII (text);
        this.output.sendSysex (Push1Display.SYSEX_MESSAGE[row] + StringUtils.asciiToHex (asciiText) + "F7");
    }


    private static String formatStr (final int value, final Format format, final int maxParam)
    {
        switch (format)
        {
            case FORMAT_VALUE:
                return formatValue (value, maxParam);
            case FORMAT_PAN:
                return formatPan (value, maxParam);
            default:
                return Integer.toString (value);
        }
    }


    /**
     * Convert a value into a 8 character filled bar for the Push 1 display.
     *
     * @param value The value
     * @param maxParam The maximum value
     * @return The formatted bar
     */
    public static String formatValue (final int value, final int maxParam)
    {
        final StringBuilder n = new StringBuilder ();
        Arrays.asList (fillFields (value, maxParam)).forEach (n::append);
        return n.toString ();
    }


    /**
     * Convert a value into a 8 character bar for the Push 1 display. Besides the filled modulated
     * value bar, the value is displayed as one small bar.
     *
     * @param modulated The modulated value
     * @param value The value
     * @param maxParam The maximum value
     * @return The formatted bar
     */
    public static String formatValue (final int modulated, final int value, final int maxParam)
    {
        final String [] fields = fillFields (value, maxParam);

        final int noOfBarsModulated = (int) Math.round (16.0 * modulated / maxParam);
        final int pos = noOfBarsModulated / 2;
        if (noOfBarsModulated % 2 == 0)
        {
            if (pos > 0)
            {
                if (fields[pos - 1].charAt (0) == BARS_NON.charAt (0))
                    fields[pos - 1] = BARS_ONE_L;
                else if (fields[pos].charAt (0) == BARS_ONE.charAt (0))
                    fields[pos - 1] = BARS_TWO;
            }
        }
        else
        {
            if (fields[pos].charAt (0) == BARS_NON.charAt (0))
                fields[pos] = BARS_ONE;
            else
                fields[pos] = BARS_TWO;
        }

        final StringBuilder n = new StringBuilder ();
        Arrays.asList (fields).forEach (n::append);
        return n.toString ();
    }


    private static String [] fillFields (final int value, final int maxParam)
    {
        final String [] fields = new String [8];
        Arrays.fill (fields, Push1Display.BARS_NON);

        final int noOfBars = (int) Math.round (16.0 * value / maxParam);
        int count;
        for (count = 0; count < noOfBars / 2; count++)
            fields[count] = Push1Display.BARS_TWO;
        if (noOfBars % 2 == 1)
            fields[count] = Push1Display.BARS_ONE;

        return fields;
    }


    private static String formatPan (final int pan, final int maxParam)
    {
        final int middle = maxParam / 2;
        if (pan == middle)
            return Push1Display.NON_4 + Push1Display.NON_4;
        final boolean isLeft = pan < middle;
        final int pos = isLeft ? middle - pan : pan - middle;
        final int noOfBars = 16 * pos / maxParam;
        StringBuilder n = new StringBuilder ();
        for (int i = 0; i < noOfBars / 2; i++)
            n.append (BARS_TWO);
        if (pan >= maxParam - 1)
            n.append (BARS_TWO);
        else if (noOfBars % 2 == 1)
            n.append (isLeft ? Push1Display.BARS_ONE_L : Push1Display.BARS_ONE);
        n = new StringBuilder (Push1Display.NON_4).append (StringUtils.pad (n.toString (), 4, Push1Display.BARS_NON.charAt (0)));
        return isLeft ? n.reverse ().toString () : n.toString ();
    }


    /**
     * Fills a list for drawing a menu.
     *
     * @param displaySize The number of rows to fill
     * @param elements All elements
     * @param selectedIndex The selected index in the elements
     * @return The menu items including the selected element
     */
    public static List<Pair<String, Boolean>> createMenuList (final int displaySize, final String [] elements, final int selectedIndex)
    {
        final List<Pair<String, Boolean>> menu = new ArrayList<> ();
        final int startIndex = Math.clamp (selectedIndex, 0, Math.max (elements.length - displaySize, 0));
        for (int i = 0; i < displaySize; i++)
        {
            final int pos = startIndex + i;
            final String itemName = pos < elements.length ? elements[pos] : "";
            menu.add (new Pair<> (itemName, Boolean.valueOf (pos == selectedIndex)));
        }
        return menu;
    }


    /** {@inheritDoc} */
    @Override
    protected void updateNotification ()
    {
        final int blockLength = 17;
        final String trimmed = this.notificationMessage.trim ();
        final int length = trimmed.length ();
        if (length > blockLength)
        {
            super.updateNotification ();
            return;
        }

        String text = this.currentMessage[0].substring (0, this.noOfCharacters - blockLength) + StringUtils.pad (trimmed, blockLength);
        this.updateLine (0, text, this.currentMessage[0]);
        text = this.currentMessage[1].substring (0, this.noOfCharacters - blockLength) + StringUtils.pad ("", blockLength);
        this.updateLine (1, text, this.currentMessage[1]);
    }
}