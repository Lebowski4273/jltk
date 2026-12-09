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



/**
 * The class App handles mouse and keyboard events. It also provides a window (object of the class
 * Window), on which you can draw with a pen or place gui components like buttons, text fields, ...
 * <p>To use this class, create a subclass of it:</p>
 * <pre>
 * public class MyApp extends App
 * {
 *     public MyApp()
 *     {
 *         super(600, 400);   // width and height of the window
 *     }
 * }
 * </pre>
 * <p>For each event (mouse moved, mouse pressed, key pressed, ...) there is a method, which is called
 * when the event occurs. For example, the method <i>onMouseMoved(int pX, int pY)</i> is called when the
 * mouse moves; the parameters are the current x- and y-coordinates of the mouse. In your subclass you
 * override this method and fill it with your own code.</p>
 * <p>To use gui components like buttons or text fields, create an object of the corresponding class and pass
 * the coordinates and the size to the constructor. The origin of the coordinate system is the upper left
 * corner of the window, the x-axis points to the right, the y-axis points down. For example,
 * <code>btn = new Button(60, 80, 100, 25, "Hello World");</code> creates a button with width 100 and height 25.
 * The upper left corner of the button is at (60|80), the button is labeled with "Hello World".
 * Don't forget to import <i>jltk.gui.*</i>.</p>
 * <p>To react to a click on the button, write a method without parameters in your subclass of App and pass its
 * name to the button:</p>
 * <pre>
 * btn.setOnButtonClicked("doSomething");
 * </pre>
 * <p>Now the method <i>doSomething()</i> is called every time the button is clicked. See the package jltk.gui
 * for all gui components.</p>
 * <p>Normally there is only one object of a subclass of App. If you create a second one, it gets its own
 * window: each window invokes the event methods of its own app.</p>
 *
 * @author Martin Schulte
 * @version 09.12.2026
 */
public class App 
{
    /** The window of this app. */
    public Window window;

    /** The last created app. gui elements created without a window are placed on its window. */
    public static volatile App theApp;

    /**
     * Creates the app and its window with the specified size. Call this constructor in the
     * constructor of your subclass with super(width, height).
     *
     * @param pWidth The width of the window
     * @param pHeight The height of the window
     */
    public App(int pWidth, int pHeight)
    {
        App previous = App.theApp;
        if(previous != null){
            System.out.println("jltk: Es gibt schon ein Objekt der Klasse " + previous.getClass().getSimpleName()
                + ". Jedes Fenster ruft die Ereignismethoden seiner eigenen App auf. "
                + "Neue gui-Elemente ohne Fensterangabe erscheinen im Fenster der neuen App.");
        }
        App.theApp = this;
        this.window = new Window(pWidth, pHeight);
        this.window.setAppInstance(this);
    }

    /**
     * Returns the window of this app. You can also use the attribute <code>this.window</code>.
     *
     * @return The window of this app
     */
    public Window getWindow(){
        return this.window;
    }

    // Events. This methods will be invoked, if the corresponding event occurs.
    // Overwrite this methods in your subclass of App

    /**
     * Is called when the mouse is moved over the window. Override this method in your subclass.
     *
     * @param pX The x-coordinate of the mouse position
     * @param pY The y-coordinate of the mouse position
     */
    public void onMouseMoved(int pX, int pY){
    }

    /**
     * Is called when a mouse button is clicked (pressed and released). Override this method in your subclass.
     *
     * @param pX The x-coordinate of the mouse position
     * @param pY The y-coordinate of the mouse position
     */
    public void onMouseClicked(int pX, int pY){
    }

    /**
     * Is called when a mouse button is pressed. Override this method in your subclass.
     *
     * @param pX The x-coordinate of the mouse position
     * @param pY The y-coordinate of the mouse position
     */
    public void onMousePressed(int pX, int pY){
    }

    /**
     * Is called when a mouse button is released. Override this method in your subclass.
     *
     * @param pX The x-coordinate of the mouse position
     * @param pY The y-coordinate of the mouse position
     */
    public void onMouseReleased(int pX, int pY){
    }

    /**
     * Is called when the mouse is moved while a button is pressed. Override this method in your subclass.
     *
     * @param pX The x-coordinate of the mouse position
     * @param pY The y-coordinate of the mouse position
     */
    public void onMouseDragged(int pX, int pY){
    }
    
    /**
     * Is called when the mouse is double-clicked. Override this method in your subclass.
     *
     * @param pX The x-coordinate of the mouse position
     * @param pY The y-coordinate of the mouse position
     */
    public void onMouseDoubleClicked(int pX, int pY){
    }

    /**
     * Is called when a key is pressed. The parameter pKey is the name of the key.
     * <p>The following key names are recognized:</p>
     * <ul>
     *    <li>a-z, 0-9</li>
     *    <li>up, down, left, right (cursor keys)</li>
     *    <li>enter, space, tab, escape, backspace, delete</li>
     *    <li>shift, control, alt</li>
     *    <li>f1-f12 (function keys)</li>
     * </ul>
     * <p>Override this method in your subclass.</p>
     *
     * @param pKey The name of the pressed key
     */
    public void onKeyPressed(String pKey){
    }

    /**
     * Is called when a key is released. The parameter pKey is the name of the key.
     * <p>The following key names are recognized:</p>
     * <ul>
     *    <li>a-z, 0-9</li>
     *    <li>up, down, left, right (cursor keys)</li>
     *    <li>enter, space, tab, escape, backspace, delete</li>
     *    <li>shift, control, alt</li>
     *    <li>f1-f12 (function keys)</li>
     * </ul>
     * <p>Override this method in your subclass.</p>
     *
     * @param pKey The name of the released key
     */
    public void onKeyReleased(String pKey){
    }

    /**
     * Is called again and again, about 60 times per second (once per frame of the window). Use it for
     * animations and games. Override this method in your subclass. Keep it short: while act() is running,
     * the window is not redrawn and no other event method is called.
     */
    public void act(){

    }

    /**
     * Is called when the window of this app gets the focus. Override this method in your subclass.
     */
    public void onFocusGained(){

    }

    /**
     * Is called when the window of this app loses the focus. Override this method in your subclass.
     */
    public void onFocusLost(){

    }

     /**
     * Pauses the program for the specified number of milliseconds.
     *
     * @param pMilliseconds The duration of the pause in milliseconds
     */
    public void delay(int pMilliseconds){
        try {
            Thread.sleep(pMilliseconds);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }

}
