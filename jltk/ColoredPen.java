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

import javafx.scene.canvas.GraphicsContext;
import jltk.util.FxThread;
import javafx.scene.paint.*;
import javafx.scene.text.*;

/**
 * A ColoredPen is a pen (see Pen), which can also draw colored lines (see setLineColor(...)), fill
 * circles and rectangles (see enableFill(), setFillColor(...)) and use a transparent fill color
 * (see setOpacity(double)).
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public class ColoredPen extends Pen
{

    protected boolean fillEnabled = false;
    protected Paint fillColor=Color.WHITE;

    /**
     * Creates a new colored pen on the default window (see Window.getDefaultWindow()). So you first
     * have to create a window and then the pen.
     */
    public ColoredPen()
    {
        this(Window.topWindow);
    }

    /**
     * Creates a new colored pen on the specified window.
     *
     * @param pWindow The window for this pen
     */
    public ColoredPen(Window pWindow){
        if(pWindow == null){
            throw new IllegalStateException("jltk: Es gibt noch kein Fenster. Erzeuge zuerst ein Window und danach den Stift.");
        }
        this.myWindow = pWindow;
        this.g = this.myWindow.g();
    }

    /**
     * Draws a rectangle with the specified width and height. If fill is enabled (see enableFill()),
     * the rectangle is filled with the fill color of this pen. The position of the pen is the upper left
     * corner. The rectangle is also drawn when the pen is up.
     *
     * @param pWidth The width of the rectangle
     * @param pHeight The height of the rectangle
     * @see #enableFill()
     * @see #setFillColor(Color)
     */
    public void drawRect(double pWidth, double pHeight){
        if (this.g != null)
        {
            Runnable state = this.stateSnapshot();
            GraphicsContext gc = this.g;
            double left = this.x, top = this.y;
            boolean fill = this.fillEnabled;
            FxThread.run(() -> {
                    state.run();
                    if(fill){
                        gc.fillRect(left, top, pWidth, pHeight);
                    }else{
                        gc.strokeRect(left, top, pWidth, pHeight);
                    }
                });
        }
    }

    /**
     * Draws a circle with the specified radius. If fill is enabled (see enableFill()), the circle is
     * filled with the fill color of this pen. The position of the pen is the center of the circle.
     * The circle is also drawn when the pen is up.
     *
     * @param pRadius The radius of the circle
     * @see #enableFill()
     * @see #setFillColor(Color)
     */
    public void drawCircle(double pRadius){
        if (this.g != null)
        {
            Runnable state = this.stateSnapshot();
            GraphicsContext gc = this.g;
            double centerX = this.x, centerY = this.y;
            boolean fill = this.fillEnabled;
            FxThread.run(() -> {
                    state.run();
                    if(fill){
                        gc.fillOval(centerX - pRadius, centerY - pRadius, 2 * pRadius, 2 * pRadius);
                    }else{
                        gc.strokeOval(centerX - pRadius, centerY - pRadius, 2 * pRadius, 2 * pRadius);
                    }
                });
        }
    }

    /**
     * Returns an action that sets the current properties of this pen for the GraphicsContext
     * (see Pen.stateSnapshot()), additionally the fill color. (For internal use)
     *
     * @return The action that sets the state
     */
    protected Runnable stateSnapshot(){
        // Pen sets font, line color, line width and the erase mode. A colored pen additionally
        // fills with the fill color (copied now, see Pen.stateSnapshot()).
        final Runnable penState = super.stateSnapshot();
        final GraphicsContext gc = this.g;
        final boolean drawing = (this.currentMode == DRAWINGMODE);
        final Paint stateFill = this.fillColor;
        return () -> {
            penState.run();
            if(drawing){
                gc.setFill(stateFill);
            }
        };
    }

    /**
     * Circles and rectangles are filled with the fill color from now on.
     */
    public void enableFill(){
        this.fillEnabled = true;
    }

    /**
     * Circles and rectangles are not filled from now on.
     */
    public void disableFill(){
        this.fillEnabled = false;
    }

    /**
     * Returns true, if filling is enabled for this pen.
     *
     * @return true, if filling is enabled
     * @see #enableFill()
     * @see #disableFill()
     */
    public boolean isFillEnabled(){
        return this.fillEnabled;
    }

    /**
     * Changes the line color (also the color of texts).
     *
     * @param pColor The new line color, e.g. javafx.scene.paint.Color.RED
     */
    public void setLineColor(Color pColor){
        this.lineColor = pColor;
        this.setState();
    }

    /**
     * Changes the line color to the specified RGB color.
     *
     * @param pRed The red part (between 0 and 1)
     * @param pGreen The green part (between 0 and 1)
     * @param pBlue The blue part (between 0 and 1)
     */
    public void setLineColor(double pRed, double pGreen, double pBlue)
    {
        this.lineColor = Color.color(pRed, pGreen, pBlue);
        this.setState();
    }

    /**
     * Changes the line color. As parameter you can use the name of a color, e.g. "blue", "red", "lightgreen" or "aliceblue"
     * (all color names of the JavaFX class javafx.scene.paint.Color), or a web color like "#ff8800".
     *
     * @param pColor The new line color
     */
    public void setLineColor(String pColor)
    {
        try{ 
            javafx.scene.paint.Color lColor = javafx.scene.paint.Color.web(pColor.trim()); // color name or web color like "#ff8800"
            if(lColor != null){
                this.setLineColor(lColor);

            }
        }catch(Exception e){
            System.out.println("jltk: \"" + pColor + "\" ist keine gültige Farbe (setLineColor).");
        }
    }
    
    
    /**
     * Returns the current line color.
     *
     * @return The current line color
     */
    public Color getLineColor(){
        try{
            return (Color) this.lineColor;
        }catch(Exception e){
            return null;
        }
    }

    /**
     * Changes the fill color to the specified RGB color.
     *
     * @param pRed The red part (between 0 and 1)
     * @param pGreen The green part (between 0 and 1)
     * @param pBlue The blue part (between 0 and 1)
     */
    public void setFillColor(double pRed, double pGreen, double pBlue)
    {
        this.fillColor = Color.color(pRed, pGreen, pBlue);
        this.enableFill();
        this.setState();
    }

    /**
     * Changes the fill color. As parameter you can use the name of a color, e.g. "blue", "red", "lightgreen" or "aliceblue"
     * (all color names of the JavaFX class javafx.scene.paint.Color), or a web color like "#ff8800".
     *
     * @param pColor The new fill color
     */
    public void setFillColor(String pColor)
    {
        try{ 
            javafx.scene.paint.Color lColor = javafx.scene.paint.Color.web(pColor.trim()); // color name or web color like "#ff8800"
            if(lColor != null){
                this.fillColor = lColor;
                this.enableFill();
                this.setState();
            }
        }catch(Exception e){
            System.out.println("jltk: \"" + pColor + "\" ist keine gültige Farbe (setFillColor).");
        }
    }

    /**
     * Returns the current fill color.
     *
     * @return The current fill color
     */
    public Color getFillColor(){
        try{
            return (Color) this.fillColor;
        }catch(Exception e){
            return null;
        }
    }

    /**
     * Changes the fill color.
     *
     * @param pColor The new fill color, e.g. javafx.scene.paint.Color.RED
     */
    public void setFillColor(Color pColor){
        this.fillColor = pColor;
        this.enableFill();
        this.setState();
    }

    /**
     * Sets the opacity of the fill color: 1 means opaque, 0 means completely transparent (invisible).
     * Values outside this range are set to 0 or 1. This is the same meaning as in
     * jltk.shape.Shapes.setTransparency() and setOpacity().
     *
     * @param pOpacity The opacity between 0 (transparent) and 1 (opaque)
     */
    public void setOpacity(double pOpacity){
        double opacity = Math.max(0, Math.min(1, pOpacity));
        if(this.fillColor instanceof Color){
            Color color = (Color) this.fillColor;
            this.fillColor = Color.color(color.getRed(), color.getGreen(), color.getBlue(), opacity);
            this.setState();
        }
    }

    /**
     * Returns the opacity of the fill color: 1 means opaque, 0 means completely transparent.
     *
     * @return The opacity between 0 (transparent) and 1 (opaque)
     */
    public double getOpacity(){
        if(this.fillColor instanceof Color){
            return ((Color) this.fillColor).getOpacity();
        }
        return 1;
    }

    /**
     * Sets the transparency of the fill color: 0 means opaque, 1 means completely transparent
     * (invisible). Values outside this range are set to 0 or 1.
     * <p><b>Attention:</b> In jltk.shape.Shapes.setTransparency() (as in the library Shapes and Sprites)
     * the value has the opposite meaning (1 = opaque). To avoid confusion use setOpacity().</p>
     *
     * @param pValue The transparency between 0 (opaque) and 1 (transparent)
     * @see #setOpacity(double)
     */
    public void setTransparency(double pValue){
        this.setOpacity(1 - pValue);
    }

    /**
     * Returns the transparency of the fill color: 0 means opaque, 1 means completely transparent.
     *
     * @return The transparency between 0 (opaque) and 1 (transparent)
     * @see #getOpacity()
     */
    public double getTransparency(){
        return 1 - this.getOpacity();
    }

}
