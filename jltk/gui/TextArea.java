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
 * A text area for text with several lines.
 * <p>Events (see the set-methods): content changed (setOnContentChanged), selection changed
 * (setOnSelectionChanged), enter pressed (setOnConfirmed).</p>
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public class TextArea extends TextComponent
{
    protected javafx.scene.control.TextArea fxTextArea;

    
    /**
     * Creates an empty text area on the default window (see Window.getDefaultWindow()).
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the text area
     * @param pHeight The height of the text area
     */
    public TextArea(double pLeft, double pTop, double pWidth, double pHeight)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight,""); //default/first window 
    }
    
    /**
     * Creates a text area with the specified text on the default window (see Window.getDefaultWindow()).
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the text area
     * @param pHeight The height of the text area
     * @param pText The text at the beginning
     */
    public TextArea(double pLeft, double pTop, double pWidth, double pHeight, String pText)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight, pText); //default/first window 
    }

    /**
     * Creates a text area with the specified text on the specified window.
     *
     * @param pWindow The window, on which the text area is placed
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the text area
     * @param pHeight The height of the text area
     * @param pText The text at the beginning
     */
    public TextArea(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight, String pText)
    {
        this.fxTextArea = new javafx.scene.control.TextArea();
        this.init(pLeft, pTop, pWidth, pHeight, pWindow, this.fxTextArea);
        this.setContent(pText);
        
    }
    
    
     /**
     * Replaces the content by the elements of the array, each element in a new line
     * (text representation pObject[i].toString()).
     *
     * @param pObject The array
     */
    public void setContent(Object[] pObject){
        jltk.util.FxThread.run(() -> {
            this.clear();
            this.append(pObject);
            });
    }
    
    /**
     * Appends the elements of the array to the content, each element in a new line
     * (text representation pObject[i].toString()).
     *
     * @param pObject The array
     */
    public void append(Object[] pObject){
        jltk.util.FxThread.run(() -> {
            for(Object obj : pObject){
                this.append(obj.toString()+this.newLine);
            }
            });
    }
    
    /**
     * Returns the content as string array: each line of the text area becomes an element of the array.
     *
     * @return The lines of the text area
     */
    public String[] getContentAsStringArray(){
        return jltk.util.FxThread.get(() -> this.getContentAsString().split("\\R", -1));
    }
    
    /**
     * Appends a line break to the content.
     */
    public void newLine(){
        jltk.util.FxThread.run(() -> this.append(this.newLine));
    }
    
    
    /**
     * Enables automatic line breaks, so that long lines fit into the width of the text area.
     */
    public void enableLineBreak(){
        jltk.util.FxThread.run(() -> this.fxTextArea.setWrapText(true));
    }
    
    /**
     * Disables automatic line breaks (default).
     *
     * @see #enableLineBreak()
     */
    public void disableLineBreak(){
        jltk.util.FxThread.run(() -> this.fxTextArea.setWrapText(false));
    }

}

