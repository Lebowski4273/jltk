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
import jltk.shape.Rectangle;
import jltk.shape.Sprite;
import jltk.shape.Text;

/**
 * A label: a colored rectangle with a text. The font size fits to the height of the label and
 * becomes smaller, if the text is too long. A label is a sprite, so it can be moved like every
 * other shape.
 * <pre>
 * Label points = new Label(10, 10, 150, 30, "Punkte: 0", java.awt.Color.WHITE);
 * points.setLabelText("Punkte: 5");
 * </pre>
 * <p>The behaviour corresponds to the class sasio.Label of the library "Shapes and Sprites" (SaS).</p>
 *
 * @author M. Schulte
 * @version 08.12.2026
 */
public class Label extends Sprite
{
    private Rectangle field;
    private Text output;
    private boolean right;
    private boolean mono;
    private int width;
    private int height;

    /**
     * Creates a label with left-aligned text on the default window.
     *
     * @param pX The x-coordinate of the upper left corner
     * @param pY The y-coordinate of the upper left corner
     * @param pWidth The width
     * @param pHeight The height
     * @param pText The text
     * @param pColor The color of the rectangle
     */
    public Label(int pX, int pY, int pWidth, int pHeight, String pText, java.awt.Color pColor)
    {
        this(Window.getDefaultWindow(), pX, pY, pWidth, pHeight, pText, pColor, false, false);
    }

    /**
     * Creates a label on the default window.
     *
     * @param pX The x-coordinate of the upper left corner
     * @param pY The y-coordinate of the upper left corner
     * @param pWidth The width
     * @param pHeight The height
     * @param pText The text
     * @param pColor The color of the rectangle
     * @param pRight true: the text is right-aligned (e.g. for numbers), false: left-aligned
     * @param pMono true: a font in which every character has the same width
     */
    public Label(int pX, int pY, int pWidth, int pHeight, String pText, java.awt.Color pColor, boolean pRight, boolean pMono)
    {
        this(Window.getDefaultWindow(), pX, pY, pWidth, pHeight, pText, pColor, pRight, pMono);
    }

    /**
     * Creates a label on the specified window.
     *
     * @param pWindow The window for this label
     * @param pX The x-coordinate of the upper left corner
     * @param pY The y-coordinate of the upper left corner
     * @param pWidth The width
     * @param pHeight The height
     * @param pText The text
     * @param pColor The color of the rectangle
     * @param pRight true: the text is right-aligned (e.g. for numbers), false: left-aligned
     * @param pMono true: a font in which every character has the same width
     */
    public Label(Window pWindow, int pX, int pY, int pWidth, int pHeight, String pText, java.awt.Color pColor, boolean pRight, boolean pMono)
    {
        super(pWindow);
        this.width = pWidth;
        this.height = pHeight;
        this.right = pRight;
        this.mono = pMono;
        this.field = new Rectangle(pWindow, pX, pY, pWidth, pHeight, pColor);
        this.add(this.field);
        this.output = new Text(pWindow, pX + 2, pY, pText == null ? "" : pText);
        this.add(this.output);
        this.fitText();
    }

    /**
     * Changes the text of the label.
     *
     * @param pText The new text
     */
    public void setLabelText(String pText)
    {
        this.output.setText(pText == null ? "" : pText);
        this.fitText();
    }

    /**
     * Returns the text of the label.
     *
     * @return The text
     */
    public String getLabelText()
    {
        return this.output.getText();
    }

    /**
     * Chooses the font size (85 % of the height, smaller if the text is too long) and aligns
     * the text. (For internal use)
     */
    private void fitText()
    {
        int size = (int) (this.height * 0.85);
        this.setFontSize(size);
        while(size > 1 && this.output.getShapeWidth() > this.width - 4){
            size--;
            this.setFontSize(size);
        }
        double left = this.field.getShapeX();
        double top = this.field.getShapeY();
        if(this.right){
            this.output.moveTo(left + this.width - this.output.getShapeWidth(), top);
        }else{
            this.output.moveTo(left + 2, top);
        }
    }

    /**
     * Sets the font of the text. (For internal use)
     */
    private void setFontSize(int pSize)
    {
        if(this.mono){
            this.output.setFontMonospaced(false, pSize);
        }else{
            this.output.setFontSansSerif(false, pSize);
        }
    }
}
