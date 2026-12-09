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
import jltk.util.FxThread;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.PathIterator;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import javafx.scene.input.MouseEvent;

/**
 * Shapes is the abstract superclass of all graphical objects of this package (Circle, Ellipse,
 * Rectangle, Polygon, Picture and Sprite). It works like the class Shapes of the library
 * "Shapes and Sprites" (SaS). The objects are placed on a jltk window, which takes the role of the
 * class View of SaS.
 * <p>
 * <b>Coordinates:</b> The origin is the upper left corner of the window, the x-axis points to the
 * right, the y-axis points down. The position of a shape is the upper left corner of the smallest
 * rectangle that contains the shape (bounding box, see getShapeX(), getShapeY()).
 * </p>
 * <p>
 * <b>Direction:</b> Every shape has a direction in degrees like a compass: 0 means up, 90 right,
 * 180 down and 270 left. A new shape has the direction 90. move(double) moves the shape in its
 * direction. turn(double) rotates the shape clockwise (positive angle) or counterclockwise
 * (negative angle) around its center and changes the direction accordingly.
 * </p>
 * <p>
 * <b>Colors:</b> Colors can be given as java.awt.Color (like in SaS), as javafx.scene.paint.Color
 * or as name, e.g. "red" (see setColor(String)).
 * </p>
 *
 * @author M. Schulte
 * @version 08.12.2026
 */
public abstract class Shapes
{
    /** The initial direction of every shape (90 degrees, i.e. to the right). */
    public static final double DEFAULT_DIRECTION = 90;

    // All geometric data is protected by this lock, because student code (main thread) and the
    // mouse events (JavaFX thread) access it concurrently.
    protected static final Object LOCK = new Object();

    // Shapes of each window, which react to mouse events
    private static final HashMap<Window, ArrayList<Shapes>> mouseShapes = new HashMap<Window, ArrayList<Shapes>>();

    protected Window window;
    protected java.awt.Shape baseShape;              // geometry without transformation
    protected AffineTransform transform;             // all moves, turns, scales and flips
    protected Point2D.Double center;                 // center (see getCenterX/Y)
    protected Point2D.Double initialCenter;          // center before any transformation
    protected double direction;
    protected boolean hidden;
    protected java.awt.Color color;
    protected float transparency;                    // 1 = opaque, 0 = transparent
    protected Sprite parent;                         // the sprite, this shape belongs to (or null)

    protected javafx.scene.image.Image texture;      // image instead of a color (or null)
    protected javafx.scene.Node fxNode;              // the node shown on the window (null for Sprite)
    private final AtomicBoolean updatePending = new AtomicBoolean(false);

    // mouse state (like SaS)
    private boolean mouseClick, mousePress, mouseRelease, mouseDrag;
    private int mouseX, mouseY;

    /**
     * Initializes the attributes. Subclasses must set baseShape and call finishInit().
     *
     * @param pWindow The window for this shape
     * @param pColor The color of this shape
     */
    protected Shapes(Window pWindow, java.awt.Color pColor)
    {
        if(pWindow == null){
            throw new IllegalStateException("jltk: Es gibt noch kein Fenster. Erzeuge zuerst ein Window oder eine Unterklasse von App.");
        }
        this.window = pWindow;
        this.transform = new AffineTransform();
        this.direction = DEFAULT_DIRECTION;
        this.hidden = false;
        this.color = (pColor != null) ? pColor : java.awt.Color.BLACK;
        this.transparency = 1f;
        this.parent = null;
    }

    /**
     * Finishes the initialization: computes the center, creates the node and shows it on the window.
     * (For internal use)
     *
     * @param pNode The node that represents this shape or null (Sprite)
     */
    protected void finishInit(javafx.scene.Node pNode)
    {
        synchronized(LOCK){
            Rectangle2D bounds = this.baseShape.getBounds2D();
            this.initialCenter = new Point2D.Double(bounds.getCenterX(), bounds.getCenterY());
            this.center = new Point2D.Double(this.initialCenter.x, this.initialCenter.y);
        }
        this.fxNode = pNode;
        if(this.fxNode != null){
            this.updateNodeNow();
            this.window.addComponent(this.fxNode);
        }
        registerForMouse(this);
    }

    // ------------------------------------------------------------------
    // Position and size
    // ------------------------------------------------------------------

    /**
     * Returns the area covered by this shape on the window. (For internal use)
     *
     * @return The transformed shape
     */
    protected java.awt.Shape getTransformedShape()
    {
        synchronized(LOCK){
            return this.transform.createTransformedShape(this.baseShape);
        }
    }

    /**
     * Returns the bounding box of this shape. (For internal use)
     */
    protected Rectangle2D getBounds()
    {
        return this.getTransformedShape().getBounds2D();
    }

    /**
     * Returns the x-coordinate of the upper left corner of the smallest rectangle containing this shape.
     *
     * @return The x-coordinate of the shape
     */
    public double getShapeX()
    {
        return this.getBounds().getX();
    }

    /**
     * Returns the y-coordinate of the upper left corner of the smallest rectangle containing this shape.
     *
     * @return The y-coordinate of the shape
     */
    public double getShapeY()
    {
        return this.getBounds().getY();
    }

    /**
     * Returns the width of the smallest rectangle containing this shape.
     *
     * @return The width of the shape
     */
    public double getShapeWidth()
    {
        return this.getBounds().getWidth();
    }

    /**
     * Returns the height of the smallest rectangle containing this shape.
     *
     * @return The height of the shape
     */
    public double getShapeHeight()
    {
        return this.getBounds().getHeight();
    }

    /**
     * Returns the x-coordinate of the center of this shape. The shape turns and scales around its center.
     *
     * @return The x-coordinate of the center
     */
    public double getCenterX()
    {
        synchronized(LOCK){
            return this.center.x;
        }
    }

    /**
     * Returns the y-coordinate of the center of this shape. The shape turns and scales around its center.
     *
     * @return The y-coordinate of the center
     */
    public double getCenterY()
    {
        synchronized(LOCK){
            return this.center.y;
        }
    }

    // ------------------------------------------------------------------
    // Appearance
    // ------------------------------------------------------------------

    /**
     * Returns the color of this shape.
     *
     * @return The color as java.awt.Color
     */
    public java.awt.Color getColor()
    {
        synchronized(LOCK){
            return this.color;
        }
    }

    /**
     * Sets the color of this shape. If pColor is null, nothing happens.
     *
     * @param pColor The new color as java.awt.Color, e.g. java.awt.Color.RED
     */
    public void setColor(java.awt.Color pColor)
    {
        if(pColor != null){
            synchronized(LOCK){
                this.color = pColor;
            }
            this.requestUpdate();
        }
    }

    /**
     * Sets the color of this shape. If pColor is null, nothing happens.
     *
     * @param pColor The new color as javafx.scene.paint.Color, e.g. javafx.scene.paint.Color.RED
     */
    public void setColor(javafx.scene.paint.Color pColor)
    {
        if(pColor != null){
            this.setColor(toAwtColor(pColor));
        }
    }

    /**
     * Sets the color of this shape by its name, e.g. "red", "blue" or "darkgreen" (all CSS color
     * names are allowed) or as hexadecimal value like "#FF8800". If the name is unknown, a message
     * is printed and the color remains unchanged.
     *
     * @param pColorName The name of the new color
     */
    public void setColor(String pColorName)
    {
        try{
            this.setColor(javafx.scene.paint.Color.web(pColorName));
        }
        catch(Exception e){
            System.out.println("jltk: Unbekannte Farbe \"" + pColorName + "\".");
        }
    }

    /**
     * Returns the transparency of this shape: 1 means opaque, 0 means completely transparent.
     *
     * @return The transparency between 0 and 1
     */
    public float getTransparency()
    {
        synchronized(LOCK){
            return this.transparency;
        }
    }

    /**
     * Sets the transparency of this shape: 1 means opaque, 0 means completely transparent (as in the
     * library Shapes and Sprites). Attention: ColoredPen.setTransparency() has the opposite meaning.
     * Values outside this range are set to 0 or 1.
     *
     * @param pAlpha The new transparency between 0 and 1
     */
    public void setTransparency(float pAlpha)
    {
        synchronized(LOCK){
            this.transparency = Math.max(0f, Math.min(1f, pAlpha));
        }
        this.requestUpdate();
    }

    /**
     * Sets the opacity of this shape: 1 means opaque, 0 means completely transparent. This is the
     * same as setTransparency(float) and has the same meaning as ColoredPen.setOpacity(double).
     *
     * @param pOpacity The new opacity between 0 and 1
     */
    public void setOpacity(double pOpacity)
    {
        this.setTransparency((float) pOpacity);
    }

    /**
     * Returns the opacity of this shape: 1 means opaque, 0 means completely transparent.
     * This is the same as getTransparency().
     *
     * @return The opacity between 0 and 1
     */
    public double getOpacity()
    {
        return this.getTransparency();
    }

    /**
     * Returns true, if this shape is hidden, else false.
     *
     * @return true, if this shape is hidden
     */
    public boolean getHidden()
    {
        synchronized(LOCK){
            return this.hidden;
        }
    }

    /**
     * Hides (true) or shows (false) this shape. A hidden shape does not react to the mouse and
     * does not intersect other shapes.
     *
     * @param pHidden true to hide, false to show this shape
     */
    public void setHidden(boolean pHidden)
    {
        synchronized(LOCK){
            this.hidden = pHidden;
            this.mouseClick = false;
            this.mousePress = false;
            this.mouseRelease = false;
            this.mouseDrag = false;
        }
        this.requestUpdate();
    }

    /**
     * Returns true, if this shape or a sprite containing it is hidden. (For internal use)
     */
    protected boolean isEffectivelyHidden()
    {
        synchronized(LOCK){
            return this.hidden || (this.parent != null && this.parent.isEffectivelyHidden());
        }
    }

    /**
     * Removes this shape from the window. The object still exists and keeps its attributes,
     * but it cannot be shown again. (In SaS: View.remove(Shapes))
     */
    public void remove()
    {
        unregisterForMouse(this);
        if(this.fxNode != null){
            this.window.removeComponent(this.fxNode);
        }
    }

    /**
     * Moves this shape in front of all other shapes and gui elements of the window.
     * (Not part of the library Shapes and Sprites.)
     */
    public void toFront()
    {
        if(this.fxNode != null){
            javafx.scene.Node node = this.fxNode;
            FxThread.run(() -> node.toFront());
        }
    }

    /**
     * Moves this shape behind all other shapes and gui elements of the window. It is still drawn
     * in front of the drawings of a pen. (Not part of the library Shapes and Sprites.)
     */
    public void toBack()
    {
        if(this.fxNode != null){
            javafx.scene.Node node = this.fxNode;
            javafx.scene.Node canvas = this.window.canvas;
            FxThread.run(() -> {
                node.toBack();
                canvas.toBack(); // the drawings of the pens stay in the background
            });
        }
    }

    // ------------------------------------------------------------------
    // Direction
    // ------------------------------------------------------------------

    /**
     * Returns the direction of this shape in degrees (0 = up, 90 = right, 180 = down, 270 = left).
     *
     * @return The direction between 0 (inclusive) and 360 (exclusive)
     */
    public double getDirection()
    {
        synchronized(LOCK){
            return this.direction;
        }
    }

    /**
     * Sets the direction of this shape (0 = up, 90 = right, 180 = down, 270 = left). The appearance
     * of the shape does not change, only the direction used by move(double). Values outside 0 to 360
     * are converted, e.g. -90 becomes 270.
     *
     * @param pDirection The new direction in degrees
     */
    public void setDirection(double pDirection)
    {
        synchronized(LOCK){
            this.direction = normalize(pDirection);
        }
    }

    /**
     * Converts an angle to the range from 0 (inclusive) to 360 (exclusive). (For internal use)
     */
    protected static double normalize(double pAngle)
    {
        double angle = pAngle % 360;
        if(angle < 0){
            angle = angle + 360;
        }
        if(angle >= 360){
            angle = 0;
        }
        return angle;
    }

    // ------------------------------------------------------------------
    // Transformations
    // ------------------------------------------------------------------

    /**
     * Applies pTransform to this shape (and to all parts of a sprite). (For internal use)
     *
     * @param pTransform The transformation in window coordinates
     */
    protected void applyTransform(AffineTransform pTransform)
    {
        synchronized(LOCK){
            this.transform.preConcatenate(pTransform);
            pTransform.transform(this.center, this.center);
        }
        this.requestUpdate();
    }

    /**
     * Moves this shape by pDistance in its direction (see getDirection()).
     *
     * @param pDistance The distance
     */
    public void move(double pDistance)
    {
        double radians = Math.toRadians(this.getDirection());
        this.move(pDistance * Math.sin(radians), -pDistance * Math.cos(radians));
    }

    /**
     * Moves this shape by pDx to the right and pDy down (negative values: left and up).
     *
     * @param pDx The horizontal distance
     * @param pDy The vertical distance
     */
    public void move(double pDx, double pDy)
    {
        this.applyTransform(AffineTransform.getTranslateInstance(pDx, pDy));
    }

    /**
     * Moves this shape so that the upper left corner of its bounding box (see getShapeX(),
     * getShapeY()) is at (pX|pY).
     *
     * @param pX The new x-coordinate
     * @param pY The new y-coordinate
     */
    public void moveTo(double pX, double pY)
    {
        Rectangle2D bounds = this.getBounds();
        this.move(pX - bounds.getX(), pY - bounds.getY());
    }

    /**
     * Rotates this shape by pAngle degrees around its center. Positive angles turn clockwise,
     * negative angles counterclockwise. The direction changes by the same angle.
     *
     * @param pAngle The angle in degrees
     */
    public void turn(double pAngle)
    {
        this.turn(this.getCenterX(), this.getCenterY(), pAngle);
        this.setDirection(this.getDirection() + pAngle);
    }

    /**
     * Rotates this shape by pAngle degrees around the point (pX|pY). Positive angles turn clockwise.
     * The direction does not change.
     *
     * @param pX The x-coordinate of the center of rotation
     * @param pY The y-coordinate of the center of rotation
     * @param pAngle The angle in degrees
     */
    public void turn(double pX, double pY, double pAngle)
    {
        this.applyTransform(AffineTransform.getRotateInstance(Math.toRadians(pAngle), pX, pY));
    }

    /**
     * Rotates this shape around its center, so that its direction is pDirection afterwards.
     *
     * @param pDirection The new direction in degrees (0 = up, 90 = right, ...)
     */
    public void turnTo(double pDirection)
    {
        this.turn(pDirection - this.getDirection());
        this.setDirection(pDirection);
    }

    /**
     * Rotates this shape around its center, so that its direction points to (pX|pY).
     * If (pX|pY) is the center of the bounding box, nothing happens.
     *
     * @param pX The x-coordinate of the target
     * @param pY The y-coordinate of the target
     */
    public void turnTo(double pX, double pY)
    {
        Rectangle2D bounds = this.getBounds();
        double dx = pX - bounds.getCenterX();
        double dy = pY - bounds.getCenterY();
        if(dx != 0 || dy != 0){
            // compass direction: 0 = up, clockwise
            this.turnTo(normalize(Math.toDegrees(Math.atan2(dx, -dy))));
        }
    }

    /**
     * Scales this shape by the factors pScaleX (horizontal) and pScaleY (vertical).
     * The center remains at its position.
     *
     * @param pScaleX The horizontal factor, e.g. 2 doubles the width
     * @param pScaleY The vertical factor
     */
    public void scale(double pScaleX, double pScaleY)
    {
        double cx = this.getCenterX();
        double cy = this.getCenterY();
        AffineTransform t = AffineTransform.getTranslateInstance(cx, cy);
        t.scale(pScaleX, pScaleY);
        t.translate(-cx, -cy);
        this.applyTransform(t);
    }

    /**
     * Scales this shape, so that its bounding box has the width pWidth and the height pHeight.
     * The center remains at its position. If the shape has no width or height, nothing happens
     * in this dimension.
     *
     * @param pWidth The new width
     * @param pHeight The new height
     */
    public void scaleTo(double pWidth, double pHeight)
    {
        Rectangle2D bounds = this.getBounds();
        double sx = bounds.getWidth() > 0 ? pWidth / bounds.getWidth() : 1;
        double sy = bounds.getHeight() > 0 ? pHeight / bounds.getHeight() : 1;
        this.scale(sx, sy);
    }

    /**
     * Mirrors this shape at the vertical line through its center (left becomes right).
     */
    public void flipHorizontal()
    {
        this.scale(-1, 1);
    }

    /**
     * Mirrors this shape at the horizontal line through its center (top becomes bottom).
     */
    public void flipVertical()
    {
        this.scale(1, -1);
    }

    /**
     * Resets this shape to its initial position, size and direction. Color, transparency
     * and visibility remain unchanged.
     */
    public void reset()
    {
        synchronized(LOCK){
            this.transform.setToIdentity();
            this.center.setLocation(this.initialCenter);
            this.direction = DEFAULT_DIRECTION;
        }
        this.requestUpdate();
    }

    // ------------------------------------------------------------------
    // Collision
    // ------------------------------------------------------------------

    /**
     * Returns the area of this shape on the window. (For internal use)
     */
    protected Area getArea()
    {
        return new Area(this.getTransformedShape());
    }

    /**
     * Returns true, if this shape and pShape overlap. Hidden shapes never overlap.
     * Shapes that only touch each other at the border do not overlap.
     *
     * @param pShape The other shape
     * @return true, if the shapes overlap, else false
     */
    public boolean intersects(Shapes pShape)
    {
        if(pShape == null || this.isEffectivelyHidden() || pShape.isEffectivelyHidden()){
            return false;
        }
        Area area = this.getArea();
        area.intersect(pShape.getArea());
        return !area.isEmpty();
    }

    /**
     * Returns true, if pShape lies completely inside this shape. Hidden shapes contain nothing
     * and are contained in nothing.
     *
     * @param pShape The other shape
     * @return true, if pShape lies inside this shape, else false
     */
    public boolean contains(Shapes pShape)
    {
        if(pShape == null || this.isEffectivelyHidden() || pShape.isEffectivelyHidden()){
            return false;
        }
        Area other = pShape.getArea();
        if(other.isEmpty()){
            return false;
        }
        Area area = this.getArea();
        area.intersect(other);
        return area.equals(other);
    }

    /**
     * Returns true, if the point (pX|pY) lies inside this shape.
     *
     * @param pX The x-coordinate of the point
     * @param pY The y-coordinate of the point
     * @return true, if the point lies inside, else false
     */
    public boolean contains(double pX, double pY)
    {
        return this.getArea().contains(pX, pY);
    }

    // ------------------------------------------------------------------
    // Mouse
    // ------------------------------------------------------------------

    /**
     * Returns true, if the shape was clicked with the mouse since the last call of this method.
     *
     * @return true, if the shape was clicked
     */
    public boolean mouseClicked()
    {
        synchronized(LOCK){
            boolean result = this.mouseClick && !this.isEffectivelyHidden();
            this.mouseClick = false;
            return result;
        }
    }

    /**
     * Returns true, if a mouse button was pressed on the shape since the last call of this method.
     *
     * @return true, if a mouse button was pressed on the shape
     */
    public boolean mousePressed()
    {
        synchronized(LOCK){
            boolean result = this.mousePress && !this.isEffectivelyHidden();
            this.mousePress = false;
            return result;
        }
    }

    /**
     * Returns true, if a mouse button was released on the shape since the last call of this method.
     *
     * @return true, if a mouse button was released on the shape
     */
    public boolean mouseReleased()
    {
        synchronized(LOCK){
            boolean result = this.mouseRelease && !this.isEffectivelyHidden();
            this.mouseRelease = false;
            return result;
        }
    }

    /**
     * Returns true, while the mouse is dragged (moved with pressed button) over the shape.
     *
     * @return true, if the mouse is dragged over the shape
     */
    public boolean mouseDragged()
    {
        synchronized(LOCK){
            return this.mouseDrag && !this.isEffectivelyHidden();
        }
    }

    /**
     * Returns the x-coordinate of the mouse at the last mouse event on this shape.
     *
     * @return The x-coordinate of the mouse
     */
    public int getMouseX()
    {
        synchronized(LOCK){
            return this.mouseX;
        }
    }

    /**
     * Returns the y-coordinate of the mouse at the last mouse event on this shape.
     *
     * @return The y-coordinate of the mouse
     */
    public int getMouseY()
    {
        synchronized(LOCK){
            return this.mouseY;
        }
    }

    /**
     * Processes a mouse event of the window. (For internal use)
     */
    private void processMouseEvent(MouseEvent pEvent)
    {
        double x = pEvent.getSceneX();
        double y = pEvent.getSceneY();
        boolean inside = !this.isEffectivelyHidden() && this.contains(x, y);
        synchronized(LOCK){
            if(pEvent.getEventType() == MouseEvent.MOUSE_RELEASED){
                this.mouseDrag = false;
            }
            if(!inside){
                if(pEvent.getEventType() == MouseEvent.MOUSE_DRAGGED){
                    this.mouseDrag = false;
                }
                return;
            }
            this.mouseX = (int) x;
            this.mouseY = (int) y;
            if(pEvent.getEventType() == MouseEvent.MOUSE_CLICKED){
                this.mouseClick = true;
            }else if(pEvent.getEventType() == MouseEvent.MOUSE_PRESSED){
                this.mousePress = true;
            }else if(pEvent.getEventType() == MouseEvent.MOUSE_RELEASED){
                this.mouseRelease = true;
            }else if(pEvent.getEventType() == MouseEvent.MOUSE_DRAGGED){
                this.mouseDrag = true;
            }
        }
    }

    /**
     * Registers pShape for mouse events of its window. (For internal use)
     */
    private static void registerForMouse(Shapes pShape)
    {
        synchronized(mouseShapes){
            ArrayList<Shapes> list = mouseShapes.get(pShape.window);
            if(list == null){
                list = new ArrayList<Shapes>();
                mouseShapes.put(pShape.window, list);
                Window window = pShape.window;
                FxThread.run(() -> {
                    window.canvas.getScene().addEventFilter(MouseEvent.ANY, event -> dispatchMouseEvent(window, event));
                });
            }
            list.add(pShape);
        }
    }

    /**
     * Removes pShape from the mouse event list. (For internal use)
     */
    private static void unregisterForMouse(Shapes pShape)
    {
        synchronized(mouseShapes){
            ArrayList<Shapes> list = mouseShapes.get(pShape.window);
            if(list != null){
                list.remove(pShape);
            }
        }
    }

    /**
     * Passes a mouse event to all shapes of the window. (For internal use)
     */
    private static void dispatchMouseEvent(Window pWindow, MouseEvent pEvent)
    {
        if(pEvent.getEventType() != MouseEvent.MOUSE_CLICKED && pEvent.getEventType() != MouseEvent.MOUSE_PRESSED
        && pEvent.getEventType() != MouseEvent.MOUSE_RELEASED && pEvent.getEventType() != MouseEvent.MOUSE_DRAGGED){
            return;
        }
        ArrayList<Shapes> copy;
        synchronized(mouseShapes){
            copy = new ArrayList<Shapes>(mouseShapes.get(pWindow));
        }
        for(Shapes shape : copy){
            shape.processMouseEvent(pEvent);
        }
    }

    // ------------------------------------------------------------------
    // Copy
    // ------------------------------------------------------------------

    /**
     * Returns a copy of this shape. The copy is shown at the same position and can be changed
     * independently.
     *
     * @return The copy
     */
    public abstract Shapes clone();

    /**
     * Copies position, direction, color, transparency and visibility of this shape to pCopy.
     * (For internal use)
     */
    protected void copyStateTo(Shapes pCopy)
    {
        synchronized(LOCK){
            pCopy.transform = new AffineTransform(this.transform);
            pCopy.center = new Point2D.Double(this.center.x, this.center.y);
            pCopy.initialCenter = new Point2D.Double(this.initialCenter.x, this.initialCenter.y);
            pCopy.direction = this.direction;
            pCopy.hidden = this.hidden;
            pCopy.color = this.color;
            pCopy.transparency = this.transparency;
            pCopy.texture = this.texture;
        }
        pCopy.requestUpdate();
    }

    // ------------------------------------------------------------------
    // Drawing (JavaFX)
    // ------------------------------------------------------------------

    /**
     * Requests an update of the node on the JavaFX thread. Several requests are combined.
     * (For internal use)
     */
    protected void requestUpdate()
    {
        if(this.fxNode != null && this.updatePending.compareAndSet(false, true)){
            FxThread.run(() -> {
                this.updatePending.set(false);
                this.updateNodeNow();
            });
        }
    }

    /**
     * Transfers position, color, transparency and visibility to the node. (For internal use)
     */
    protected void updateNodeNow()
    {
        AffineTransform t;
        java.awt.Color c;
        float alpha;
        boolean visible;
        synchronized(LOCK){
            t = new AffineTransform(this.transform);
            c = this.color;
            alpha = this.transparency;
            visible = !this.isEffectivelyHidden();
        }
        this.fxNode.getTransforms().setAll(new javafx.scene.transform.Affine(
                t.getScaleX(), t.getShearX(), t.getTranslateX(),
                t.getShearY(), t.getScaleY(), t.getTranslateY()));
        this.fxNode.setOpacity(alpha);
        this.fxNode.setVisible(visible);
        this.updateAppearance(c, t);
    }

    /**
     * Sets color or texture of the node. Overridden by subclasses. (For internal use)
     *
     * @param pColor The color of this shape
     * @param pTransform The current transformation
     */
    protected void updateAppearance(java.awt.Color pColor, AffineTransform pTransform)
    {
        if(this.fxNode instanceof javafx.scene.shape.Path){
            javafx.scene.shape.Path path = (javafx.scene.shape.Path) this.fxNode;
            javafx.scene.paint.Paint paint;
            javafx.scene.image.Image image = this.texture;
            if(image != null){
                paint = new javafx.scene.paint.ImagePattern(image, 0, 0, image.getWidth(), image.getHeight(), false);
            }else{
                paint = toFxColor(pColor);
            }
            path.setFill(paint);
            // Like SaS, the outline is drawn in the same color, so that lines (polygons with two
            // points) are visible. The width is 1 pixel, independent of scaling.
            path.setStroke(paint);
            double factor = Math.sqrt(Math.abs(pTransform.getDeterminant()));
            path.setStrokeWidth(factor > 0 ? 1 / factor : 1);
        }
    }

    /**
     * Fills this shape with the image of the file pFile (texture) instead of a color. If the file
     * cannot be loaded, a message is printed and the shape gets the color blue (like in SaS).
     *
     * @param pFile The file name of the image (png, jpg, gif)
     */
    public void loadTexture(String pFile)
    {
        javafx.scene.image.Image image = loadImage(pFile);
        synchronized(LOCK){
            this.texture = image;
            if(image == null){
                this.color = java.awt.Color.BLUE;
            }
        }
        this.requestUpdate();
    }

    /**
     * Loads an image. Returns null and prints a message, if the image cannot be loaded.
     * (For internal use)
     *
     * @param pFile The file name or URL of the image
     * @return The image or null
     */
    protected static javafx.scene.image.Image loadImage(String pFile)
    {
        try{
            javafx.scene.image.Image image = new javafx.scene.image.Image(jltk.util.Misc.toUrl(pFile));
            if(!image.isError() && image.getWidth() > 0){
                return image;
            }
        }
        catch(Exception e){
            // handled below
        }
        System.out.println("jltk: Das Bild \"" + pFile + "\" kann nicht geladen werden.");
        return null;
    }

    /**
     * Converts a javafx color to a java.awt.Color. (For internal use)
     */
    protected static java.awt.Color toAwtColor(javafx.scene.paint.Color pColor)
    {
        if(pColor == null){
            return java.awt.Color.BLACK;
        }
        return new java.awt.Color((float) pColor.getRed(), (float) pColor.getGreen(), (float) pColor.getBlue(), (float) pColor.getOpacity());
    }

    /**
     * Loads the texture for a new shape. If it cannot be loaded, the color is blue. (For internal use)
     */
    protected void initTexture(String pFile)
    {
        this.texture = loadImage(pFile);
        if(this.texture == null){
            this.color = java.awt.Color.BLUE;
        }
    }

    /**
     * Converts a java.awt.Color to a javafx color. (For internal use)
     */
    protected static javafx.scene.paint.Color toFxColor(java.awt.Color pColor)
    {
        return javafx.scene.paint.Color.rgb(pColor.getRed(), pColor.getGreen(), pColor.getBlue(), pColor.getAlpha() / 255.0);
    }

    /**
     * Converts a java.awt.Shape into a JavaFX path. (For internal use)
     */
    protected static javafx.scene.shape.Path toFxPath(java.awt.Shape pShape)
    {
        javafx.scene.shape.Path path = new javafx.scene.shape.Path();
        setPathElements(path, pShape);
        return path;
    }

    /**
     * Replaces the elements of pPath by the outline of pShape. (For internal use)
     */
    protected static void setPathElements(javafx.scene.shape.Path pPath, java.awt.Shape pShape)
    {
        ArrayList<javafx.scene.shape.PathElement> elements = new ArrayList<javafx.scene.shape.PathElement>();
        double[] c = new double[6];
        for(PathIterator it = pShape.getPathIterator(null); !it.isDone(); it.next()){
            switch(it.currentSegment(c)){
                case PathIterator.SEG_MOVETO:
                    elements.add(new javafx.scene.shape.MoveTo(c[0], c[1]));
                    break;
                case PathIterator.SEG_LINETO:
                    elements.add(new javafx.scene.shape.LineTo(c[0], c[1]));
                    break;
                case PathIterator.SEG_QUADTO:
                    elements.add(new javafx.scene.shape.QuadCurveTo(c[0], c[1], c[2], c[3]));
                    break;
                case PathIterator.SEG_CUBICTO:
                    elements.add(new javafx.scene.shape.CubicCurveTo(c[0], c[1], c[2], c[3], c[4], c[5]));
                    break;
                case PathIterator.SEG_CLOSE:
                    elements.add(new javafx.scene.shape.ClosePath());
                    break;
            }
        }
        pPath.setFillRule(javafx.scene.shape.FillRule.NON_ZERO);
        pPath.getElements().setAll(elements);
    }
}
