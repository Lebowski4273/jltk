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
 * A circular control which is used for indicating progress. A new progress indicator shows
 * an endless animation (see start()). With setValue(double) it shows a progress between 0 and 1.
 * 
 * @author M. Schulte
 * @version 08.12.2026
 */
public class ProgressIndicator extends Control
{
    protected javafx.scene.control.ProgressIndicator fxProgressIndicator;

    /**
     * Creates the progress indicator on the specified postion. 
     *
     * @param pLeft The horizontal coordinate
     * @param pTop The vertical coordinate
     * @param pWidth The width of the progress indicator
     * @param pHeight The height of the progress indicator
     */
    public ProgressIndicator(double pLeft, double pTop, double pWidth, double pHeight)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight);
    }

    /**
     * Creates the progress indicator at the specified position
     *
     * @param pWindow The window, the progress indicator should be placed
     * @param pLeft The horizontal coordinate
     * @param pTop The vertical coordinate
     * @param pWidth The width of the progress indicator
     * @param pHeight The height of the progress indicator
     */
    public ProgressIndicator(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight)
    {
        this.fxProgressIndicator = new javafx.scene.control.ProgressIndicator();
        this.init(pLeft, pTop, pWidth, pHeight, pWindow, this.fxProgressIndicator);
    }

    /**
     * Shows an endless animation (spinning circle). Use it, if you do not know how long a task
     * takes. The animation runs until setValue(...) or stop() is called.
     */
    public void start(){
        jltk.util.FxThread.run(() -> this.fxProgressIndicator.setProgress(javafx.scene.control.ProgressIndicator.INDETERMINATE_PROGRESS));
    }

    /**
     * Stops the endless animation and shows an empty progress indicator (value 0).
     */
    public void stop(){
        jltk.util.FxThread.run(() -> this.fxProgressIndicator.setProgress(0));
    }

    /**
     * Returns true, if the endless animation is running (see start()).
     *
     * @return true, if the animation is running
     */
    public boolean isRunning(){
        return jltk.util.FxThread.get(() -> this.fxProgressIndicator.isIndeterminate());
    }

    /**
     * Sets the progress: 0 means nothing done, 1 means finished (100 %). Values below 0 are
     * set to 0, values above 1 are set to 1. An endless animation stops.
     *
     * @param pValue The progress between 0 and 1
     */
    public void setValue(double pValue){
        double value = Math.max(0, Math.min(1, pValue));
        jltk.util.FxThread.run(() -> this.fxProgressIndicator.setProgress(value));
    }

    /**
     * Returns the progress between 0 (nothing done) and 1 (finished). During the endless
     * animation -1 is returned.
     *
     * @return The progress between 0 and 1, or -1
     */
    public double getValue(){
        return jltk.util.FxThread.get(() -> this.fxProgressIndicator.getProgress());
    }

}
