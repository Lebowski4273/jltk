package jltk.gui;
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
import jltk.*;

/**
 * A slider to choose a number from a range by moving a knob. If the width is smaller than the height,
 * the slider is vertical.
 * <p>Events (see the set-methods): value changed (setOnChanged).</p>
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public class Slider extends Control
{
    protected javafx.scene.control.Slider fxSlider;
    private String onChanged ="";

    /**
     * Creates a slider on the default window (see Window.getDefaultWindow()).
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the slider
     * @param pHeight The height of the slider
     * @param pMin The minimum value
     * @param pMax The maximum value
     * @param pInitialValue The value at the beginning
     */
    public Slider(double pLeft, double pTop, double pWidth, double pHeight, double pMin, double pMax, double pInitialValue)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight, pMin, pMax, pInitialValue);
    }

    /**
     * Creates a slider on the default window (see Window.getDefaultWindow()).
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the slider
     * @param pHeight The height of the slider
     * @param pMin The minimum value
     * @param pMax The maximum value
     * @param pInitialValue The value at the beginning
     * @param pStep The step for increment() and decrement() (and the arrow keys)
     */
    public Slider(double pLeft, double pTop, double pWidth, double pHeight, double pMin, double pMax, double pInitialValue, double pStep)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight, pMin, pMax, pInitialValue, pStep);
    }

    /**
     * Creates a slider on the specified window.
     *
     * @param pWindow The window, on which the slider is placed
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the slider
     * @param pHeight The height of the slider
     * @param pMin The minimum value
     * @param pMax The maximum value
     * @param pInitialValue The value at the beginning
     */
    public Slider(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight, double pMin, double pMax, double pInitialValue)
    {
        this.fxSlider = new javafx.scene.control.Slider(pMin, pMax, pInitialValue);
        // Vertical or horizontal
        if(pWidth < pHeight){
            this.fxSlider.setOrientation(javafx.geometry.Orientation.VERTICAL);   
        }
        this.fxSlider.valueProperty().addListener((observable, oldValue, newValue) ->
                this.runMethodByName(this.onChanged));
        this.init(pLeft, pTop, pWidth, pHeight, pWindow, this.fxSlider);
    }

    /**
     * Creates a slider on the specified window.
     *
     * @param pWindow The window, on which the slider is placed
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the slider
     * @param pHeight The height of the slider
     * @param pMin The minimum value
     * @param pMax The maximum value
     * @param pInitialValue The value at the beginning
     * @param pStep The step for increment() and decrement() (and the arrow keys)
     */
    public Slider(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight, double pMin, double pMax, double pInitialValue, double pStep)
    {
        this(pWindow, pLeft, pTop, pWidth, pHeight, pMin, pMax, pInitialValue);
        this.fxSlider.setBlockIncrement(pStep);

        
        
    }

    /**
     * Sets the name of the method, which is invoked when the value of the slider changes.
     *
     * @param pMethodName The name of a method without parameters in the subclass of App
     */
    public void setOnChanged(String pMethodName){
        this.onChanged = pMethodName;
    }

    /**
     * Increases the value by one step.
     */
    public void increment(){
        jltk.util.FxThread.run(() -> this.fxSlider.increment());
    }

    /**
     * Decreases the value by one step.
     */
    public void decrement(){
        jltk.util.FxThread.run(() -> this.fxSlider.decrement());
    }

    /**
     * Returns the current value as integer (the decimal places are cut off).
     *
     * @return The current value
     */
    public int getValueAsInteger(){
        return jltk.util.FxThread.get(() -> (int) this.fxSlider.getValue());
    }

    /**
     * Returns the current value.
     *
     * @return The current value
     */
    public double getValueAsDouble(){
        return jltk.util.FxThread.get(() -> this.fxSlider.getValue());
    }

    /**
     * Sets the value of the slider.
     *
     * @param pValue The new value
     */
    public void setValue(double pValue){
        jltk.util.FxThread.run(() -> this.fxSlider.adjustValue(pValue));
    }

    /**
     * Shows tick marks.
     */
    public void showTickMarks(){
        jltk.util.FxThread.run(() -> this.fxSlider.setShowTickMarks(true));
    }

    /**
     * Hides the tick marks.
     */
    public void hideTickMarks(){
        jltk.util.FxThread.run(() -> this.fxSlider.setShowTickMarks(false));
    }

    /**
     * Shows the numbers at the labeled ticks.
     */
    public void showTickLabels(){
        jltk.util.FxThread.run(() -> this.fxSlider.setShowTickLabels(true));
    }

    /**
     * Hides the numbers at the labeled ticks.
     */
    public void hideTickLabels(){
        jltk.util.FxThread.run(() -> this.fxSlider.setShowTickLabels(false));
    }

    /**
     * Sets the distance between two labeled ticks (in units of the slider value).
     *
     * @param pDistance The distance between two labeled ticks
     */
    public void setLabeledTickDistance(double pDistance){
        jltk.util.FxThread.run(() -> this.fxSlider.setMajorTickUnit(pDistance));
    }

    /**
     * Sets the number of unlabeled ticks between two labeled ticks.
     *
     * @param pCount The number of unlabeled ticks
     */
    public void setUnlabeledTickCount(int pCount){
        jltk.util.FxThread.run(() -> this.fxSlider.setMinorTickCount(pCount));
    }

    /**
     * Enables "snap to ticks": the value of the slider is always the value of a tick.
     */
    public void enableSnapping(){
        jltk.util.FxThread.run(() -> this.fxSlider.setSnapToTicks(true));
    }

    /**
     * Disables "snap to ticks": the slider can be moved continuously.
     */
    public void disableSnapping(){
        jltk.util.FxThread.run(() -> this.fxSlider.setSnapToTicks(false));
    }

    /**
     * Sets the distance between two labeled ticks.
     *
     * @param pDistance The distance between two labeled ticks
     * @deprecated Use setLabeledTickDistance(double) instead.
     */
    @Deprecated
    public void setLabledTickDistance(double pDistance){
        this.setLabeledTickDistance(pDistance);
    }

    /**
     * Sets the number of unlabeled ticks between two labeled ticks.
     *
     * @param pCount The number of unlabeled ticks
     * @deprecated Use setUnlabeledTickCount(int) instead.
     */
    @Deprecated
    public void setUnlabledTickCount(int pCount){
        this.setUnlabeledTickCount(pCount);
    }

    /**
     * Enables "snap to ticks".
     *
     * @deprecated Use enableSnapping() instead.
     */
    @Deprecated
    public void enableSnaping(){
        this.enableSnapping();
    }

    /**
     * Disables "snap to ticks".
     *
     * @deprecated Use disableSnapping() instead.
     */
    @Deprecated
    public void disableSnaping(){
        this.disableSnapping();
    }

    /**
     * Sets the minimum value of the slider.
     *
     * @param pMin The minimum value
     */
    public void setMinValue(double pMin){
        jltk.util.FxThread.run(() -> this.fxSlider.setMin(pMin));
    }

    /**
     * Sets the maximum value of the slider.
     *
     * @param pMax The maximum value
     */
    public void setMaxValue(double pMax){
        jltk.util.FxThread.run(() -> this.fxSlider.setMax(pMax));
    }

    /**
     * Returns the minimum value of the slider.
     *
     * @return The minimum value
     */
    public double getMinValue(){
        return jltk.util.FxThread.get(() -> this.fxSlider.getMin());
    }

    /**
     * Returns the maximum value of the slider.
     *
     * @return The maximum value
     */
    public double getMaxValue(){
        return jltk.util.FxThread.get(() -> this.fxSlider.getMax());
    }

}
