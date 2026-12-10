package jltk.gui;
/*
This file is part of jltk (java learning toolkit). 
Copyright (C) 2022-2026 Martin Schulte

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

import javafx.scene.text.*;

/**
 * The abstract class TextComponent is the base class of all components for text input (TextField,
 * TextArea, PasswordField). It provides methods to set and read the content, also as numbers.
 * <p>Events (see the set-methods): content changed (setOnContentChanged), selection changed
 * (setOnSelectionChanged), enter pressed (setOnConfirmed).</p>
 *
 * @author M. Schulte
 * @version 10.12.2026
 */
public abstract class TextComponent extends Control
{
    protected javafx.scene.control.TextInputControl fxTextInputControl;
    protected javafx.scene.paint.Color color;
    protected String onContentChanged = "";
    protected String onSelectionChanged = "";
    protected String onConfirmed = "";
    // Set when enter is pressed, reset by enterPressed()
    protected volatile boolean wasEnterPressed = false;
    // JavaFX text controls always use \n as line separator, on every operating system.
    protected String newLine = "\n";
    protected Font font = Font.getDefault();
    // Font settings are stored separately, because Font.getName() returns the name of the font face
    // (e.g. "Arial Bold") and not the family.
    protected String fontFamily = Font.getDefault().getFamily();
    protected double fontSize = Font.getDefault().getSize();
    protected boolean fontBold = false;
    protected boolean fontItalic = false;

    protected void init(double pLeft, double pTop, double pWidth, double pHeight, jltk.Window pWindow, javafx.scene.control.TextInputControl pComponent)
    {
        this.fxTextInputControl = pComponent;
        super.init(pLeft, pTop, pWidth, pHeight, pWindow, pComponent);
        this.fxTextInputControl.textProperty().addListener((obs, oldText, newText) -> {
                this.runMethodByName(this.onContentChanged);
            });
        // Reacts on every change of the selection: mouse, keyboard (shift + arrow keys, ctrl + a),
        // double click and select methods.
        this.fxTextInputControl.selectionProperty().addListener((obs, oldSelection, newSelection) -> {
                this.runMethodByName(this.onSelectionChanged);
            });
        this.fxTextInputControl.setOnKeyPressed(event -> {
                if( event.getCode() == javafx.scene.input.KeyCode.ENTER ) {
                    this.wasEnterPressed = true;
                    this.runMethodByName(this.onConfirmed);
                }
                });
    }

    /**
     * Constructor for the subclasses.
     */
    protected TextComponent()
    {
    }

    /**
     * Returns true, if the user pressed enter in this component since the last call of this
     * method. With this method a program can ask in a loop, whether the input is finished
     * (polling, like in the library "Shapes and Sprites"):
     * <pre>
     * while(!textField.enterPressed()){
     *     window.delay(10);
     * }
     * String name = textField.getText();
     * </pre>
     * Instead you can also set an event method with setOnConfirmed(...).
     *
     * @return true, if enter was pressed since the last call
     */
    public boolean enterPressed(){
        boolean result = this.wasEnterPressed;
        this.wasEnterPressed = false;
        return result;
    }

    /**
     * Returns the content as string. Same as getContentAsString().
     *
     * @return The content
     */
    public String getText(){
        return this.getContentAsString();
    }

    /**
     * Replaces the content by the specified text.
     *
     * @param pText The new text
     */
    public void setContent(String pText){
        jltk.util.FxThread.run(() -> this.fxTextInputControl.setText(pText));
    }

    /**
     * Replaces the content by the specified character.
     *
     * @param pChar The new character
     */
    public void setContent(char pChar)
    {
        jltk.util.FxThread.run(() -> this.setContent("" + pChar));
    }

    /**
     * Replaces the content by the specified number.
     *
     * @param pNumber The new number
     */
    public void setContent(int pNumber)
    {
        jltk.util.FxThread.run(() -> this.setContent("" + pNumber));
    }

    /**
     * Replaces the content by the specified number.
     *
     * @param pNumber The new number
     */
    public void setContent(long pNumber)
    {
        jltk.util.FxThread.run(() -> this.setContent("" + pNumber));
    }

    /**
     * Replaces the content by the specified number.
     *
     * @param pNumber The new number
     */
    public void setContent(double pNumber)
    {
        jltk.util.FxThread.run(() -> this.setContent("" + pNumber));
    }

    /**
     * Replaces the content by the specified number.
     *
     * @param pNumber The new number
     */
    public void setContent(float pNumber)
    {
        jltk.util.FxThread.run(() -> this.setContent("" + pNumber));
    }
    
    /**
     * Replaces the content by the text representation of the object (pObject.toString()).
     *
     * @param pObject The object
     */
    public void setContent(Object pObject)
    {
        jltk.util.FxThread.run(() -> this.setContent(pObject.toString()));
    }

    /**
     * Appends the text to the end of the content.
     *
     * @param pText The text to be appended
     */
    public void append(String pText){
        jltk.util.FxThread.run(() -> this.fxTextInputControl.appendText(pText));
    }

    /**
     * Appends the character to the end of the content.
     *
     * @param pChar The character to be appended
     */
    public void append(char pChar){
        jltk.util.FxThread.run(() -> this.fxTextInputControl.appendText(""+pChar));
    }

    /**
     * Appends the number to the end of the content.
     *
     * @param pNumber The number to be appended
     */
    public void append(int pNumber){
        jltk.util.FxThread.run(() -> this.fxTextInputControl.appendText(""+pNumber));
    }

    /**
     * Appends the number to the end of the content.
     *
     * @param pNumber The number to be appended
     */
    public void append(long pNumber){
        jltk.util.FxThread.run(() -> this.fxTextInputControl.appendText(""+pNumber));
    }

    /**
     * Appends the number to the end of the content.
     *
     * @param pNumber The number to be appended
     */
    public void append(double pNumber){
        jltk.util.FxThread.run(() -> this.fxTextInputControl.appendText(""+pNumber));
    }

    /**
     * Appends the number to the end of the content.
     *
     * @param pNumber The number to be appended
     */
    public void append(float pNumber){
        jltk.util.FxThread.run(() -> this.fxTextInputControl.appendText(""+pNumber));
    }
    
    /**
     * Appends the text representation of the object (pObject.toString()) to the end of the content.
     *
     * @param pObject The object to be appended
     */
    public void append(Object pObject){
        jltk.util.FxThread.run(() -> this.fxTextInputControl.appendText(pObject.toString()));
    }

    /**
     * Returns the content without spaces at the beginning and the end. For decimal numbers
     * a comma is replaced by a point (e.g. "3,5" becomes "3.5"). (For internal use)
     *
     * @param pDecimal true for decimal numbers (double, float)
     * @return The prepared content
     */
    private String numberText(boolean pDecimal){
        String text = this.getContentAsString();
        if(text == null){
            return "";
        }
        text = text.trim();
        return pDecimal ? text.replace(',', '.') : text;
    }

    /**
     * Checks, if the content of this text component is an integer (int). Spaces at the beginning
     * and the end are ignored.
     *
     * @return true, if the content is an integer
     */
    public boolean contentIsInteger()
    {
        try{
            Integer.parseInt(this.numberText(false));
            return true;
        }catch(NumberFormatException e){
            return false;
        }
    }

    /**
     * Checks, if the content of this text component is a long integer (long). Spaces at the
     * beginning and the end are ignored.
     *
     * @return true, if the content is a long integer
     */
    public boolean contentIsLongInteger()
    {
        try{
            Long.parseLong(this.numberText(false));
            return true;
        }catch(NumberFormatException e){
            return false;
        }
    }

    /**
     * Checks, if the content of this text component is a decimal number (double). Spaces at the
     * beginning and the end are ignored, a decimal comma is allowed (e.g. "3,5").
     *
     * @return true, if the content is a double
     */
    public boolean contentIsDouble()
    {
        try{
            Double.parseDouble(this.numberText(true));
            return true;
        }catch(NumberFormatException e){
            return false;
        }
    }

    /**
     * Checks, if the content of this text component is a decimal number (float). Spaces at the
     * beginning and the end are ignored, a decimal comma is allowed (e.g. "3,5").
     *
     * @return true, if the content is a float
     */
    public boolean contentIsFloat()
    {
        try{
            Float.parseFloat(this.numberText(true));
            return true;
        }catch(NumberFormatException e){
            return false;
        }
    }

    /**
     * Removes the whole content.
     */
    public void clear(){
        jltk.util.FxThread.run(() -> this.fxTextInputControl.setText(""));
    }

    /**
     * Returns the selected text.
     *
     * @return The selected text (empty, if nothing is selected)
     */
    public String getSelectedText(){
        return jltk.util.FxThread.get(() -> this.fxTextInputControl.getSelectedText());
    }

    /**
     * Selects the whole text.
     */
    public void selectAll(){
        jltk.util.FxThread.run(() -> this.fxTextInputControl.selectAll());
    }

    /**
     * Selects the characters from index pStart to index pEnd (both included). The first character
     * has the index 0, so select(0, 2) selects the first three characters (see getSelectionStart()
     * and getSelectionEnd()). Indices outside the text are adjusted to the text.
     *
     * @param pStart The index of the first selected character
     * @param pEnd The index of the last selected character
     */
    public void select(int pStart, int pEnd){
        jltk.util.FxThread.run(() -> {
            int length = this.fxTextInputControl.getLength();
            int start = Math.max(0, Math.min(length, pStart));
            int end = Math.max(start, Math.min(length, pEnd + 1));
            this.fxTextInputControl.selectRange(start, end);
        });
    }

    /**
     * Removes the selection. The text does not change.
     */
    public void deselect(){
        jltk.util.FxThread.run(() -> this.fxTextInputControl.deselect());
    }

    /**
     * Returns the number of characters in this text component.
     *
     * @return The number of characters
     */
    public int getLength(){
        return jltk.util.FxThread.get(() -> this.fxTextInputControl.getLength());
    }

    /**
     * Returns the index of the first selected character. The first character of the text has the index 0.
     *
     * @return The index of the first selected character
     */
    public int getSelectionStart(){
        return jltk.util.FxThread.get(() -> this.fxTextInputControl.getSelection().getStart());
    }

    /**
     * Returns the index of the last selected character. If no text is selected, the
     * returned value is smaller than getSelectionStart().
     *
     * @return The index of the last selected character
     */
    public int getSelectionEnd(){
        return jltk.util.FxThread.get(() -> this.fxTextInputControl.getSelection().getEnd()-1);
    }

    /**
     * The user can change the text (default).
     */
    public void enableEdit(){
        jltk.util.FxThread.run(() -> this.fxTextInputControl.setEditable(true));
    }
    
    /**
     * The user cannot change the text (read-only). The program can still change it.
     */
    public void disableEdit(){
        jltk.util.FxThread.run(() -> this.fxTextInputControl.setEditable(false));
    }

    /**
     * Returns true, if the user can change the text.
     *
     * @return true, if the text component is editable
     */
    public boolean isEditable(){
        return jltk.util.FxThread.get(() -> this.fxTextInputControl.isEditable());
    }

    /**
     * Returns the content as string.
     *
     * @return The content
     */
    public String getContentAsString(){
        return jltk.util.FxThread.get(() -> this.fxTextInputControl.getText());
    }

    /**
     * Returns the content of the text component as integer (int). Spaces at the beginning and
     * the end are ignored.
     *
     * @return The content of the text component as integer
     * @throws NumberFormatException If the content is not an integer (see contentIsInteger())
     */
    public int getContentAsInteger()
    {
        String text = this.numberText(false);
        try{
            return Integer.parseInt(text);
        }catch(NumberFormatException e){
            throw new NumberFormatException("jltk: \"" + text + "\" ist keine ganze Zahl (int).");
        }
    }

    /**
     * Returns the content of the text component as long integer (long). Spaces at the beginning
     * and the end are ignored.
     *
     * @return The content of the text component as long
     * @throws NumberFormatException If the content is not a long integer (see contentIsLongInteger())
     */
    public long getContentAsLongInteger()
    {
        String text = this.numberText(false);
        try{
            return Long.parseLong(text);
        }catch(NumberFormatException e){
            throw new NumberFormatException("jltk: \"" + text + "\" ist keine ganze Zahl (long).");
        }
    }

    /**
     * Returns the content of the text component as decimal number (double). Spaces at the
     * beginning and the end are ignored, a decimal comma is allowed (e.g. "3,5").
     *
     * @return The content of the text component as double
     * @throws NumberFormatException If the content is not a number (see contentIsDouble())
     */
    public double getContentAsDouble()
    {
        String text = this.numberText(true);
        try{
            return Double.parseDouble(text);
        }catch(NumberFormatException e){
            throw new NumberFormatException("jltk: \"" + text + "\" ist keine Zahl (double).");
        }
    }

    /**
     * Returns the content of the text component as decimal number (float). Spaces at the
     * beginning and the end are ignored, a decimal comma is allowed (e.g. "3,5").
     *
     * @return The content of the text component as float
     * @throws NumberFormatException If the content is not a number (see contentIsFloat())
     */
    public float getContentAsFloat()
    {
        String text = this.numberText(true);
        try{
            return Float.parseFloat(text);
        }catch(NumberFormatException e){
            throw new NumberFormatException("jltk: \"" + text + "\" ist keine Zahl (float).");
        }
    }

    /**
     * Changes the color of the text.
     *
     * @param pColor The new font color, e.g. javafx.scene.paint.Color.RED
     */
    public void setFontColor(javafx.scene.paint.Color pColor){
        jltk.util.FxThread.run(() -> {
            this.fxTextInputControl.setStyle("-fx-text-fill: "+pColor.toString()+";");
            });
    }

    /**
     * Changes the color of the text. As parameter you can use the name of a color, e.g. "blue", "red", "lightgreen" or "aliceblue"
     * (all color names of the JavaFX class javafx.scene.paint.Color), or a web color like "#ff8800".
     *
     * @param pColor The new font color
     */
    public void setFontColor(String pColor){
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
     * Sets the font family, e.g. "Verdana", "Helvetica", "Times New Roman" or "Comic Sans MS".
     * Which fonts exist depends on the computer: jltk.util.Misc.printAvailableFontNames() prints all
     * available fonts.
     *
     * @param pFontName The font family
     */
    public void setFont(String pFontName)
    {
        jltk.util.FxThread.run(() -> {
            this.fontFamily = pFontName;
            this.updateFont();
            });
    }

    /**
     * Returns the name of the font family (see setFont(String)).
     *
     * @return The font family
     * @see #setFont(String)
     * @see jltk.util.Misc#printAvailableFontNames()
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
        return jltk.util.FxThread.get(() -> this.font.getSize());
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
     * Sets the name of the method, which is invoked when the user presses enter in this component.
     *
     * @param pMethodName The name of a method without parameters in the subclass of App
     */
    public void setOnConfirmed(String pMethodName){
        this.onConfirmed = pMethodName;
    }    
    
    /**
     * Sets the name of the method, which is invoked when the content changes (by the user or by
     * the program).
     *
     * @param pMethodName The name of a method without parameters in the subclass of App
     */
    public void setOnContentChanged(String pMethodName){
        this.onContentChanged = pMethodName;
    }

    /**
     * Sets the name of the method, which is invoked when the selection changes (by the mouse,
     * the keyboard or the program).
     *
     * @param pMethodName The name of a method without parameters in the subclass of App
     */
    public void setOnSelectionChanged(String pMethodName){
        this.onSelectionChanged = pMethodName;
    }
    /**
     * Creates the font from family, size and style and sets it. (For internal use)
     */
    protected void updateFont(){
        this.font = jltk.util.Misc.createFont(this.fontFamily, this.fontSize, this.fontBold, this.fontItalic);
        this.fxTextInputControl.setFont(this.font);
    }
}
