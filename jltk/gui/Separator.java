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
 * A horizontal or vertical separator line. If the width is greater than the height, the line
 * is horizontal, otherwise vertical. The line is drawn in the middle of the given area.
 * 
 * events: <i>none</i>
 * 
 * @author M. Schulte
 * @version 08.12.2026
 */
public class Separator extends Control
{
    protected javafx.scene.control.Separator fxSeparator;

    /**
     * Creates a separator line on the default window (see Window.getDefaultWindow()).
     *
     * @param pLeft The horizontal coordinate
     * @param pTop The vertical coordinate
     * @param pWidth The width of the separator
     * @param pHeight The height of the separator
     */
    public Separator(double pLeft, double pTop, double pWidth, double pHeight)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight);
    }

    /**
     * Creates a separator line on the specified window.
     *
     * @param pWindow The window, the separator should be placed
     * @param pLeft The horizontal coordinate
     * @param pTop The vertical coordinate
     * @param pWidth The width of the separator
     * @param pHeight The height of the separator
     */
    public Separator(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight)
    {
        if(pWidth > pHeight){
            this.fxSeparator = new javafx.scene.control.Separator(javafx.geometry.Orientation.HORIZONTAL);
        }else{
            this.fxSeparator = new javafx.scene.control.Separator(javafx.geometry.Orientation.VERTICAL);
        }
        this.init(pLeft, pTop, pWidth, pHeight, pWindow, this.fxSeparator);
    }

    /**
     * Creates a separator line on the specified window. The text is not used.
     *
     * @param pWindow The window, the separator should be placed
     * @param pLeft The horizontal coordinate
     * @param pTop The vertical coordinate
     * @param pWidth The width of the separator
     * @param pHeight The height of the separator
     * @param pText Not used
     * @deprecated Use Separator(Window, double, double, double, double) instead.
     */
    @Deprecated
    public Separator(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight, String pText)
    {
        this(pWindow, pLeft, pTop, pWidth, pHeight);
    }
}
