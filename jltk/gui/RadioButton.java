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
 * A radio button can be selected or deselected. If you put several radio buttons into a
 * RadioButtonGroup, only one of them can be selected at a time.
 * <p>Events (see the set-methods): clicked (setOnRadiobuttonClicked), selected (setOnSelected),
 * deselected (setOnDeselected).</p>
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public class RadioButton extends Labeled
{
    protected javafx.scene.control.RadioButton fxRadioButton;
    private String onSelected ="";
    private String onDeselected ="";
    private String onRadiobuttonClicked ="";
    
    /**
     * Creates a radio button on the default window (see Window.getDefaultWindow()).
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the radio button
     * @param pHeight The height of the radio button
     * @param pText The text of the radio button
     */
    public RadioButton(double pLeft, double pTop, double pWidth, double pHeight, String pText)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight, pText); //default/first window 
    }

     /**
     * Creates a radio button on the specified window.
     *
     * @param pWindow The window, on which the radio button is placed
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the radio button
     * @param pHeight The height of the radio button
     * @param pText The text of the radio button
     */
    public RadioButton(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight, String pText)
    {
        this.fxRadioButton = new javafx.scene.control.RadioButton();
        this.init(pLeft, pTop, pWidth, pHeight, pWindow, this.fxRadioButton);
        this.setText(pText);
        // The selected property also changes, if another radio button of the group is selected
        // or select()/deselect() is called. An ActionEvent only occurs when the user clicks.
        this.fxRadioButton.selectedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                this.runMethodByName(this.onSelected);
            } else {
                this.runMethodByName(this.onDeselected);
            }
        });
        this.fxRadioButton.setOnAction((event) -> {
            this.runMethodByName(this.onRadiobuttonClicked);
        });
    }
    
       
    /**
     * Sets the name of the method, which is invoked when the radio button is selected.
     *
     * @param pMethodName The name of a method without parameters in the subclass of App
     */
    public void setOnSelected(String pMethodName){
        this.onSelected = pMethodName;
    }
    
    /**
     * Sets the name of the method, which is invoked when the radio button is deselected. This also happens, when
     * another radio button of the same group is selected.
     *
     * @param pMethodName The name of a method without parameters in the subclass of App
     */
    public void setOnDeselected(String pMethodName){
        this.onDeselected = pMethodName;
    }
    
    /**
     * Sets the name of the method, which is invoked when the radio button is clicked.
     *
     * @param pMethodName The name of a method without parameters in the subclass of App
     */
    public void setOnRadiobuttonClicked(String pMethodName){
        this.onRadiobuttonClicked = pMethodName;
    }

    
    /**
     * Returns true, if the radio button is selected.
     *
     * @return true, if the radio button is selected
     */
    public boolean isSelected(){
        return jltk.util.FxThread.get(() -> this.fxRadioButton.isSelected());
    }
    
    /**
     * Selects this radio button.
     *
     */
    public void select(){
        jltk.util.FxThread.run(() -> this.fxRadioButton.setSelected(true));
    }
    
    /**
     * Deselects this radio button.
     *
     */
    public void deselect(){
        jltk.util.FxThread.run(() -> this.fxRadioButton.setSelected(false));
    }
    
    /**
     * Toggles the radio button (changes the state). A selected radio button
     * is deselected, a deselected radio button is selected.
     *
     */
    public void toggle(){
        jltk.util.FxThread.run(() -> this.fxRadioButton.setSelected(!this.fxRadioButton.isSelected()));
    }
    
}
