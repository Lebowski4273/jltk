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
 * A passwordfield is a special textfield. If you write a text in a password field, the text will
 * mask.
 * 
 * events: confirmed, selectionChanged, contentChanged
 * 
 * @author M. Schulte
 * @version 07.12.2026
 */
public class PasswordField extends TextComponent
{
    protected javafx.scene.control.PasswordField fxPasswordField;
    

    
    /**
     * Creates an empty password field on the specified postion on the default window.
     *
     * @param pLeft The horizontal coordinate
     * @param pTop The vertical coordinate
     * @param pWidth The width of the password field
     * @param pHeight The height of the password field
     */
    public PasswordField(double pLeft, double pTop, double pWidth, double pHeight)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight, ""); //default/first window 
    }
    
    /**
     * Creates an text field on the specified postion on the default window.
     *
     * @param pLeft The horizontal coordinate
     * @param pTop The vertical coordinate
     * @param pWidth The width of the password field
     * @param pHeight The height of the password field
     * @param pText The text of the password field
     */
    public PasswordField(double pLeft, double pTop, double pWidth, double pHeight, String pText)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight, pText); //default/first window 
    }

    /**
     * Creates an text field on the specified postion.
     *
     * @param pLeft The horizontal coordinate
     * @param pTop The vertical coordinate
     * @param pWidth The width of the password field
     * @param pHeight The height of the password field
     * @param pWindow The window, the password field should be placed
     * @param pText The label of the password field
     */
    public PasswordField(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight, String pText)
    {
        this.fxPasswordField = new javafx.scene.control.PasswordField();
        this.init(pLeft, pTop, pWidth, pHeight, pWindow, this.fxPasswordField);
        this.setContent(pText); 
    }

    public void setContent(String pContent){
        this.fxPasswordField.setText(pContent);
    }
    
    
    




}

