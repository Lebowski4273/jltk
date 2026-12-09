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
 * A text field for one line, which is asked in a loop, whether something happened (polling,
 * like in the library "Shapes and Sprites"):
 * <pre>
 * Textfield name = new Textfield(10, 10, 200, 30, "", window);
 * while(!name.enterPressed()){
 *     window.delay(10);
 * }
 * String text = name.getText();
 * </pre>
 * <p>If you prefer event methods, use jltk.gui.TextField instead.</p>
 * <p>The behaviour corresponds to the class sasio.Textfield of the library "Shapes and Sprites" (SaS).
 * Instead of a View, the constructor gets a jltk.Window. The text field is a JavaFX text field.</p>
 *
 * @author M. Schulte
 * @version 08.12.2026
 */
public class Textfield
{
    private jltk.gui.TextField textField;
    private volatile boolean wasClicked = false;
    private volatile boolean wasEnterPressed = false;

    /**
     * Creates a text field on the default window (see Window.getDefaultWindow()).
     *
     * @param pX The x-coordinate of the upper left corner
     * @param pY The y-coordinate of the upper left corner
     * @param pWidth The width
     * @param pHeight The height
     * @param pText The text shown at the beginning
     */
    public Textfield(int pX, int pY, int pWidth, int pHeight, String pText)
    {
        this(pX, pY, pWidth, pHeight, pText, Window.getDefaultWindow());
    }

    /**
     * Creates a text field on the specified window.
     *
     * @param pX The x-coordinate of the upper left corner
     * @param pY The y-coordinate of the upper left corner
     * @param pWidth The width
     * @param pHeight The height
     * @param pText The text shown at the beginning
     * @param pWindow The window for this text field (in SaS: the View)
     */
    public Textfield(int pX, int pY, int pWidth, int pHeight, String pText, Window pWindow)
    {
        this.textField = new jltk.gui.TextField(pWindow, pX, pY, pWidth, pHeight, pText == null ? "" : pText);
        this.textField.fxNode.addEventHandler(javafx.event.ActionEvent.ACTION, event -> this.wasEnterPressed = true);
        this.textField.fxNode.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_CLICKED, event -> this.wasClicked = true);
    }

    /**
     * Returns the text of the text field.
     *
     * @return The text
     */
    public String getText()
    {
        return this.textField.getContentAsString();
    }

    /**
     * Deletes the text of the text field.
     */
    public void deleteText()
    {
        this.textField.clear();
    }

    /**
     * Returns true, if the text field was clicked since the last call of this method.
     *
     * @return true, if the text field was clicked
     */
    public boolean clicked()
    {
        boolean result = this.wasClicked;
        this.wasClicked = false;
        return result;
    }

    /**
     * Returns true, if the user pressed enter in the text field since the last call of this method.
     *
     * @return true, if enter was pressed
     */
    public boolean enterPressed()
    {
        boolean result = this.wasEnterPressed;
        this.wasEnterPressed = false;
        return result;
    }

    /**
     * Activates (true) or deactivates (false) the text field. A deactivated text field is grey
     * and the user cannot type.
     *
     * @param pActivated true to activate the text field
     */
    public void setActivated(boolean pActivated)
    {
        if(pActivated){
            this.textField.activate();
        }else{
            this.textField.deactivate();
        }
    }

    /**
     * Returns true, if the text field is activated.
     *
     * @return true, if the text field is activated
     */
    public boolean getActivated()
    {
        return this.textField.isActive();
    }

    /**
     * Hides (true) or shows (false) the text field.
     *
     * @param pHidden true to hide the text field
     */
    public void setHidden(boolean pHidden)
    {
        if(pHidden){
            this.textField.hide();
        }else{
            this.textField.show();
        }
    }

    /**
     * Returns true, if the text field is hidden. (Not part of SaS.)
     *
     * @return true, if the text field is hidden
     */
    public boolean getHidden()
    {
        return !this.textField.isVisible();
    }
}
