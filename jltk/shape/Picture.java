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
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;

/**
 * An object of the class Picture shows an image (png, jpg or gif) on a jltk window. The position
 * (pX|pY) is the upper left corner. The image can be moved, turned, scaled and flipped like every
 * other shape.
 * <p>
 * For intersects and contains only the non-transparent pixels of the image count. So a round ball
 * in a png file with transparent background really behaves like a circle.
 * </p>
 * <p>
 * If the image cannot be loaded, a message is printed and a red rectangle of size 100 x 30 is shown
 * instead (like in SaS).
 * </p>
 * <p>Example:</p>
 * <pre>
 * Picture rocket = new Picture(100, 300, "images/rocket.png");
 * rocket.turnTo(0);   // look up
 * rocket.move(5);     // fly up
 * </pre>
 * <p>The behaviour corresponds to the class Picture of the library "Shapes and Sprites" (SaS).</p>
 *
 * @author M. Schulte
 * @version 07.12.2026
 */
public class Picture extends Shapes
{
    private javafx.scene.image.Image image;
    private String file;
    private double x, y, width, height;   // position and size without transformation

    /**
     * Creates a picture in original size with the image of the file pFile on the default window
     * (the window of the app or the last created window).
     *
     * @param pX The x-coordinate of the upper left corner
     * @param pY The y-coordinate of the upper left corner
     * @param pFile The file name of the image (png, jpg, gif)
     */
    public Picture(double pX, double pY, String pFile)
    {
        this(Window.getDefaultWindow(), pX, pY, pFile);
    }

    /**
     * Creates a picture of the size pWidth x pHeight with the image of the file pFile on the default
     * window (the window of the app or the last created window).
     *
     * @param pX The x-coordinate of the upper left corner
     * @param pY The y-coordinate of the upper left corner
     * @param pWidth The width of the picture
     * @param pHeight The height of the picture
     * @param pFile The file name of the image (png, jpg, gif)
     */
    public Picture(double pX, double pY, double pWidth, double pHeight, String pFile)
    {
        this(Window.getDefaultWindow(), pX, pY, pWidth, pHeight, pFile);
    }

    /**
     * Creates a picture in original size with the image of the file pFile on the window pWindow.
     *
     * @param pWindow The window for this picture
     * @param pX The x-coordinate of the upper left corner
     * @param pY The y-coordinate of the upper left corner
     * @param pFile The file name of the image (png, jpg, gif)
     */
    public Picture(Window pWindow, double pX, double pY, String pFile)
    {
        this(pWindow, pX, pY, -1, -1, pFile);
    }

    /**
     * Creates a picture of the size pWidth x pHeight with the image of the file pFile on the window pWindow.
     *
     * @param pWindow The window for this picture
     * @param pX The x-coordinate of the upper left corner
     * @param pY The y-coordinate of the upper left corner
     * @param pWidth The width of the picture
     * @param pHeight The height of the picture
     * @param pFile The file name of the image (png, jpg, gif)
     */
    public Picture(Window pWindow, double pX, double pY, double pWidth, double pHeight, String pFile)
    {
        super(pWindow, java.awt.Color.RED);
        this.file = pFile;
        this.image = loadImage(pFile);
        double width, height;
        if(this.image == null){
            // placeholder like in SaS
            width = 100;
            height = 30;
        }else if(pWidth < 0 || pHeight < 0){
            width = this.image.getWidth();
            height = this.image.getHeight();
        }else{
            width = pWidth;
            height = pHeight;
        }
        this.x = pX;
        this.y = pY;
        this.width = width;
        this.height = height;
        this.baseShape = this.buildOutline(pX, pY, width, height);
        if(this.image == null){
            this.finishInit(toFxPath(new Rectangle2D.Double(pX, pY, width, height)));
        }else{
            javafx.scene.image.ImageView view = new javafx.scene.image.ImageView(this.image);
            view.setX(pX);
            view.setY(pY);
            view.setFitWidth(width);
            view.setFitHeight(height);
            this.finishInit(view);
        }
    }

    /**
     * Creates the outline used for intersects and contains: the non-transparent pixels of the image,
     * scaled to the given size. If the image has no transparent pixels, it is the rectangle.
     * (For internal use)
     */
    private java.awt.Shape buildOutline(double pX, double pY, double pWidth, double pHeight)
    {
        Rectangle2D.Double rectangle = new Rectangle2D.Double(pX, pY, pWidth, pHeight);
        if(this.image == null || this.image.getPixelReader() == null){
            return rectangle;
        }
        javafx.scene.image.PixelReader reader = this.image.getPixelReader();
        int w = (int) this.image.getWidth();
        int h = (int) this.image.getHeight();
        double sx = pWidth / w;
        double sy = pHeight / h;
        // All rows of non-transparent pixels are collected in one path; the area is built once at the end.
        java.awt.geom.Path2D.Double path = new java.awt.geom.Path2D.Double(java.awt.geom.Path2D.WIND_NON_ZERO);
        boolean transparentPixel = false;
        for(int row = 0; row < h; row++){
            int col = 0;
            while(col < w){
                // skip transparent pixels
                while(col < w && (reader.getArgb(col, row) >>> 24) == 0){
                    col++;
                    transparentPixel = true;
                }
                int start = col;
                while(col < w && (reader.getArgb(col, row) >>> 24) != 0){
                    col++;
                }
                if(col > start){
                    path.append(new Rectangle2D.Double(pX + start * sx, pY + row * sy, (col - start) * sx, sy), false);
                }
            }
        }
        if(!transparentPixel){
            return rectangle;
        }
        Area area = new Area(path);
        if(area.isEmpty()){
            return rectangle;
        }
        return area;
    }

    /**
     * Keeps the red color of the placeholder. (For internal use)
     */
    protected void updateAppearance(java.awt.Color pColor, java.awt.geom.AffineTransform pTransform)
    {
        if(this.fxNode instanceof javafx.scene.shape.Path){
            super.updateAppearance(java.awt.Color.RED, pTransform);
        }
    }

    /**
     * Returns a copy of this picture. The copy is shown at the same position and can be changed independently.
     *
     * @return The copy
     */
    public Picture clone()
    {
        Picture copy = new Picture(this.window, this.x, this.y, this.width, this.height, this.file);
        this.copyStateTo(copy);
        return copy;
    }
}
