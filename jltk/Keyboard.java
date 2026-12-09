package jltk;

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

import javafx.scene.input.KeyCode;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The class Keyboard gives information about the keyboard of the window, which has the focus.
 * It can be used without an app, e.g. in a loop:
 * <pre>
 * while(!Keyboard.isKeyDown("escape")){
 *     if(Keyboard.isKeyDown("left")){
 *         pen.turn(-5);
 *     }
 *     ...
 * }
 * </pre>
 * <p>Key names (always lower case):</p>
 * <ul>
 * <li>letters "a" - "z", digits "0" - "9" (also on the numeric keypad)</li>
 * <li>"up", "down", "left", "right" (cursor keys)</li>
 * <li>"enter", "space", "tab", "escape", "backspace", "delete"</li>
 * <li>"shift", "control", "alt"</li>
 * <li>"f1" - "f12" (function keys)</li>
 * </ul>
 * <p>
 * The same names are passed to onKeyPressed(String) and onKeyReleased(String) of the class App.
 * Parts of this class are taken from the Greenfoot project (licensed under GPL 2 or later).
 * </p>
 *
 * @author M. Schulte
 * @version 08.12.2026
 */
public class Keyboard
{
    private static volatile boolean hasNumLock = true;
    // The sets are changed by the JavaFX thread and read by the thread of the student program.
    private static final Set<String> keysDown = ConcurrentHashMap.newKeySet();
    private static final Set<String> pressedSinceCheck = ConcurrentHashMap.newKeySet();
    private static String lastKeyPressed = "";

    // The following methods are from the Greenfoot project (with some changes), licensed under GPL 2 or later
    // greenfoot\src\greenfoot\gui\input\KeyboardManager.java see http://www.greenfoot.org/download/files/source/Greenfoot-source-371.zip

    private Keyboard()
    {
    }

    /**
     * Checks whether a key, identified by its name, is currently down or was pressed since the last
     * check of this key. So even a very short key press between two checks is not lost.
     *
     * @param pKey The name of the key, e.g. "a", "space" or "left" (see class documentation)
     * @return true, if the key is down or was pressed since the last check, else false
     */
    public static boolean isKeyDown(String pKey)
    {
        if(pKey == null){
            return false;
        }
        String key = pKey.toLowerCase();
        // remove() has to be executed in every case, so | instead of ||
        return keysDown.contains(key) | pressedSinceCheck.remove(key);
    }

    /**
     * Returns the name of the key that was pressed last (see class documentation). After calling
     * this method, it returns "" until another key is pressed. So every key press is returned once.
     *
     * @return The name of the last pressed key or "", if no key was pressed since the last call
     */
    public static synchronized String getKey()
    {
        String result = lastKeyPressed;
        lastKeyPressed = "";
        return result;
    }

    /**
     * Notifies that a key has been pressed. (For internal use)
     *
     * @param keyCode The KeyCode from KeyEvent.getCode()
     * @return The name of the key
     */
    protected static synchronized String keyPressed(KeyCode keyCode)
    {
        String keyName = getKeyName(keyCode);
        keysDown.add(keyName);
        pressedSinceCheck.add(keyName);
        lastKeyPressed = keyName;
        return keyName;
    }

    /**
     * Notifies that a key has been released. (For internal use)
     *
     * @param keyCode The KeyCode from KeyEvent.getCode()
     * @return The name of the key
     */
    protected static synchronized String keyReleased(KeyCode keyCode)
    {
        String keyName = getKeyName(keyCode);
        keysDown.remove(keyName);
        return keyName;
    }

    /**
     * Translate the "key pad" directional keys according to the status of numlock,
     * and otherwise translate a KeyCode into the key name. (For internal use)
     * 
     * @param keycode  The original keycode
     * @return   The translated key name
     */
    protected static String getKeyName(KeyCode keycode){

        if (keycode.ordinal() >= KeyCode.NUMPAD0.ordinal() && keycode.ordinal() <= KeyCode.NUMPAD9.ordinal()) {
            // At least on linux, we can only get these codes if numlock is on; in that
            // case we want to map to a digit anyway.
            return "" + (char)('0' + (keycode.ordinal() - KeyCode.NUMPAD0.ordinal()));
        }

        // Seems on linux (at least) we can't get the numlock state (get an
        // UnsupportedOperationException). Update: on Java 1.7.0_03 at least,
        // we can now retrieve numlock state on linux.
        boolean numlock = true;
        if (hasNumLock)
        {
            try
            {
                numlock = java.awt.Toolkit.getDefaultToolkit().getLockingKeyState(java.awt.event.KeyEvent.VK_NUM_LOCK);
            }
            catch (UnsupportedOperationException usoe)
            {
                // Don't try to get numlock status again
                hasNumLock = false;
            }
        }

        if (numlock)
        {
            // Translate to digit
            if (keycode == KeyCode.KP_UP)
            {
                keycode = KeyCode.DIGIT8;
            }
            else if (keycode == KeyCode.KP_DOWN)
            {
                keycode = KeyCode.DIGIT2;
            }
            else if (keycode == KeyCode.KP_LEFT)
            {
                keycode = KeyCode.DIGIT4;
            }
            else if (keycode == KeyCode.KP_RIGHT)
            {
                keycode = KeyCode.DIGIT6;
            }
        }
        else
        {
            // Translate to direction
            if (keycode == KeyCode.KP_UP)
            {
                keycode = KeyCode.UP;
            }
            else if (keycode == KeyCode.KP_DOWN)
            {
                keycode = KeyCode.DOWN;
            }
            else if (keycode == KeyCode.KP_LEFT)
            {
                keycode = KeyCode.LEFT;
            }
            else if (keycode == KeyCode.KP_RIGHT)
            {
                keycode = KeyCode.RIGHT;
            }
        }

        // Handle the keys where the Greenfoot name doesn't line up with the FX KeyCode.getName():
        switch (keycode)
        {
            case ESCAPE:
                return "escape";
            case BACK_SPACE:
                return "backspace";
            case QUOTE:
                return "\'";
            case CONTROL:
                return "control";
            default:
                break;
        }
        // Fetch the JavaFX name from the KeyCode and lower-case that:
        return keycode.getName().toLowerCase();
    }
}

