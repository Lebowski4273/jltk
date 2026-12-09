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
import javafx.scene.paint.*;
import javafx.scene.text.*;
import jltk.util.*;
/**
 * A pen draws on a window. So you first have to create a window (or an object of a subclass of App).
 * <p>A pen has a position on the window, given by an x- and a y-coordinate in pixels. The origin of the
 * coordinate system is the upper left corner of the window, the x-axis points to the right, the y-axis
 * points down. At the beginning the pen is in the upper left corner.</p>
 * <p>A pen also has a direction (rotation): 0&deg; means to the right (east), the angle increases clockwise.</p>
 * <p>The pen can be lowered (down()) or lifted (up()). If the pen is down and moves across the window,
 * it draws a line. If it is up, no line is drawn. A pen has two modes:</p>
 * <ul>
 *   <li><b>Draw mode:</b> The pen draws a black line.</li>
 *   <li><b>Erase mode:</b> The pen draws a line in the background color. So the pen can "erase" its former drawings.</li>
 * </ul>
 * <p>A colored pen with more options (colors, filling) is the class ColoredPen.</p>
 *
 * @author Martin Schulte
 * @version 09.12.2026
 */
public class Pen
{
    protected double x,y;
    protected boolean isUp = true;
    protected double rotation = 0;

    protected Window myWindow;
    protected int currentMode;
    protected Paint lineColor=Color.BLACK;
    protected double lineWidth = 1;
    protected Font font = Font.getDefault();
    // Font settings are stored separately, because Font.getName() returns the name of the font face
    // (e.g. "Arial Bold") and not the family. See setFont(), setFontSize() and setFontStyle().
    protected String fontFamily = Font.getDefault().getFamily();
    protected double fontSize = Font.getDefault().getSize();
    protected boolean fontBold = false;
    protected boolean fontItalic = false;

    protected static final int DRAWINGMODE = 0;
    protected static final int ERASEMODE = 1;

    GraphicsContext g;

    /**
     * Creates a new pen on the default window (see Window.getDefaultWindow()). So you first have
     * to create a window and then the pen.
     */
    public Pen()
    {
        this(Window.topWindow);
    }

    /**
     * Creates a new pen on the specified window.
     *
     * @param pWindow The window for this pen
     */
    public Pen(Window pWindow){
        if(pWindow == null){
            throw new IllegalStateException("jltk: Es gibt noch kein Fenster. Erzeuge zuerst ein Window und danach den Stift.");
        }
        this.myWindow = pWindow;
        this.g = this.myWindow.g();
        this.font = Font.getDefault();
    }

    /**
     * Draws a line from the point (x1|y1) to the point (x2|y2). The line is also drawn when the
     * pen is up. (For internal use)
     */
    private void drawLine(double x1, double y1, double x2, double y2) 
    {
        if (this.g != null)
        {
            // All pens of a window share the same GraphicsContext, so the state of this pen
            // is set together with the drawing on the JavaFX thread.
            Runnable state = this.stateSnapshot();
            GraphicsContext gc = this.g;
            FxThread.run(() -> {
                    state.run();
                    gc.strokeLine(x1, y1, x2, y2);
                });
            this.x = x2;
            this.y = y2;
        }
    }

    /**
     * Sets all properties of this pen (font, colors, line width) for the GraphicsContext of the window.
     * All pens of a window share one GraphicsContext, so this method has to be called before every
     * drawing. Subclasses can override it (see ColoredPen). In erase mode stroke and fill get the
     * background color of the window. (For internal use)
     */
    protected void setState(){
        if(this.g != null){
            FxThread.run(this.stateSnapshot());
        }
    }

    /**
     * Returns an action that sets the current properties of this pen (font, colors, line width,
     * erase mode) for the GraphicsContext. The values are copied now, so later changes of the pen do
     * not influence drawings that are still waiting for the JavaFX thread. In erase mode stroke and
     * fill get the background color of the window. Subclasses can override it (see ColoredPen).
     * (For internal use)
     *
     * @return The action that sets the state
     */
    protected Runnable stateSnapshot(){
        final GraphicsContext gc = this.g;
        final Font stateFont = this.font;
        final boolean erase = (this.currentMode == ERASEMODE);
        final Paint stateColor = erase ? this.myWindow.getColor() : this.lineColor;
        final double stateWidth = erase ? this.lineWidth + 2 : this.lineWidth;
        return () -> {
            gc.setFont(stateFont);
            gc.setStroke(stateColor);
            gc.setFill(stateColor); //else BOLD is not working
            gc.setLineWidth(stateWidth);
        };
    }

    /**
     * Sets the width of the lines drawn by this pen. The default width is 1.
     *
     * @param pWidth The new line width (greater than 0)
     */
    public void setLineWidth(double pWidth){
        if(pWidth > 0){
            this.lineWidth = pWidth;
            this.setState();
        }else{
            System.out.println("jltk: Die Linienbreite muss größer als 0 sein.");
        }
    }

    /**
     * Returns the width of the lines drawn by this pen.
     *
     * @return The line width
     */
    public double getLineWidth(){
        return this.lineWidth;
    }

    /**
     * Pauses the program for the specified number of milliseconds.
     *
     * @param pMilliseconds The duration of the pause in milliseconds
     */
    public void delay(int pMilliseconds){
        try {
            Thread.sleep(pMilliseconds);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }
    
    
    /**
     * Returns the width of the text in the current font of this pen.
     *
     * @param pText The text
     * @return The width of the text in pixels
     */
    public double textWidth(String pText){
        Text text = new Text(pText);
        text.setFont(this.font);
        return text.getBoundsInLocal().getWidth();
    }
    
    /**
     * Returns the height of the text in the current font of this pen.
     *
     * @param pText The text
     * @return The height of the text in pixels
     */
    public double textHeight(String pText){
        Text text = new Text(pText);
        text.setFont(this.font);
        return text.getBoundsInLocal().getHeight();
    }

    /**
     * Moves this pen to the point (pX|pY). If the pen is down, a line is drawn.
     *
     * @param pX The new x-coordinate
     * @param pY The new y-coordinate
     */
    public void setPosition(double pX, double pY){
        this.setState();
        if(!this.isUp){
            this.drawLine(this.x, this.y, pX, pY);
        }else{
            this.x = pX;
            this.y = pY;
        }
    }

    /**
     * Moves this pen in its direction by the specified distance. If the pen is down, a line is drawn.
     * A negative distance moves the pen backwards.
     *
     * @param pDistance The distance in pixels
     */
    public void move(double pDistance){
        this.setState();
        double rotationRad = this.rotation * Math.PI/180;
        double xNew = this.x + pDistance*Math.cos(rotationRad);
        double yNew = this.y + pDistance*Math.sin(rotationRad);
        if(!this.isUp){
            this.drawLine(this.x, this.y, xNew, yNew);
        }else{
            this.x = xNew;
            this.y = yNew;
        }
    }

    /**
     * Sets the direction of this pen. 0 degrees means to the right (east), the angle increases clockwise.
     *
     * @param pAngle The angle in degrees
     * @see #turn(double)
     */
    public void setRotation(double pAngle){
        this.rotation = pAngle%360;
        if(this.rotation <0){
            this.rotation = this.rotation+360;       
        }
    }

    /**
     * Turns this pen by the specified angle.
     *
     * @param pAngle The angle in degrees; positive values turn clockwise
     */
    public void turn(double pAngle){
        this.rotation = this.rotation + pAngle%360;
        if(this.rotation <0){
            this.rotation = this.rotation+360;       
        }
        this.rotation = this.rotation%360;
    }

    /**
     * Turns this pen, so that it faces the point (pX|pY).
     *
     * @param pX The x-coordinate of the point
     * @param pY The y-coordinate of the point
     */
    public void turnTowards(double pX, double pY){
        if(pX != this.x || pY != this.y){
            // atan2 respects the quadrant. Because the y-axis points down, a positive angle
            // means clockwise - exactly the direction used by move().
            this.rotation = Math.toDegrees(Math.atan2(pY - this.y, pX - this.x));
            if(this.rotation < 0){
                this.rotation = this.rotation + 360;
            }
        }
    }

    /**
     * Draws a rectangle with the specified width and height. The position of the pen is the upper left
     * corner. The rectangle is also drawn when the pen is up. The position of the pen does not change.
     *
     * @param pWidth The width of the rectangle
     * @param pHeight The height of the rectangle
     */
    public void drawRect(double pWidth, double pHeight){
        if (this.g != null)
        {
            Runnable state = this.stateSnapshot();
            GraphicsContext gc = this.g;
            double left = this.x, top = this.y;
            FxThread.run(() -> {
                    state.run();
                    gc.strokeRect(left, top, pWidth, pHeight);
                });
        }
    }

    /**
     * Draws a circle with the specified radius. The position of the pen is the center of the circle.
     * The circle is also drawn when the pen is up. The position of the pen does not change.
     *
     * @param pRadius The radius of the circle
     */
    public void drawCircle(double pRadius){
        if (this.g != null)
        {
            Runnable state = this.stateSnapshot();
            GraphicsContext gc = this.g;
            double centerX = this.x, centerY = this.y;
            FxThread.run(() -> {
                    state.run();
                    gc.strokeOval(centerX - pRadius, centerY - pRadius, 2 * pRadius, 2 * pRadius);
                });
        }
    }

    /**
     * Writes the specified text. The current position of the pen is the lower left corner of the text.
     * Afterwards the pen is at the lower right corner of the text, so the next text follows directly.
     *
     * @param pText The text
     */
    public void write(String pText){
        if (this.g != null)
        {
            Text text = new Text(pText);
            text.setFont(this.font);
            //https://stackoverflow.com/questions/13015698/how-to-calculate-the-pixel-width-of-a-string-in-javafx
            Runnable state = this.stateSnapshot();
            GraphicsContext gc = this.g;
            double left = this.x, baseline = this.y;
            boolean erase = (this.currentMode == ERASEMODE);
            Paint textColor = erase ? this.myWindow.getColor() : this.lineColor;
            FxThread.run(() -> {
                    state.run();
                    // The text has the line color (a ColoredPen sets the fill color in its state).
                    gc.setFill(textColor);
                    gc.fillText(pText, left, baseline);
                    if(erase){
                        // The additional outline also covers the antialiased edges of the letters,
                        // otherwise light borders would remain.
                        gc.setLineWidth(1);
                        gc.strokeText(pText, left, baseline);
                    }
                });
            this.x = this.x + text.getLayoutBounds().getWidth();
        }
    }

    /**
     * Writes the specified number (see write(String)).
     *
     * @param pNumber The number
     */
    public void write(double pNumber){
        this.write(""+pNumber);
    }

    /**
     * Writes the specified number (see write(String)).
     *
     * @param pNumber The number
     */
    public void write(int pNumber){
        this.write(""+pNumber);
    }

    /**
     * Writes the specified number (see write(String)).
     *
     * @param pNumber The number
     */
    public void write(long pNumber){
        this.write(""+pNumber);
    }

    /**
     * Writes the specified number (see write(String)).
     *
     * @param pNumber The number
     */
    public void write(float pNumber){
        this.write(""+pNumber);
    }

    /**
     * Writes the specified character (see write(String)).
     *
     * @param pCharacter The character
     */
    public void write(char pCharacter){
        this.write(""+pCharacter);
    }

    /**
     * Lifts the pen up. Now the pen does not draw while moving.
     *
     * @see #move(double)
     * @see #setPosition(double, double)
     */
    public void up(){
        this.isUp = true;
    }

    /**
     * Lowers the pen ("puts it on the paper"). Now the pen draws a line while moving.
     *
     * @see #move(double)
     * @see #setPosition(double, double)
     */
    public void down(){
        this.isUp = false;
    }

    /**
     * Puts the pen into draw mode. In this mode the pen draws a line while moving (if the pen is down).
     *
     * @see #down()
     * @see #up()
     * @see #enableEraseMode()
     */
    public void enableDrawMode() 
    {
        this.currentMode = this.DRAWINGMODE;
        this.setState();
    }

    /**
     * Puts the pen into erase mode. In this mode, the pen erases everything while moving (if the pen
     * is down). Circles, rectangles and texts are erased, too. Erasing means overpainting with the
     * current background color of the window: if the background color is changed later, the erased
     * areas become visible.
     * 
     * @see #down()
     * @see #up()
     * @see #enableDrawMode()
     */
    public void enableEraseMode() 
    {
        this.currentMode = this.ERASEMODE;
        this.setState();
    }
    
    /**
     * Returns true, if the pen is in erase mode, false if it is in draw mode.
     *
     * @return true, if erase mode is enabled
     */
    public boolean isEraseModeEnabled(){
        return this.currentMode == this.ERASEMODE;
    }

    /**
     * Returns the x-coordinate of the current position of the pen.
     *
     * @return The x-coordinate
     */
    public double getX()
    {
        return this.x;
    }

    /**
     * Returns the y-coordinate of the current position of the pen.
     *
     * @return The y-coordinate
     */
    public double getY(){
        return this.y;
    }

    /**
     * Returns the current direction of this pen in degrees (0 to 359). 0 degrees means to the right
     * (east), the angle increases clockwise.
     *
     * @return The direction in degrees
     */
    public double getRotation(){
        return this.rotation;
    }   


    /**
     * Sets the font for write(...). You can use every font installed on the computer, e.g. "Calibri",
     * "Arial", "Times New Roman" or "DejaVu Sans". jltk.util.Misc.printAvailableFontNames() prints all
     * available fonts.
     *
     * @param pFontName The name of the font
     * @see #getFont()
     * @see jltk.util.Misc#printAvailableFontNames()
     */
    public void setFont(String pFontName){
        this.fontFamily = pFontName;
        this.updateFont();
    }

    /**
     * Returns the name of the font, which the pen currently uses.
     *
     * @return The name of the font
     * @see #setFont(String)
     */
    public String getFont(){
        return this.font.getFamily();
    }

    /**
     * Sets the font size.
     *
     * @param pSize The font size
     */
    public void setFontSize(double pSize){
        this.fontSize = pSize;
        this.updateFont();
    }

    /**
     * Returns the current font size of the pen.
     *
     * @return The font size
     * @see #setFontSize(double)
     */
    public double getFontSize(){
        return this.font.getSize();
    }

    
    /**
     * Sets the font style of the pen.
     *
     * @param pBold true for bold text
     * @param pItalic true for italic text
     * @see #write(String)
     */
    public void setFontStyle(boolean pBold, boolean pItalic){
        this.fontBold = pBold;
        this.fontItalic = pItalic;
        this.updateFont();
    }

    /**
     * Creates the font from family, size and style. (For internal use)
     */
    protected void updateFont(){
        this.font = Misc.createFont(this.fontFamily, this.fontSize, this.fontBold, this.fontItalic);
        this.setState();
    }

    /**
     * Sets the default values for this pen. (For internal use)
     */
    protected void setDefault(){
        this.x = 0;
        this.y = 0;
        this.isUp = true;
        this.rotation = 0;
        this.currentMode = this.DRAWINGMODE;
        this.fontFamily = Font.getDefault().getFamily();
        this.fontSize = Font.getDefault().getSize();
        this.fontBold = false;
        this.fontItalic = false;
        this.font = Font.getDefault();
        this.enableDrawMode();
    }

}
