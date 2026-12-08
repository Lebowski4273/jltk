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

import jltk.Window;

/**
 * An object of the class Ellipse is a filled ellipse on a jltk window. The position (pX|pY) is the
 * upper left corner of the surrounding rectangle. The color is black, if no color or texture is given.
 * <p>Example:</p>
 * <pre>
 * Ellipse egg = new Ellipse(100, 100, 40, 60);
 * egg.setColor("yellow");          // a String in the constructor would be a texture file!
 * </pre>
 * <p>The behaviour corresponds to the class Ellipse of the library "Shapes and Sprites" (SaS).</p>
 *
 * @author M. Schulte
 * @version 07.12.2026
 */
public class Ellipse extends Shapes
{
    /**
     * Creates a black ellipse on the default window (the window of the app or the last created window).
     *
     * @param pX The x-coordinate of the upper left corner of the surrounding rectangle
     * @param pY The y-coordinate of the upper left corner of the surrounding rectangle
     * @param pWidth The width
     * @param pHeight The height
     */
    public Ellipse(double pX, double pY, double pWidth, double pHeight)
    {
        this(Window.getDefaultWindow(), pX, pY, pWidth, pHeight);
    }

    /**
     * Creates an ellipse with the color pColor (java.awt.Color, like in SaS) on the default window (the window of the app or the last created window).
     *
     * @param pX The x-coordinate of the upper left corner of the surrounding rectangle
     * @param pY The y-coordinate of the upper left corner of the surrounding rectangle
     * @param pWidth The width
     * @param pHeight The height
     * @param pColor The color, e.g. java.awt.Color.RED
     */
    public Ellipse(double pX, double pY, double pWidth, double pHeight, java.awt.Color pColor)
    {
        this(Window.getDefaultWindow(), pX, pY, pWidth, pHeight, pColor);
    }

    /**
     * Creates an ellipse with the color pColor (javafx.scene.paint.Color) on the default window (the window of the app or the last created window).
     *
     * @param pX The x-coordinate of the upper left corner of the surrounding rectangle
     * @param pY The y-coordinate of the upper left corner of the surrounding rectangle
     * @param pWidth The width
     * @param pHeight The height
     * @param pColor The color, e.g. javafx.scene.paint.Color.RED
     */
    public Ellipse(double pX, double pY, double pWidth, double pHeight, javafx.scene.paint.Color pColor)
    {
        this(Window.getDefaultWindow(), pX, pY, pWidth, pHeight, pColor);
    }

    /**
     * Creates an ellipse filled with the image of the file pTexture (texture) on the default window (the window of the app or the last created window). If the file cannot be loaded, the ellipse is blue.
     *
     * @param pX The x-coordinate of the upper left corner of the surrounding rectangle
     * @param pY The y-coordinate of the upper left corner of the surrounding rectangle
     * @param pWidth The width
     * @param pHeight The height
     * @param pTexture The file name of the texture image
     */
    public Ellipse(double pX, double pY, double pWidth, double pHeight, String pTexture)
    {
        this(Window.getDefaultWindow(), pX, pY, pWidth, pHeight, pTexture);
    }

    /**
     * Creates a black ellipse on the window pWindow.
     *
     * @param pWindow The window for this ellipse
     * @param pX The x-coordinate of the upper left corner of the surrounding rectangle
     * @param pY The y-coordinate of the upper left corner of the surrounding rectangle
     * @param pWidth The width
     * @param pHeight The height
     */
    public Ellipse(Window pWindow, double pX, double pY, double pWidth, double pHeight)
    {
        super(pWindow, java.awt.Color.BLACK);
        this.baseShape = new java.awt.geom.Ellipse2D.Double(pX, pY, pWidth, pHeight);
        this.finishInit(toFxPath(this.baseShape));
    }

    /**
     * Creates an ellipse with the color pColor (java.awt.Color, like in SaS) on the window pWindow.
     *
     * @param pWindow The window for this ellipse
     * @param pX The x-coordinate of the upper left corner of the surrounding rectangle
     * @param pY The y-coordinate of the upper left corner of the surrounding rectangle
     * @param pWidth The width
     * @param pHeight The height
     * @param pColor The color, e.g. java.awt.Color.RED
     */
    public Ellipse(Window pWindow, double pX, double pY, double pWidth, double pHeight, java.awt.Color pColor)
    {
        super(pWindow, pColor);
        this.baseShape = new java.awt.geom.Ellipse2D.Double(pX, pY, pWidth, pHeight);
        this.finishInit(toFxPath(this.baseShape));
    }

    /**
     * Creates an ellipse with the color pColor (javafx.scene.paint.Color) on the window pWindow.
     *
     * @param pWindow The window for this ellipse
     * @param pX The x-coordinate of the upper left corner of the surrounding rectangle
     * @param pY The y-coordinate of the upper left corner of the surrounding rectangle
     * @param pWidth The width
     * @param pHeight The height
     * @param pColor The color, e.g. javafx.scene.paint.Color.RED
     */
    public Ellipse(Window pWindow, double pX, double pY, double pWidth, double pHeight, javafx.scene.paint.Color pColor)
    {
        super(pWindow, toAwtColor(pColor));
        this.baseShape = new java.awt.geom.Ellipse2D.Double(pX, pY, pWidth, pHeight);
        this.finishInit(toFxPath(this.baseShape));
    }

    /**
     * Creates an ellipse filled with the image of the file pTexture (texture) on the window pWindow. If the file cannot be loaded, the ellipse is blue.
     *
     * @param pWindow The window for this ellipse
     * @param pX The x-coordinate of the upper left corner of the surrounding rectangle
     * @param pY The y-coordinate of the upper left corner of the surrounding rectangle
     * @param pWidth The width
     * @param pHeight The height
     * @param pTexture The file name of the texture image
     */
    public Ellipse(Window pWindow, double pX, double pY, double pWidth, double pHeight, String pTexture)
    {
        super(pWindow, null);
        this.initTexture(pTexture);
        this.baseShape = new java.awt.geom.Ellipse2D.Double(pX, pY, pWidth, pHeight);
        this.finishInit(toFxPath(this.baseShape));
    }

    /**
     * Returns a copy of this ellipse. The copy is shown at the same position and can be changed independently.
     *
     * @return The copy
     */
    public Ellipse clone()
    {
        Ellipse copy = new Ellipse(this.window, this.baseShape.getBounds2D().getX(), this.baseShape.getBounds2D().getY(), this.baseShape.getBounds2D().getWidth(), this.baseShape.getBounds2D().getHeight());
        this.copyStateTo(copy);
        return copy;
    }
}
