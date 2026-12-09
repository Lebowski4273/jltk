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
 * A password field is a text field, which hides the typed characters (e.g. for passwords).
 * <p>Events (see the set-methods): content changed (setOnContentChanged), selection changed
 * (setOnSelectionChanged), enter pressed (setOnConfirmed).</p>
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public class PasswordField extends TextComponent
{
    protected javafx.scene.control.PasswordField fxPasswordField;
    

    
    /**
     * Creates an empty password field on the default window (see Window.getDefaultWindow()).
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the password field
     * @param pHeight The height of the password field
     */
    public PasswordField(double pLeft, double pTop, double pWidth, double pHeight)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight, ""); //default/first window 
    }
    
    /**
     * Creates a password field with the specified text on the default window (see Window.getDefaultWindow()).
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the password field
     * @param pHeight The height of the password field
     * @param pText The text at the beginning
     */
    public PasswordField(double pLeft, double pTop, double pWidth, double pHeight, String pText)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight, pText); //default/first window 
    }

    /**
     * Creates a password field with the specified text on the specified window.
     *
     * @param pWindow The window, on which the password field is placed
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the password field
     * @param pHeight The height of the password field
     * @param pText The text at the beginning
     */
    public PasswordField(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight, String pText)
    {
        this.fxPasswordField = new javafx.scene.control.PasswordField();
        this.init(pLeft, pTop, pWidth, pHeight, pWindow, this.fxPasswordField);
        this.setContent(pText); 
    }

    public void setContent(String pContent){
        jltk.util.FxThread.run(() -> this.fxPasswordField.setText(pContent));
    }
    
    
    




}

