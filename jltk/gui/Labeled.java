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

import javafx.scene.text.*;

/**
 * The abstract class Labeled is the base class of all components with a text (Button, CheckBox,
 * Label, RadioButton). It provides methods to change the text and its font.
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public abstract class Labeled extends Control
{

    javafx.scene.control.Labeled fxLabledComponent;
    protected Font font = Font.getDefault();
    // Font settings are stored separately, because Font.getName() returns the name of the font face
    // (e.g. "Arial Bold") and not the family.
    protected String fontFamily = Font.getDefault().getFamily();
    protected double fontSize = Font.getDefault().getSize();
    protected boolean fontBold = false;
    protected boolean fontItalic = false;

    protected void init(double pLeft, double pTop, double pWidth, double pHeight, jltk.Window pWindow, javafx.scene.control.Labeled pComponent)
    {
        super.init(pLeft, pTop, pWidth, pHeight, pWindow, pComponent);
        this.fxLabledComponent = pComponent;
    }

    /**
     * Constructor for the subclasses.
     */
    protected Labeled()
    {
    }

    /**
     * Sets the text of this component.
     *
     * @param pText The new text
     */
    public void setText(String pText){
        jltk.util.FxThread.run(() -> this.fxLabledComponent.setText(pText));
    }

    /**
     * Returns the text of this component.
     *
     * @return The text
     */
    public String getText(){
        return jltk.util.FxThread.get(() -> this.fxLabledComponent.getText());
    }

    /**
     * Underlines the text (true) or removes the underline (false).
     *
     * @param pUnderline true, if the text should be underlined
     */
    public void setUnderline(boolean pUnderline){
        jltk.util.FxThread.run(() -> this.fxLabledComponent.setUnderline(pUnderline));
    }

    /**
     * Returns true, if the text is underlined.
     *
     * @return true, if the text is underlined
     */
    public boolean isUnderline(){
        return jltk.util.FxThread.get(() -> this.fxLabledComponent.isUnderline());
    }
    
     /**
     * Sets the font style of the text.
     *
     * @param pBold true for bold text
     * @param pItalic true for italic text
     */
    public void setFontStyle(boolean pBold, boolean pItalic){
        jltk.util.FxThread.run(() -> {
            this.fontBold = pBold;
            this.fontItalic = pItalic;
            this.updateFont();
            });
    }

     /**
     * Sets the font family, e.g. "Verdana", "Helvetica", "Times New Roman" or "Comic Sans MS".
     * Which fonts exist depends on the computer: jltk.util.Misc.printAvailableFontNames() prints all
     * available fonts.
     *
     * @param pFontName The font family
     */
    public void setFont(String pFontName){
        jltk.util.FxThread.run(() -> {
            this.fontFamily = pFontName;
            this.updateFont();
            });
    }

    /**
     * Returns the name of the font family (see setFont(String)).
     *
     * @return The font family
     */
    public String getFont(){
        return jltk.util.FxThread.get(() -> this.font.getFamily());
    }

    /**
     * Sets the size of the text.
     *
     * @param pSize The font size
     */
    public void setFontSize(double pSize){
        jltk.util.FxThread.run(() -> {
            this.fontSize = pSize;
            this.updateFont();
            });
    }

    /**
     * Returns the font size.
     *
     * @return The font size
     */
    public double getFontSize(){
        return jltk.util.FxThread.get(() -> this.fxLabledComponent.getFont().getSize());
    }
    
     /**
     * Changes the color of the text to the specified RGB color.
     *
     * @param pRed The red part (between 0 and 1)
     * @param pGreen The green part (between 0 and 1)
     * @param pBlue The blue part (between 0 and 1)
     */
    public void setFontColor(double pRed, double pGreen, double pBlue)
    {
        jltk.util.FxThread.run(() -> {
            javafx.scene.paint.Color lColor = javafx.scene.paint.Color.color(pRed, pGreen, pBlue);
            this.setFontColor(lColor);
            });
    }
    
   
     /**
     * Changes the color of the text.
     *
     * @param pColor The new font color, e.g. javafx.scene.paint.Color.RED
     */
    public void setFontColor(javafx.scene.paint.Color pColor)
    {
        jltk.util.FxThread.run(() -> this.fxLabledComponent.setTextFill(pColor));
    }
    
    /**
     * Changes the color of the text. As parameter you can use the name of a color, e.g. "blue", "red", "lightgreen" or "aliceblue"
     * (all color names of the JavaFX class javafx.scene.paint.Color), or a web color like "#ff8800".
     *
     * @param pColor The new font color
     */
    public void setFontColor(String pColor)
    {
        jltk.util.FxThread.run(() -> {
            try{ 
                javafx.scene.paint.Color lColor = javafx.scene.paint.Color.web(pColor.trim()); // color name or web color like "#ff8800"
                if(lColor != null){
                    this.setFontColor(lColor);
                
                }
            }catch(Exception e){
                System.out.println("jltk: \"" + pColor + "\" ist keine gültige Farbe (setFontColor).");
            }
            });
    }
    
    
     
    /**
     * Aligns the text inside the component: "left", "center" or "right". Other values align the text left.
     *
     * @param pAlignment The alignment: "left", "center" or "right"
     */
    public void setTextAlignment(String pAlignment){
        jltk.util.FxThread.run(() -> {
            javafx.geometry.Pos lAlignment = javafx.geometry.Pos.CENTER_LEFT;
            switch(pAlignment.toLowerCase()){
                case "right": lAlignment = javafx.geometry.Pos.CENTER_RIGHT; break;
                case "center": lAlignment = javafx.geometry.Pos.CENTER; break;
            }
            this.fxLabledComponent.setAlignment(lAlignment);
            });
    }

 

    /**
     * Creates the font from family, size and style and sets it. (For internal use)
     */
    protected void updateFont(){
        this.font = jltk.util.Misc.createFont(this.fontFamily, this.fontSize, this.fontBold, this.fontItalic);
        this.fxLabledComponent.setFont(this.font);
    }
}
