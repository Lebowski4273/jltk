package jltk.gui;
import jltk.Window; 
import jltk.Component;

/*
This file is part of jltk (java learning toolkit). 
Copyright (C) 2022-2026 Martin Schulte

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

/**
 * The abstract class Control is the base class of all gui elements. Each element has an absolute
 * position, which is defined by its upper left corner.
 * <p>To use a gui element, create a subclass of the class App (<code>public class MyApp extends App {...}</code>).
 * Then create an object of the gui element and pass the position and size to the constructor:</p>
 * <pre>
 * Button myButton = new Button(50, 75, 100, 25, "Hello World");
 * </pre>
 * <p>The button appears on the window of the app. Its upper left corner is at (50|75), its size is 100x25,
 * and it is labeled with "Hello World".</p>
 * <p>For each element you can set methods, which are invoked when an event occurs. For example:</p>
 * <pre>
 * myButton.setOnButtonClicked("myMethod");
 * </pre>
 * <p>Every time the button is clicked, the method <i>myMethod()</i> is invoked. <i>myMethod()</i> must be
 * implemented in your subclass of App.</p>
 * <p>See the documentation of the classes in the package jltk.gui for detailed information.</p>
 *
 * @author M. Schulte
 * @version 10.12.2026
 */
public abstract class Control extends Component
{
    // Set when the component is clicked, reset by clicked()
    protected volatile boolean wasClicked = false;
    protected javafx.scene.control.Control fxControl; // The corresponing node/component from Javafx
    protected javafx.scene.paint.Color color;
    private double width, height;
    /**
     * Constructor for the subclasses.
     */
    protected Control()
    {
    }

    /**
     * Basic initialisation: sets position and size and adds the element to the window. This cannot be
     * done in a constructor, because the subclasses must create their JavaFX component first and
     * call init afterwards. (For internal use)
     *
     * @param pX The x-coordinate of the upper left corner
     * @param pY The y-coordinate of the upper left corner
     * @param pWidth The width of the component
     * @param pHeight The height of the component
     * @param pWindow The window on which the component is placed
     * @param pComponent The corresponding JavaFX component
     */
    protected void init(double pX, double pY, double pWidth, double pHeight, Window pWindow, javafx.scene.control.Control pComponent)
    {
        this.fxControl = pComponent;
        this.myWindow = pWindow;
        super.init(fxControl); // init of Node (focusGained Eventhandler ...)
        this.setPosition(pX, pY);
        this.setSize(pWidth, pHeight);
        this.fxControl.setOpacity(100);
        this.fxControl.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_CLICKED, event -> this.wasClicked = true);
        this.myWindow.addComponent(this.fxControl);
    }

    /**
     * Returns true, if the component was clicked since the last call of this method. With this
     * method a program can ask in a loop, whether the component was clicked (polling, like in the
     * library "Shapes and Sprites"):
     * <pre>
     * while(!button.clicked()){
     *     window.delay(10);
     * }
     * </pre>
     * Instead you can also set an event method, e.g. with setOnButtonClicked(...).
     *
     * @return true, if the component was clicked since the last call
     */
    public boolean clicked(){
        boolean result = this.wasClicked;
        this.wasClicked = false;
        return result;
    }

    /**
     * Sets the width of this component.
     *
     * @param pWidth The new width of this component
     */
    public void setWidth(double pWidth){
        jltk.util.FxThread.run(() -> {
            this.fxControl.setPrefWidth(pWidth);
            this.width= pWidth;
            });
    }
    
      /**
     * Sets the height of this component.
     *
     * @param pHeight The new height of this component
     */
    public void setHeight(double pHeight){
        jltk.util.FxThread.run(() -> {
            this.fxControl.setPrefHeight(pHeight);
            this.height = pHeight;
            });
    }
    
    /**
     * Sets the size of this component.
     *
     * @param pWidth The new width
     * @param pHeight The new height
     */
    public void setSize(double pWidth, double pHeight)
    {
        jltk.util.FxThread.run(() -> {
            this.fxControl.setPrefSize(pWidth, pHeight);
            this.width = pWidth;
            this.height = pHeight;
            });
    }

    /**
     * Changes the background color of this component.
     *
     * @param pColor The new color, e.g. javafx.scene.paint.Color.RED
     */
    public void setColor(javafx.scene.paint.Color pColor)
    {
        jltk.util.FxThread.run(() -> {
            fxControl.setBackground(
                new javafx.scene.layout.Background(
                    new javafx.scene.layout.BackgroundFill(
                        pColor, javafx.scene.layout.CornerRadii.EMPTY, javafx.geometry.Insets.EMPTY
                    )
                )
            );
            this.color = pColor;
            });
    }

    /**
     * Changes the background color of this component to the specified RGB color.
     *
     * @param pRed The red part (between 0 and 1)
     * @param pGreen The green part (between 0 and 1)
     * @param pBlue The blue part (between 0 and 1)
     */
    public void setColor(double pRed, double pGreen, double pBlue)
    {
        jltk.util.FxThread.run(() -> {
            javafx.scene.paint.Color lColor = javafx.scene.paint.Color.color(pRed, pGreen, pBlue);
            this.setColor(lColor);
            });
    }


    /**
     * Changes the background color of this component. As parameter you can use the name of a color, e.g. "blue", "red", "lightgreen" or "aliceblue"
     * (all color names of the JavaFX class javafx.scene.paint.Color), or a web color like "#ff8800".
     *
     * @param pColor The new color
     */
    public void setColor(String pColor){
        jltk.util.FxThread.run(() -> {
            try{ 
                javafx.scene.paint.Color lColor = javafx.scene.paint.Color.web(pColor.trim()); // color name or web color like "#ff8800"
                if(lColor != null){
                    this.setColor(lColor);

                }
            }catch(Exception e){
                System.out.println("jltk: \"" + pColor + "\" ist keine gültige Farbe (setColor).");
            }
            });
    }
    /**
     * Returns the background color of this component.
     *
     * @return The color of the component
     * @see #setColor(String)
     * @see #setColor(javafx.scene.paint.Color)
     * @see #setColor(double,double,double)
     */
    public javafx.scene.paint.Color getColor(){
        return jltk.util.FxThread.get(() -> this.color);
    }

    /**
     * Returns the height of this component.
     *
     * @return The height of the component
     */
    public double getHeight()
    {
        return jltk.util.FxThread.<Double>get(() -> {
            //return this.fxControl.getHeight();
            return (double) (this.height);
            });
    }

    /**
     * Returns the width of this component.
     *
     * @return The width of the component
     */
    public double getWidth()
    {
        return jltk.util.FxThread.<Double>get(() -> {
           // return this.fxControl.getWidth();
           return (double) (this.width);
            });
    }
  

    /**
     * Sets a tooltip for this component. A tooltip is a short text, which is shown when the mouse
     * rests over the component.
     *
     * @param pText The text of the tooltip
     */
    public void setTooltip(String pText)
    {
        jltk.util.FxThread.run(() -> {
            javafx.scene.control.Tooltip t = new javafx.scene.control.Tooltip(pText);
            javafx.scene.control.Tooltip.install(this.fxControl, t);
            });
    }
}
