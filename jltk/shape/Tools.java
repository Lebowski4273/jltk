package jltk.shape;
/*
This file is part of jltk (java learning toolkit).
Copyright (C) 2022-2026 Martin Schulte

This program is free software; you can redistribute it and/or
modify it under the terms of the GNU General Public License
as published by the Free Software Foundation; either version 2
of the License, or (at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program; if not, write to the Free Software
Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.

This file is subject to the Classpath exception as provided in the
LICENSE.txt file that accompanied this code.
 */
import jltk.util.FxThread;

/**
 * Static helper methods for games and animations: random numbers, angles, conversion of
 * strings into numbers, time and simple dialogs. All methods are static, e.g.
 * <code>int dice = Tools.randomNumber(1, 6);</code>
 * <p>The behaviour corresponds to the class Tools of the library "Shapes and Sprites" (SaS).
 * The dialogs are JavaFX dialogs.</p>
 *
 * @author M. Schulte
 * @version 08.12.2026
 */
public class Tools
{
    /**
     * There are no objects of this class, all methods are static.
     */
    private Tools()
    {
    }

    /**
     * Returns a random integer between pMin and pMax (both included).
     *
     * @param pMin The smallest possible number
     * @param pMax The greatest possible number
     * @return A random number between pMin and pMax
     */
    public static int randomNumber(int pMin, int pMax)
    {
        return pMin + (int) (Math.random() * (pMax - pMin + 1));
    }

    /**
     * Converts an angle from degrees into radians (e.g. for Math.sin()).
     *
     * @param pDegree The angle in degrees
     * @return The angle in radians
     */
    public static double degreeToRadian(double pDegree)
    {
        return pDegree * Math.PI / 180;
    }

    /**
     * Converts a string into an int, e.g. "42" into 42.
     *
     * @param pText The string
     * @return The number
     * @throws NumberFormatException If the string is not an integer
     */
    public static int stringToInt(String pText)
    {
        return Integer.parseInt(pText);
    }

    /**
     * Converts a string into a double, e.g. "3.5" into 3.5.
     *
     * @param pText The string
     * @return The number
     * @throws NumberFormatException If the string is not a number
     */
    public static double stringToDouble(String pText)
    {
        return Double.parseDouble(pText);
    }

    /**
     * Returns the direction from point (pX1|pY1) to point (pX2|pY2) as angle like the direction
     * of a shape (0 = up, 90 = right, 180 = down, 270 = left). For two equal points 0 is returned.
     *
     * @param pX1 The x-coordinate of the first point
     * @param pY1 The y-coordinate of the first point
     * @param pX2 The x-coordinate of the second point
     * @param pY2 The y-coordinate of the second point
     * @return The direction in degrees
     */
    public static double getDirection(double pX1, double pY1, double pX2, double pY2)
    {
        if(pX1 == pX2 && pY1 == pY2){
            return 0;
        }
        double direction = 90 + Math.atan((pY2 - pY1) / (pX2 - pX1)) * 180 / Math.PI;
        if(pX2 < pX1){
            direction = direction + 180;
        }
        return direction;
    }

    /**
     * Returns the current hour (0 - 23).
     *
     * @return The hour
     */
    public static int getHour()
    {
        return java.time.LocalTime.now().getHour();
    }

    /**
     * Returns the current minute (0 - 59).
     *
     * @return The minute
     */
    public static int getMinute()
    {
        return java.time.LocalTime.now().getMinute();
    }

    /**
     * Returns the current second (0 - 59).
     *
     * @return The second
     */
    public static int getSecond()
    {
        return java.time.LocalTime.now().getSecond();
    }

    /**
     * Returns the current time in milliseconds. Use it as start time for getElapsedTime(long)
     * and getElapsedTimeString(long).
     *
     * @return The current time in milliseconds
     */
    public static long getStartTime()
    {
        return System.currentTimeMillis();
    }

    /**
     * Returns the time in seconds since pStartTime (see getStartTime()) with two decimal places.
     *
     * @param pStartTime The start time
     * @return The elapsed time in seconds
     */
    public static float getElapsedTime(long pStartTime)
    {
        return ((System.currentTimeMillis() - pStartTime) / 10) / 100f;
    }

    /**
     * Returns the time in seconds since pStartTime (see getStartTime()) as text with one
     * decimal place, e.g. "12,3" (decimal separator of the computer).
     *
     * @param pStartTime The start time
     * @return The elapsed time in seconds as text
     */
    public static String getElapsedTimeString(long pStartTime)
    {
        float seconds = ((System.currentTimeMillis() - pStartTime) / 100) / 10f;
        return String.format("%.1f", seconds);
    }

    /**
     * Shows a message in a dialog with the title pTitle and waits, until the user closes it.
     *
     * @param pMessage The message
     * @param pTitle The title of the dialog
     */
    public static void message(String pMessage, String pTitle)
    {
        FxThread.get(() -> {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.NONE, pMessage, javafx.scene.control.ButtonType.OK);
            alert.setTitle(pTitle);
            alert.showAndWait();
            return null;
        });
    }

    /**
     * Shows a question with the buttons yes and no and waits for the answer.
     *
     * @param pQuestion The question
     * @return 0 for yes, 1 for no, -1 if the dialog was closed
     */
    public static int confirmDialog(String pQuestion)
    {
        return FxThread.get(() -> {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.NONE, pQuestion,
                javafx.scene.control.ButtonType.YES, javafx.scene.control.ButtonType.NO);
            alert.setTitle("");
            java.util.Optional<javafx.scene.control.ButtonType> answer = alert.showAndWait();
            if(answer.isPresent() && answer.get() == javafx.scene.control.ButtonType.YES){
                return 0;
            }
            if(answer.isPresent() && answer.get() == javafx.scene.control.ButtonType.NO){
                return 1;
            }
            return -1;
        });
    }

    /**
     * Shows a dialog with a text field and waits for the input.
     *
     * @param pQuestion The question or request
     * @return The input of the user, null if the dialog was cancelled
     */
    public static String inputDialog(String pQuestion)
    {
        return FxThread.get(() -> {
            javafx.scene.control.TextInputDialog dialog = new javafx.scene.control.TextInputDialog();
            dialog.setTitle("");
            dialog.setHeaderText(null);
            dialog.setContentText(pQuestion);
            return dialog.showAndWait().orElse(null);
        });
    }
}
