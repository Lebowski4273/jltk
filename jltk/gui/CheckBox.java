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
 * A check box is a small box with a text, which the user can check or uncheck.
 * <p>Events (see the set-methods): selected (setOnSelected), deselected (setOnDeselected).</p>
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public class CheckBox extends Labeled
{
    protected javafx.scene.control.CheckBox fxCheckBox;
    private String onSelected ="";
    private String onDeselected ="";
    
    /**
     * Creates a check box on the default window (see Window.getDefaultWindow()).
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the check box
     * @param pHeight The height of the check box
     * @param pText The text of the check box
     */
    public CheckBox(double pLeft, double pTop, double pWidth, double pHeight, String pText)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight, pText); //default/first window 
    }

     /**
     * Creates a check box on the specified window.
     *
     * @param pWindow The window, on which the check box is placed
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the check box
     * @param pHeight The height of the check box
     * @param pText The text of the check box
     */
    public CheckBox(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight, String pText)
    {
        this.fxCheckBox = new javafx.scene.control.CheckBox();
        this.init(pLeft, pTop, pWidth, pHeight, pWindow, this.fxCheckBox);
        this.setText(pText);
         this.fxCheckBox.setOnAction((event) -> {
            if (this.fxCheckBox.isSelected()) {
                this.runMethodByName(this.onSelected);
            } else {
                this.runMethodByName(this.onDeselected);
            }
        });
    }
    
       
    /**
     * Sets the name of the method, which is invoked when the check box is selected (checked).
     *
     * @param pMethodName The name of a method without parameters in the subclass of App
     */
    public void setOnSelected(String pMethodName){
        this.onSelected = pMethodName;
    }
    
    /**
     * Sets the name of the method, which is invoked when the check box is deselected (unchecked).
     *
     * @param pMethodName The name of a method without parameters in the subclass of App
     */
    public void setOnDeselected(String pMethodName){
        this.onDeselected = pMethodName;
    }

    
    /**
     * Returns true, if the check box is selected (checked).
     *
     * @return true, if the check box is selected
     */
    public boolean isSelected(){
        return jltk.util.FxThread.get(() -> this.fxCheckBox.isSelected());
    }
    
    /**
     * Selects this check box.
     *
     */
    public void select(){
        jltk.util.FxThread.run(() -> this.fxCheckBox.setSelected(true));
    }
    
    /**
     * Deselects this check box.
     *
     */
    public void deselect(){
        jltk.util.FxThread.run(() -> this.fxCheckBox.setSelected(false));
    }
    
    /**
     * Toggles the check box: a selected check box is deselected and vice versa.
     */
    public void toggle(){
        jltk.util.FxThread.run(() -> this.fxCheckBox.fire());
    }
    
}
