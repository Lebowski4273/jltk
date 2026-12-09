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
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;

/**
 * A Sprite combines several shapes to one object. All methods (move, turn, scale, flip, setHidden,
 * setColor, ...) affect all parts together. The sprite itself has no own appearance: its position and
 * size are those of the smallest rectangle containing all parts. For intersects and contains the
 * visible parts count.
 * <p>
 * A sprite can also contain other sprites. A shape can only belong to one sprite at a time.
 * </p>
 * <p>Example (a simple car):</p>
 * <pre>
 * Sprite car = new Sprite(new Rectangle(100, 100, 80, 30, java.awt.Color.RED));
 * car.add(new Circle(110, 120, 10));
 * car.add(new Circle(150, 120, 10));
 * car.move(20);   // the whole car moves to the right
 * </pre>
 * <p>The behaviour corresponds to the class Sprite of the library "Shapes and Sprites" (SaS).
 * Different from SaS, setColor and setTransparency change all parts.</p>
 *
 * @author M. Schulte
 * @version 08.12.2026
 */
public class Sprite extends Shapes
{
    private ArrayList<Shapes> parts;

    /**
     * Creates an empty sprite on the default window (the window of the app or the last created window).
     * Shapes can be added with add(Shapes).
     */
    public Sprite()
    {
        this(Window.getDefaultWindow());
    }

    /**
     * Creates a sprite which contains the shape pShape.
     *
     * @param pShape The first part of the sprite
     */
    public Sprite(Shapes pShape)
    {
        this(pShape != null ? pShape.window : Window.getDefaultWindow());
        this.add(pShape);
    }

    /**
     * Creates an empty sprite on the window pWindow. Shapes can be added with add(Shapes).
     *
     * @param pWindow The window for this sprite
     */
    public Sprite(Window pWindow)
    {
        super(pWindow, java.awt.Color.BLACK);
        this.parts = new ArrayList<Shapes>();
        this.baseShape = new Area();
        this.finishInit(null);
    }

    /**
     * Adds the shape pShape to this sprite. If pShape is null, this sprite itself, already part of
     * this sprite or a sprite containing this sprite, nothing happens. If pShape belongs to another
     * sprite, it is removed from there.
     *
     * @param pShape The shape to be added
     */
    public void add(Shapes pShape)
    {
        if(pShape == null || pShape == this || this.isPartOf(pShape)){
            return;
        }
        synchronized(LOCK){
            if(this.parts.contains(pShape)){
                return;
            }
            if(pShape.parent != null){
                pShape.parent.parts.remove(pShape);
            }
            this.parts.add(pShape);
            pShape.parent = this;
            // like in SaS: the center is the center of the new bounding box
            Rectangle2D bounds = this.getBounds();
            this.center = new Point2D.Double(bounds.getCenterX(), bounds.getCenterY());
            this.initialCenter = new Point2D.Double(bounds.getCenterX(), bounds.getCenterY());
        }
        pShape.requestUpdate();
        this.updateParts();
    }

    /**
     * Returns true, if this sprite is (directly or indirectly) part of pShape. (For internal use)
     */
    private boolean isPartOf(Shapes pShape)
    {
        synchronized(LOCK){
            for(Sprite s = this.parent; s != null; s = s.parent){
                if(s == pShape){
                    return true;
                }
            }
            return false;
        }
    }

    /**
     * Returns a copy of the list of parts. (For internal use)
     */
    private ArrayList<Shapes> getParts()
    {
        synchronized(LOCK){
            return new ArrayList<Shapes>(this.parts);
        }
    }

    /**
     * Returns all parts together. (For internal use)
     */
    protected java.awt.Shape getTransformedShape()
    {
        Area area = new Area();
        for(Shapes part : this.getParts()){
            area.add(new Area(part.getTransformedShape()));
        }
        return area;
    }

    /**
     * Returns the bounding box of all parts. Parts without area (e.g. lines) count as well.
     * (For internal use)
     */
    protected Rectangle2D getBounds()
    {
        Rectangle2D bounds = null;
        for(Shapes part : this.getParts()){
            Rectangle2D b = part.getBounds();
            if(bounds == null){
                bounds = (Rectangle2D) b.clone();
            }else{
                bounds.add(b);
            }
        }
        return bounds != null ? bounds : new Rectangle2D.Double(0, 0, 0, 0);
    }

    /**
     * Returns the area of all visible parts. (For internal use)
     */
    protected Area getArea()
    {
        Area area = new Area();
        for(Shapes part : this.getParts()){
            if(!part.getHidden()){
                area.add(part.getArea());
            }
        }
        return area;
    }

    /**
     * Applies the transformation to all parts. (For internal use)
     */
    protected void applyTransform(AffineTransform pTransform)
    {
        for(Shapes part : this.getParts()){
            part.applyTransform(pTransform);
        }
        synchronized(LOCK){
            pTransform.transform(this.center, this.center);
        }
    }

    /**
     * Rotates the sprite by pAngle degrees around its center. Positive angles turn clockwise.
     * The direction of the sprite and of all its parts changes by the same angle.
     *
     * @param pAngle The angle in degrees
     */
    public void turn(double pAngle)
    {
        super.turn(pAngle);
        this.turnPartDirections(pAngle);
    }

    /**
     * Changes the direction of all parts by pAngle. (For internal use)
     */
    private void turnPartDirections(double pAngle)
    {
        for(Shapes part : this.getParts()){
            part.setDirection(part.getDirection() + pAngle);
            if(part instanceof Sprite){
                ((Sprite) part).turnPartDirections(pAngle);
            }
        }
    }

    /**
     * Sets the color of all parts.
     *
     * @param pColor The new color
     */
    public void setColor(java.awt.Color pColor)
    {
        super.setColor(pColor);
        for(Shapes part : this.getParts()){
            part.setColor(pColor);
        }
    }

    /**
     * Sets the transparency of all parts: 1 means opaque, 0 means completely transparent.
     *
     * @param pAlpha The new transparency between 0 and 1
     */
    public void setTransparency(float pAlpha)
    {
        super.setTransparency(pAlpha);
        for(Shapes part : this.getParts()){
            part.setTransparency(pAlpha);
        }
    }

    /**
     * Hides (true) or shows (false) the whole sprite. The visibility of the single parts
     * (getHidden() of a part) does not change.
     *
     * @param pHidden true to hide, false to show the sprite
     */
    public void setHidden(boolean pHidden)
    {
        super.setHidden(pHidden);
        this.updateParts();
    }

    /**
     * Updates the appearance of all parts, e.g. after hiding the sprite. (For internal use)
     */
    private void updateParts()
    {
        for(Shapes part : this.getParts()){
            part.requestUpdate();
            if(part instanceof Sprite){
                ((Sprite) part).updateParts();
            }
        }
    }

    /**
     * Resets all parts to their initial position, size and direction.
     */
    public void reset()
    {
        for(Shapes part : this.getParts()){
            part.reset();
        }
        super.reset();
    }

    /**
     * Moves the sprite with all its parts in front of all other shapes and gui elements of the window.
     * The order of the parts does not change.
     */
    public void toFront()
    {
        for(Shapes part : this.getParts()){
            part.toFront();
        }
    }

    /**
     * Moves the sprite with all its parts behind all other shapes and gui elements of the window.
     * The order of the parts does not change.
     */
    public void toBack()
    {
        java.util.List<Shapes> parts = this.getParts();
        for(int i = parts.size() - 1; i >= 0; i--){
            parts.get(i).toBack();
        }
    }

    /**
     * Removes the sprite with all its parts from the window.
     */
    public void remove()
    {
        for(Shapes part : this.getParts()){
            part.remove();
        }
        super.remove();
    }

    /**
     * Returns a copy of this sprite with copies of all parts. The copy is shown at the same
     * position and can be changed independently.
     *
     * @return The copy
     */
    public Sprite clone()
    {
        Sprite copy = new Sprite(this.window);
        for(Shapes part : this.getParts()){
            copy.add(part.clone());
        }
        this.copyStateTo(copy);
        copy.updateParts();
        return copy;
    }
}
