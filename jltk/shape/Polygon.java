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
import java.awt.geom.Path2D;
import java.util.ArrayList;

/**
 * An object of the class Polygon is a filled polygon on a jltk window. It starts with one point
 * (pX|pY) and is invisible until more points are added with add(double, double). The coordinates
 * of the added points are relative to the first point. A polygon with two points is a line.
 * The color is black, if no color or texture is given.
 * <p>Example (a triangle):</p>
 * <pre>
 * Polygon triangle = new Polygon(100, 100, java.awt.Color.GREEN);
 * triangle.add(60, 0);     // point (160|100)
 * triangle.add(30, -50);   // point (130|50)
 * </pre>
 * <p>The behaviour corresponds to the class Polygon of the library "Shapes and Sprites" (SaS).</p>
 *
 * @author M. Schulte
 * @version 07.12.2026
 */
public class Polygon extends Shapes
{
    private double startX, startY;
    private ArrayList<double[]> points;   // relative to the first point

    /**
     * Creates a black polygon with the first point (pX|pY) on the default window
     * (the window of the app or the last created window).
     *
     * @param pX The x-coordinate of the first point
     * @param pY The y-coordinate of the first point
     */
    public Polygon(double pX, double pY)
    {
        this(Window.getDefaultWindow(), pX, pY);
    }

    /**
     * Creates a polygon with the first point (pX|pY) and the color pColor (java.awt.Color, like in SaS)
     * on the default window (the window of the app or the last created window).
     *
     * @param pX The x-coordinate of the first point
     * @param pY The y-coordinate of the first point
     * @param pColor The color, e.g. java.awt.Color.RED
     */
    public Polygon(double pX, double pY, java.awt.Color pColor)
    {
        this(Window.getDefaultWindow(), pX, pY, pColor);
    }

    /**
     * Creates a polygon with the first point (pX|pY) and the color pColor (javafx.scene.paint.Color)
     * on the default window (the window of the app or the last created window).
     *
     * @param pX The x-coordinate of the first point
     * @param pY The y-coordinate of the first point
     * @param pColor The color, e.g. javafx.scene.paint.Color.RED
     */
    public Polygon(double pX, double pY, javafx.scene.paint.Color pColor)
    {
        this(Window.getDefaultWindow(), pX, pY, pColor);
    }

    /**
     * Creates a polygon with the first point (pX|pY) filled with the image of the file pTexture (texture)
     * on the default window (the window of the app or the last created window). If the file cannot be
     * loaded, the polygon is blue.
     *
     * @param pX The x-coordinate of the first point
     * @param pY The y-coordinate of the first point
     * @param pTexture The file name of the texture image
     */
    public Polygon(double pX, double pY, String pTexture)
    {
        this(Window.getDefaultWindow(), pX, pY, pTexture);
    }

    /**
     * Creates a black polygon with the first point (pX|pY) on the window pWindow.
     *
     * @param pWindow The window for this polygon
     * @param pX The x-coordinate of the first point
     * @param pY The y-coordinate of the first point
     */
    public Polygon(Window pWindow, double pX, double pY)
    {
        this(pWindow, pX, pY, java.awt.Color.BLACK);
    }

    /**
     * Creates a polygon with the first point (pX|pY) and the color pColor (java.awt.Color)
     * on the window pWindow.
     *
     * @param pWindow The window for this polygon
     * @param pX The x-coordinate of the first point
     * @param pY The y-coordinate of the first point
     * @param pColor The color, e.g. java.awt.Color.RED
     */
    public Polygon(Window pWindow, double pX, double pY, java.awt.Color pColor)
    {
        super(pWindow, pColor);
        this.init(pX, pY);
    }

    /**
     * Creates a polygon with the first point (pX|pY) and the color pColor (javafx.scene.paint.Color)
     * on the window pWindow.
     *
     * @param pWindow The window for this polygon
     * @param pX The x-coordinate of the first point
     * @param pY The y-coordinate of the first point
     * @param pColor The color, e.g. javafx.scene.paint.Color.RED
     */
    public Polygon(Window pWindow, double pX, double pY, javafx.scene.paint.Color pColor)
    {
        super(pWindow, toAwtColor(pColor));
        this.init(pX, pY);
    }

    /**
     * Creates a polygon with the first point (pX|pY) filled with the image of the file pTexture (texture)
     * on the window pWindow. If the file cannot be loaded, the polygon is blue.
     *
     * @param pWindow The window for this polygon
     * @param pX The x-coordinate of the first point
     * @param pY The y-coordinate of the first point
     * @param pTexture The file name of the texture image
     */
    public Polygon(Window pWindow, double pX, double pY, String pTexture)
    {
        super(pWindow, null);
        this.initTexture(pTexture);
        this.init(pX, pY);
    }

    /**
     * Initializes the first point. (For internal use)
     */
    private void init(double pX, double pY)
    {
        this.startX = pX;
        this.startY = pY;
        this.points = new ArrayList<double[]>();
        this.baseShape = this.buildPath();
        this.finishInit(toFxPath(this.baseShape));
    }

    /**
     * Adds a new point to the polygon. The coordinates are relative to the first point, e.g.
     * add(10, 0) adds a point 10 pixels to the right of the first point.
     *
     * @param pX The horizontal distance to the first point
     * @param pY The vertical distance to the first point
     */
    public void add(double pX, double pY)
    {
        synchronized(LOCK){
            this.points.add(new double[]{pX, pY});
            this.baseShape = this.buildPath();
            // the center is the center of the new bounding box
            java.awt.geom.Rectangle2D bounds = this.baseShape.getBounds2D();
            this.initialCenter = new java.awt.geom.Point2D.Double(bounds.getCenterX(), bounds.getCenterY());
            this.transform.transform(this.initialCenter, this.center);
        }
        java.awt.Shape shape = this.baseShape;
        jltk.util.FxThread.run(() -> setPathElements((javafx.scene.shape.Path) this.fxNode, shape));
        this.requestUpdate();
    }

    /**
     * Creates the outline from the points. (For internal use)
     */
    private Path2D.Double buildPath()
    {
        Path2D.Double path = new Path2D.Double();
        path.moveTo(this.startX, this.startY);
        for(double[] p : this.points){
            path.lineTo(this.startX + p[0], this.startY + p[1]);
        }
        if(!this.points.isEmpty()){
            path.closePath();
        }
        return path;
    }

    /**
     * Returns a copy of this polygon. The copy is shown at the same position and can be changed independently.
     *
     * @return The copy
     */
    public Polygon clone()
    {
        Polygon copy = new Polygon(this.window, this.startX, this.startY, this.getColor());
        synchronized(LOCK){
            for(double[] p : this.points){
                copy.points.add(new double[]{p[0], p[1]});
            }
            copy.baseShape = copy.buildPath();
        }
        java.awt.Shape shape = copy.baseShape;
        jltk.util.FxThread.run(() -> setPathElements((javafx.scene.shape.Path) copy.fxNode, shape));
        this.copyStateTo(copy);
        return copy;
    }
}
