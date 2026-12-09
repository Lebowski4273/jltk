package jltk.sasio;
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
import jltk.Window;

/**
 * A button, which is asked in a loop, whether it was clicked (polling, like in the library
 * "Shapes and Sprites"):
 * <pre>
 * Button start = new Button(10, 10, 100, 30, "Start", java.awt.Color.LIGHT_GRAY);
 * while(true){
 *     if(start.clicked()){
 *         ...
 *     }
 *     window.delay(10);
 * }
 * </pre>
 * <p>If you prefer event methods, use jltk.gui.Button instead.</p>
 * <p>The behaviour corresponds to the class sasio.Button of the library "Shapes and Sprites" (SaS).
 * The button is a JavaFX button.</p>
 *
 * @author M. Schulte
 * @version 08.12.2026
 */
public class Button
{
    private jltk.gui.Button button;
    private volatile boolean wasClicked = false;

    /**
     * Creates a button on the default window (see Window.getDefaultWindow()).
     *
     * @param pX The x-coordinate of the upper left corner
     * @param pY The y-coordinate of the upper left corner
     * @param pWidth The width
     * @param pHeight The height
     * @param pText The text of the button
     * @param pColor The color of the button
     */
    public Button(int pX, int pY, int pWidth, int pHeight, String pText, java.awt.Color pColor)
    {
        this(Window.getDefaultWindow(), pX, pY, pWidth, pHeight, pText, pColor);
    }

    /**
     * Creates a button on the specified window.
     *
     * @param pWindow The window for this button
     * @param pX The x-coordinate of the upper left corner
     * @param pY The y-coordinate of the upper left corner
     * @param pWidth The width
     * @param pHeight The height
     * @param pText The text of the button
     * @param pColor The color of the button
     */
    public Button(Window pWindow, int pX, int pY, int pWidth, int pHeight, String pText, java.awt.Color pColor)
    {
        this.button = new jltk.gui.Button(pWindow, pX, pY, pWidth, pHeight, pText);
        if(pColor != null){
            this.button.setColor(javafx.scene.paint.Color.rgb(pColor.getRed(), pColor.getGreen(), pColor.getBlue(), pColor.getAlpha() / 255.0));
        }
        this.button.fxNode.addEventHandler(javafx.event.ActionEvent.ACTION, event -> this.wasClicked = true);
    }

    /**
     * Returns true, if the button was clicked since the last call of this method.
     *
     * @return true, if the button was clicked
     */
    public boolean clicked()
    {
        boolean result = this.wasClicked;
        this.wasClicked = false;
        return result;
    }

    /**
     * Hides (true) or shows (false) the button.
     *
     * @param pHidden true to hide the button
     */
    public void setHidden(boolean pHidden)
    {
        if(pHidden){
            this.button.hide();
        }else{
            this.button.show();
        }
    }

    /**
     * Returns true, if the button is hidden.
     *
     * @return true, if the button is hidden
     */
    public boolean getHidden()
    {
        return !this.button.isVisible();
    }

    /**
     * Activates (true) or deactivates (false) the button. A deactivated button is grey and
     * cannot be clicked.
     *
     * @param pActivated true to activate the button
     */
    public void setActivated(boolean pActivated)
    {
        if(pActivated){
            this.button.activate();
        }else{
            this.button.deactivate();
        }
    }

    /**
     * Returns true, if the button is activated.
     *
     * @return true, if the button is activated
     */
    public boolean getActivated()
    {
        return this.button.isActive();
    }

    /**
     * Returns the text of the button.
     *
     * @return The text of the button
     */
    public String getButtonText()
    {
        return this.button.getText();
    }
}
