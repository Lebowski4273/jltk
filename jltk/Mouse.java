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

import javafx.application.Platform;

/**
 * The class Mouse gives information about the mouse on the active window (the window, which was
 * created or focused last). All methods are static, so you do not need an object of this class:
 * <pre>
 * while(!Mouse.isPressed()){
 *     // wait for a mouse click
 * }
 * pen.moveTo(Mouse.getX(), Mouse.getY());
 * </pre>
 * <p>
 * The values are updated, when the mouse moves over the window or a button is pressed. Outside the
 * window the last values are kept. If you want to react on mouse events, you can also override the
 * methods onMousePressed(), onMouseMoved(), ... in your subclass of App.
 * </p>
 * <p>
 * If a method is not called from an event method, it waits one millisecond. So a loop like the one
 * above does not use the full processor time.
 * </p>
 *
 * @author Martin Schulte
 * @version 08.12.2026
 */
public class Mouse
{
    /**
     * There are no objects of this class, all methods are static.
     */
    private Mouse()
    {
    }

    /**
     * Returns the current x-coordinate of the mouse cursor on the active window, no matter if a
     * mouse button is pressed or not.
     *
     * @return x-coordinate of the mouse cursor, -1 if there is no window
     */
    public static int getX()
    {
        Window window = Mouse.window();
        return window != null ? (int) window.getMouseX() : -1;
    }

    /**
     * Returns the current y-coordinate of the mouse cursor on the active window, no matter if a
     * mouse button is pressed or not.
     *
     * @return y-coordinate of the mouse cursor, -1 if there is no window
     */
    public static int getY()
    {
        Window window = Mouse.window();
        return window != null ? (int) window.getMouseY() : -1;
    }

    /**
     * Returns true, if a mouse button is pressed just in the moment this method is called.
     *
     * @return true, if a mouse button is pressed
     */
    public static boolean isPressed()
    {
        Window window = Mouse.window();
        return window != null && window.isMouseButtonDown;
    }

    /**
     * Returns true, if the last mouse click was a double click.
     *
     * @return true, if the last click was a double click
     */
    public static boolean wasDoubleClick()
    {
        Window window = Mouse.window();
        return window != null && window.wasDoubleClick;
    }

    /**
     * Returns true, if the last mouse click was a double click.
     *
     * @return true, if the last click was a double click
     * @deprecated Use wasDoubleClick() instead.
     */
    @Deprecated
    public static boolean wasDoubleclick()
    {
        return Mouse.wasDoubleClick();
    }

    /**
     * Returns the number of the mouse button, that was pressed last: 1 is the left button,
     * 2 the middle button and 3 the right button. If no button was pressed yet, 0 is returned.
     *
     * @return The number of the mouse button, -1 if there is no window
     */
    public static int button(){
        Window window = Mouse.window();
        return window != null ? window.buttonNumber : -1;
    }

    /**
     * Returns the active window after a short pause (not on the JavaFX thread). Prints a message,
     * if there is no window. (For internal use)
     */
    private static Window window(){
        if(!Platform.isFxApplicationThread()){
            try{
                Thread.sleep(1);
            }catch(InterruptedException e){
                Thread.currentThread().interrupt();
            }
        }
        Window window = Window.topWindow;
        if(window == null){
            System.out.println("jltk: Die Maus kann erst abgefragt werden, wenn es ein Fenster gibt.");
        }
        return window;
    }
}
