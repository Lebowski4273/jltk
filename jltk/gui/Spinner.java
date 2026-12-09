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
 * A field with an up and a down arrow to choose a number. Depending on the constructor the spinner
 * has int values (all parameters int) or double values. A spinner can be editable (see setEditable(boolean)).
 * <p>Events (see the set-methods): value changed (setOnChanged).</p>
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public class Spinner extends Control
{
    protected javafx.scene.control.Spinner fxSpinner;
    private javafx.scene.control.Spinner<Double> fxSpinnerDouble;
    private javafx.scene.control.Spinner<Integer> fxSpinnerInteger;
    private String onChanged ="";
    private boolean commitOnFocusLost = false;

    /**
     * Creates a spinner with double values on the default window (see Window.getDefaultWindow()). The value at the beginning is the minimum.
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the spinner
     * @param pHeight The height of the spinner
     * @param pMin The minimum value
     * @param pMax The maximum value
     * @param pStep The step of the arrows
     */
    public Spinner(double pLeft, double pTop, double pWidth, double pHeight, double pMin, double pMax, double pStep)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight, pMin, pMax, pMin, pStep);
    }

    /**
     * Creates a spinner with double values on the default window (see Window.getDefaultWindow()).
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the spinner
     * @param pHeight The height of the spinner
     * @param pMin The minimum value
     * @param pMax The maximum value
     * @param pInitialValue The value at the beginning
     * @param pStep The step of the arrows
     */
    public Spinner(double pLeft, double pTop, double pWidth, double pHeight, double pMin, double pMax, double pInitialValue, double pStep)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight, pMin, pMax, pInitialValue, pStep);
    }

    /**
     * Creates a spinner with double values on the specified window. The value at the beginning is the minimum.
     *
     * @param pWindow The window, on which the spinner is placed
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the spinner
     * @param pHeight The height of the spinner
     * @param pMin The minimum value
     * @param pMax The maximum value
     * @param pStep The step of the arrows
     */
    public Spinner(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight, double pMin, double pMax, double pStep)
    {
        this(pWindow, pLeft, pTop, pWidth, pHeight, pMin, pMax, pMin, pStep);
    }

    /**
     * Creates a spinner with double values on the specified window.
     *
     * @param pWindow The window, on which the spinner is placed
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the spinner
     * @param pHeight The height of the spinner
     * @param pMin The minimum value
     * @param pMax The maximum value
     * @param pInitialValue The value at the beginning
     * @param pStep The step of the arrows
     */
    public Spinner(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight, double pMin, double pMax, double pInitialValue, double pStep)
    {
        this.fxSpinnerDouble = new javafx.scene.control.Spinner<Double>(pMin, pMax, pInitialValue, pStep);
        this.fxSpinner = this.fxSpinnerDouble;
        this.fxSpinner.valueProperty().addListener((observable, oldValue, newValue) ->
                this.runMethodByName(this.onChanged));
        this.init(pLeft, pTop, pWidth, pHeight, pWindow, this.fxSpinner);
    }

    // The same for int values

    /**
     * Creates a spinner with int values on the default window (see Window.getDefaultWindow()). The value at the beginning is the minimum.
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the spinner
     * @param pHeight The height of the spinner
     * @param pMin The minimum value
     * @param pMax The maximum value
     * @param pStep The step of the arrows
     */
    public Spinner(double pLeft, double pTop, double pWidth, double pHeight, int pMin, int pMax, int pStep)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight, pMin, pMax, pMin, pStep);
    }

    /**
     * Creates a spinner with int values on the default window (see Window.getDefaultWindow()).
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the spinner
     * @param pHeight The height of the spinner
     * @param pMin The minimum value
     * @param pMax The maximum value
     * @param pInitialValue The value at the beginning
     * @param pStep The step of the arrows
     */
    public Spinner(double pLeft, double pTop, double pWidth, double pHeight, int pMin, int pMax, int pInitialValue, int pStep)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight, pMin, pMax, pInitialValue, pStep);
    }

    /**
     * Creates a spinner with int values on the specified window. The value at the beginning is the minimum.
     *
     * @param pWindow The window, on which the spinner is placed
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the spinner
     * @param pHeight The height of the spinner
     * @param pMin The minimum value
     * @param pMax The maximum value
     * @param pStep The step of the arrows
     */
    public Spinner(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight, int pMin, int pMax, int pStep)
    {
        this(pWindow, pLeft, pTop, pWidth, pHeight, pMin, pMax, pMin, pStep);
    }

    /**
     * Creates a spinner with int values on the specified window.
     *
     * @param pWindow The window, on which the spinner is placed
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the spinner
     * @param pHeight The height of the spinner
     * @param pMin The minimum value
     * @param pMax The maximum value
     * @param pInitialValue The value at the beginning
     * @param pStep The step of the arrows
     */
    public Spinner(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight, int pMin, int pMax, int pInitialValue, int pStep)
    {
        this.fxSpinnerInteger = new javafx.scene.control.Spinner<Integer>(pMin, pMax, pInitialValue, pStep);
        this.fxSpinner = this.fxSpinnerInteger;
        this.fxSpinner.valueProperty().addListener((observable, oldValue, newValue) ->
                this.runMethodByName(this.onChanged));
        this.init(pLeft, pTop, pWidth, pHeight, pWindow, this.fxSpinner);
    }

    /**
     * Sets the name of the method, which will be invoked, if the value of the spinner changes.
     *
     * @param pMethodName The name of a method without parameters in the subclass of App
     */
    public void setOnChanged(String pMethodName){
        this.onChanged = pMethodName;
    }
    
    
    /**
     * Increases the value by one step (not above the maximum).
     */
    public void increment(){
        jltk.util.FxThread.run(() -> this.fxSpinner.increment());
    }

    /**
     * Increases the value by the given number of steps (not above the maximum).
     *
     * @param pSteps The number of steps
     */
    public void increment(int pSteps){
        jltk.util.FxThread.run(() -> this.fxSpinner.increment(pSteps));
    }

    /**
     * Decreases the value by one step (not below the minimum).
     */
    public void decrement(){
        jltk.util.FxThread.run(() -> this.fxSpinner.decrement());
    }

    /**
     * Decreases the value by the given number of steps (not below the minimum).
     *
     * @param pSteps The number of steps
     */
    public void decrement(int pSteps){
        jltk.util.FxThread.run(() -> this.fxSpinner.decrement(pSteps));
    }

    /**
     * Returns the current value as integer (for double values the decimal places are cut off).
     *
     * @return The current value
     */
    public int getValueAsInteger(){
        return jltk.util.FxThread.<Integer>get(() -> {
            if(this.fxSpinnerInteger != null)
                return this.fxSpinnerInteger.getValue();
            else
                return this.fxSpinnerDouble.getValue().intValue();
            });
    }

    /**
     * Returns the current value as double.
     *
     * @return The current value
     */
    public double getValueAsDouble(){
        return jltk.util.FxThread.<Double>get(() -> {
           if(this.fxSpinnerInteger != null)
                return (double) (this.fxSpinnerInteger.getValue()*1.0);
            else
                return (double) (this.fxSpinnerDouble.getValue());
            });
    }
    
    /**
     * Sets the value of the spinner. Values outside the range of the spinner are set to the
     * minimum or maximum. For a spinner with double values, see setValue(double).
     *
     * @param pValue The new value
     */
    public void setValue(int pValue){
        this.setValue((double) pValue);
    }

    /**
     * Sets the value of the spinner. Values outside the range of the spinner are set to the
     * minimum or maximum. A spinner with int values rounds the value.
     *
     * @param pValue The new value
     */
    public void setValue(double pValue){
        jltk.util.FxThread.run(() -> {
            if(this.fxSpinnerInteger != null){
                javafx.scene.control.SpinnerValueFactory.IntegerSpinnerValueFactory factory =
                    (javafx.scene.control.SpinnerValueFactory.IntegerSpinnerValueFactory) this.fxSpinnerInteger.getValueFactory();
                int value = (int) Math.round(pValue);
                factory.setValue(Math.max(factory.getMin(), Math.min(factory.getMax(), value)));
            }else{
                javafx.scene.control.SpinnerValueFactory.DoubleSpinnerValueFactory factory =
                    (javafx.scene.control.SpinnerValueFactory.DoubleSpinnerValueFactory) this.fxSpinnerDouble.getValueFactory();
                factory.setValue(Math.max(factory.getMin(), Math.min(factory.getMax(), pValue)));
            }
            });
    }

    /**
     * Allows (true) or forbids (false) the user to type a value into the spinner. A typed value is
     * accepted, when the user presses enter or the spinner loses the focus.
     *
     * @param pEditable true, if the user may type a value
     */
    public void setEditable(boolean pEditable){
        jltk.util.FxThread.run(() -> {
            this.fxSpinner.setEditable(pEditable);
            if(pEditable && !this.commitOnFocusLost){
                this.commitOnFocusLost = true;
                // Accept the typed value also when the spinner loses the focus
                this.fxSpinner.focusedProperty().addListener((observable, oldValue, newValue) -> {
                    if(!newValue && this.fxSpinner.isEditable()){
                        this.commitText();
                    }
                });
            }
            });
    }

    /**
     * Takes the typed text as new value. Invalid text is replaced by the current value. (For internal use)
     */
    private void commitText(){
        String text = this.fxSpinner.getEditor().getText().trim().replace(',', '.');
        try{
            this.setValue(Double.parseDouble(text));
        }catch(NumberFormatException e){
            this.fxSpinner.getEditor().setText(String.valueOf(this.fxSpinner.getValue()));
        }
    }

}