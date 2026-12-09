package jltk.gui;
import jltk.*;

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

/**
 * A button, which can be clicked. You can specify a method, which is invoked when the button is clicked:
 * <pre>
 * Button start = new Button(10, 10, 100, 25, "Start");
 * start.setOnButtonClicked("startGame");
 * </pre>
 * <p>Events (see the set-methods): clicked (setOnButtonClicked).</p>
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public class Button extends Labeled
{
    protected javafx.scene.control.Button fxButton;
    private String onButtonClicked ="";
    
    /**
     * Creates a button on the default window (see Window.getDefaultWindow()).
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the button
     * @param pHeight The height of the button
     * @param pText The text of the button
     */
    public Button(double pLeft, double pTop, double pWidth, double pHeight, String pText)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight, pText); //default/first window 
    }

    /**
     * Creates a button on the specified window.
     *
     * @param pWindow The window, on which the button is placed
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the button
     * @param pHeight The height of the button
     * @param pText The text of the button
     */
    public Button(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight, String pText)
    {
        this.fxButton = new javafx.scene.control.Button();
        this.init(pLeft, pTop, pWidth, pHeight, pWindow, this.fxButton);
        this.fxButton.setOnAction((event) -> {
                this.runMethodByName(this.onButtonClicked);
            });
        this.setText(pText);
    }
    
    
    /**
     * Sets the name of the method, which is invoked when the button is clicked.
     *
     * @param pMethodName The name of a method without parameters in the subclass of App
     */
    public void setOnButtonClicked(String pMethodName){
        this.onButtonClicked = pMethodName;
    }
    
}
