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
 * A bar, which shows the progress of a task (e.g. a download or a countdown).
 * <p>Events: <i>none</i></p>
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public class ProgressBar extends Control
{
    protected javafx.scene.control.ProgressBar fxProgressBar;
    private double min, max, value;

    /**
     * Creates a progress bar with the range 0 to 1 on the default window (see Window.getDefaultWindow()).
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the progress bar
     * @param pHeight The height of the progress bar
     */
    public ProgressBar(double pLeft, double pTop, double pWidth, double pHeight)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight, 0, 1);
    }

    /**
     * Creates a progress bar on the default window (see Window.getDefaultWindow()).
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the progress bar
     * @param pHeight The height of the progress bar
     * @param pMin The value for an empty bar
     * @param pMax The value for a full bar
     */
    public ProgressBar(double pLeft, double pTop, double pWidth, double pHeight, double pMin, double pMax)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight, pMin, pMax);
    }

    /**
     * Creates a progress bar on the specified window.
     *
     * @param pWindow The window, on which the progress bar is placed
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the progress bar
     * @param pHeight The height of the progress bar
     * @param pMin The value for an empty bar
     * @param pMax The value for a full bar
     */
    public ProgressBar(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight, double pMin, double pMax)
    {
        this.fxProgressBar = new javafx.scene.control.ProgressBar(0);
        this.min = pMin;
        this.max = pMax;
        this.init(pLeft, pTop, pWidth, pHeight, pWindow, this.fxProgressBar);
    }

    /**
     * Increases the value by pValue (not above the maximum).
     *
     * @param pValue The amount to add
     */
    public void increment(double pValue){
        jltk.util.FxThread.run(() -> this.setValue(this.getValue()+pValue));
    }

    /**
     * Decreases the value by pValue (not below the minimum).
     *
     * @param pValue The amount to subtract
     */
    public void decrement(double pValue){
        jltk.util.FxThread.run(() -> this.setValue(this.getValue()-pValue));
    }

    /**
     * Returns the current value.
     *
     * @return The current value
     */
    public double getValue(){
        return jltk.util.FxThread.get(() -> value);
    }

    /**
     * Sets the value. Values below the minimum are set to the minimum, values above the maximum to the maximum.
     *
     * @param pValue The new value
     */
    public void setValue(double pValue){
        this.value = Math.max(this.min, Math.min(this.max, pValue));
        double progress = this.mapValue(this.value);
        javafx.application.Platform.runLater(() ->this.fxProgressBar.setProgress(progress));
    }

    /**
     * Sets the value for an empty bar.
     *
     * @param pMin The minimum value
     */
    public void setMinValue(double pMin){
        jltk.util.FxThread.run(() -> this.min = pMin);
    }

    /**
     * Sets the value for a full bar.
     *
     * @param pMax The maximum value
     */
    public void setMaxValue(double pMax){
        jltk.util.FxThread.run(() -> this.max = pMax);
    }

    /**
     * Returns the value for an empty bar.
     *
     * @return The minimum value
     */
    public double getMinValue(){
        return jltk.util.FxThread.get(() -> this.min);
    }

    /**
     * Returns the value for a full bar.
     *
     * @return The maximum value
     */
    public double getMaxValue(){
        return jltk.util.FxThread.get(() -> this.max);
    }

    /**
     * Maps a value between minimum and maximum to the corresponding value between 0 and 1. (For internal use)
     */
    private double mapValue(double pValue){
        if(this.max <= this.min){
            return 0;
        }
        if(pValue < this.min){
            return 0;
        }
        if(pValue > this.max){
            return 1;
        }
        return 1.0*(pValue-this.min)/(this.max-this.min);
    }

}
