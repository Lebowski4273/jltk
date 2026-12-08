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
 * An object of the class Circle is a filled circle on a jltk window. The position (pX|pY) is the
 * upper left corner of the surrounding square, not the center. The color is black, if no color
 * or texture is given.
 * <p>Example:</p>
 * <pre>
 * Circle ball = new Circle(100, 100, 20, java.awt.Color.RED); // center at (120|120)
 * ball.move(50);                                              // moves to the right
 * </pre>
 * <p>The behaviour corresponds to the class Circle of the library "Shapes and Sprites" (SaS).</p>
 *
 * @author M. Schulte
 * @version 07.12.2026
 */
public class Circle extends Shapes
{
    /**
     * Creates a black circle on the default window (the window of the app or the last created window).
     *
     * @param pX The x-coordinate of the upper left corner of the surrounding square
     * @param pY The y-coordinate of the upper left corner of the surrounding square
     * @param pRadius The radius
     */
    public Circle(double pX, double pY, double pRadius)
    {
        this(Window.getDefaultWindow(), pX, pY, pRadius);
    }

    /**
     * Creates a circle with the color pColor (java.awt.Color, like in SaS) on the default window (the window of the app or the last created window).
     *
     * @param pX The x-coordinate of the upper left corner of the surrounding square
     * @param pY The y-coordinate of the upper left corner of the surrounding square
     * @param pRadius The radius
     * @param pColor The color, e.g. java.awt.Color.RED
     */
    public Circle(double pX, double pY, double pRadius, java.awt.Color pColor)
    {
        this(Window.getDefaultWindow(), pX, pY, pRadius, pColor);
    }

    /**
     * Creates a circle with the color pColor (javafx.scene.paint.Color) on the default window (the window of the app or the last created window).
     *
     * @param pX The x-coordinate of the upper left corner of the surrounding square
     * @param pY The y-coordinate of the upper left corner of the surrounding square
     * @param pRadius The radius
     * @param pColor The color, e.g. javafx.scene.paint.Color.RED
     */
    public Circle(double pX, double pY, double pRadius, javafx.scene.paint.Color pColor)
    {
        this(Window.getDefaultWindow(), pX, pY, pRadius, pColor);
    }

    /**
     * Creates a circle filled with the image of the file pTexture (texture) on the default window (the window of the app or the last created window). If the file cannot be loaded, the circle is blue.
     *
     * @param pX The x-coordinate of the upper left corner of the surrounding square
     * @param pY The y-coordinate of the upper left corner of the surrounding square
     * @param pRadius The radius
     * @param pTexture The file name of the texture image
     */
    public Circle(double pX, double pY, double pRadius, String pTexture)
    {
        this(Window.getDefaultWindow(), pX, pY, pRadius, pTexture);
    }

    /**
     * Creates a black circle on the window pWindow.
     *
     * @param pWindow The window for this circle
     * @param pX The x-coordinate of the upper left corner of the surrounding square
     * @param pY The y-coordinate of the upper left corner of the surrounding square
     * @param pRadius The radius
     */
    public Circle(Window pWindow, double pX, double pY, double pRadius)
    {
        super(pWindow, java.awt.Color.BLACK);
        this.baseShape = new java.awt.geom.Ellipse2D.Double(pX, pY, 2 * pRadius, 2 * pRadius);
        this.finishInit(toFxPath(this.baseShape));
    }

    /**
     * Creates a circle with the color pColor (java.awt.Color, like in SaS) on the window pWindow.
     *
     * @param pWindow The window for this circle
     * @param pX The x-coordinate of the upper left corner of the surrounding square
     * @param pY The y-coordinate of the upper left corner of the surrounding square
     * @param pRadius The radius
     * @param pColor The color, e.g. java.awt.Color.RED
     */
    public Circle(Window pWindow, double pX, double pY, double pRadius, java.awt.Color pColor)
    {
        super(pWindow, pColor);
        this.baseShape = new java.awt.geom.Ellipse2D.Double(pX, pY, 2 * pRadius, 2 * pRadius);
        this.finishInit(toFxPath(this.baseShape));
    }

    /**
     * Creates a circle with the color pColor (javafx.scene.paint.Color) on the window pWindow.
     *
     * @param pWindow The window for this circle
     * @param pX The x-coordinate of the upper left corner of the surrounding square
     * @param pY The y-coordinate of the upper left corner of the surrounding square
     * @param pRadius The radius
     * @param pColor The color, e.g. javafx.scene.paint.Color.RED
     */
    public Circle(Window pWindow, double pX, double pY, double pRadius, javafx.scene.paint.Color pColor)
    {
        super(pWindow, toAwtColor(pColor));
        this.baseShape = new java.awt.geom.Ellipse2D.Double(pX, pY, 2 * pRadius, 2 * pRadius);
        this.finishInit(toFxPath(this.baseShape));
    }

    /**
     * Creates a circle filled with the image of the file pTexture (texture) on the window pWindow. If the file cannot be loaded, the circle is blue.
     *
     * @param pWindow The window for this circle
     * @param pX The x-coordinate of the upper left corner of the surrounding square
     * @param pY The y-coordinate of the upper left corner of the surrounding square
     * @param pRadius The radius
     * @param pTexture The file name of the texture image
     */
    public Circle(Window pWindow, double pX, double pY, double pRadius, String pTexture)
    {
        super(pWindow, null);
        this.initTexture(pTexture);
        this.baseShape = new java.awt.geom.Ellipse2D.Double(pX, pY, 2 * pRadius, 2 * pRadius);
        this.finishInit(toFxPath(this.baseShape));
    }

    /**
     * Returns a copy of this circle. The copy is shown at the same position and can be changed independently.
     *
     * @return The copy
     */
    public Circle clone()
    {
        Circle copy = new Circle(this.window, this.baseShape.getBounds2D().getX(), this.baseShape.getBounds2D().getY(), this.baseShape.getBounds2D().getWidth() / 2);
        this.copyStateTo(copy);
        return copy;
    }
}
