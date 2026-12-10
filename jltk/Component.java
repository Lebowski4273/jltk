package jltk;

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

import jltk.util.FxThread;
import javafx.scene.Node;

/**
 * The abstract class Component is the base class for all gui elements that can be put on a
 * window (see package jltk.gui). Each component has a position (upper left corner), can be shown,
 * hidden, activated and deactivated, and can invoke a method when it gets or loses the focus.
 * <p>
 * Event methods (e.g. setOnFocusGained("myMethod")) must be public or protected methods without
 * parameters in the subclass of App (or one of its superclasses).
 * </p>
 * <p>
 * All methods can be called from every thread (e.g. from the main thread in BlueJ or from an event
 * method). Changes are executed on the JavaFX application thread.
 * </p>
 *
 * @author M. Schulte
 * @version 10.12.2026
 */
public abstract class Component
{
    /** The JavaFX node, which represents this component on the window. */
    public Node fxNode;
    protected String onFocusLost = "";
    protected String onFocusGained = "";
    protected volatile boolean hasFocus = false;
    protected Window myWindow;

    /**
     * Constructor for the subclasses.
     */
    protected Component()
    {
    }

    /**
     * Basic initialisation for every component which can be placed on a window.
     *
     * @param pNode The node, which represents this component on the window
     */
    protected void init(Node pNode){
        this.fxNode = pNode;
        this.fxNode.focusedProperty().addListener((observable, oldValue, newValue) -> {
                this.hasFocus = newValue;
                if(newValue){
                    this.runMethodByName(this.onFocusGained);
                }else{
                    this.runMethodByName(this.onFocusLost);
                }
            });
    }

    /**
     * Sets the name of the method, which will be invoked, if this component gets the focus.
     *
     * @param pMethod The name of a method without parameters in the subclass of App
     */
    public void setOnFocusGained(String pMethod)
    {
        this.onFocusGained = pMethod;
    }

    /**
     * Sets the name of the method, which will be invoked, if this component loses the focus.
     *
     * @param pMethod The name of a method without parameters in the subclass of App
     */
    public void setOnFocusLost(String pMethod)
    {
        this.onFocusLost = pMethod;
    }

    /**
     * Runs the method pMethodname of the app (the object of the subclass of App) of the window
     * of this component. If the window has no app, the last created app (App.theApp) is used.
     * The method must not have parameters. It is searched in the class of the app and all its
     * superclasses. If there is no app or no such method, a short message is printed. If the method
     * throws an exception, the exception is printed. (For internal use)
     *
     * @param pMethodname The name of the method
     */
    protected void runMethodByName(String pMethodname){
        if(pMethodname == null || pMethodname.isEmpty()){
            return;
        }
        // The app of the window of this component, otherwise the last created app
        App app = (this.myWindow != null && this.myWindow.appInstance != null) ? this.myWindow.appInstance : App.theApp;
        if(app == null){
            System.out.println("jltk: Die Methode \"" + pMethodname + "\" kann nicht aufgerufen werden. "
                + "Ereignismethoden müssen in einer Unterklasse von App stehen.");
            return;
        }
        java.lang.reflect.Method method = findMethod(app.getClass(), pMethodname);
        if(method == null){
            System.out.println("jltk: In der Klasse " + app.getClass().getSimpleName() + " gibt es keine Methode "
                + pMethodname + "() ohne Parameter (aufgerufen von " + this.getClass().getSimpleName() + ").");
            return;
        }
        try{
            method.setAccessible(true);
            method.invoke(app);
        }
        catch(java.lang.reflect.InvocationTargetException e){
            // The method itself threw an exception: show it like BlueJ would do.
            System.out.println("jltk: Fehler in der Methode " + pMethodname + "():");
            e.getTargetException().printStackTrace(System.out);
            System.out.flush();
        }
        catch(Exception e){
            System.out.println("jltk: Die Methode " + pMethodname + "() kann nicht aufgerufen werden: " + e);
        }
    }

    /**
     * Searches a method without parameters in pClass and its superclasses (up to App).
     * Returns null, if there is no such method. (For internal use)
     */
    private static java.lang.reflect.Method findMethod(Class<?> pClass, String pMethodname){
        for(Class<?> c = pClass; c != null && c != App.class && c != Object.class; c = c.getSuperclass()){
            try{
                return c.getDeclaredMethod(pMethodname);
            }
            catch(NoSuchMethodException e){
                // search in the superclass
            }
        }
        return null;
    }

    /**
     * Moves this component in front of all other components of the window.
     */
    public void toFront(){
        FxThread.run(() -> this.fxNode.toFront());
    }

    /**
     * Moves this component behind all other components of the window. It is still shown in front
     * of the drawings of a pen.
     */
    public void toBack(){
        FxThread.run(() -> {
            this.fxNode.toBack();
            if(this.myWindow != null && this.myWindow.canvas != null){
                this.myWindow.canvas.toBack(); // the drawings of the pens stay in the background
            }
        });
    }

    /**
     * Hides this component.
     */
    public void hide(){
        FxThread.run(() -> this.fxNode.setVisible(false));
    }

    /**
     * Shows this component, if it was hidden.
     */
    public void show(){
        FxThread.run(() -> this.fxNode.setVisible(true));
    }

    /**
     * Returns true, if the component is visible.
     *
     * @return true, if the component is visible
     */
    public boolean isVisible(){
        return FxThread.get(() -> this.fxNode.isVisible());
    }

    /**
     * Hides (true) or shows (false) this component. Same as hide() and show(), with the name used
     * in the library "Shapes and Sprites".
     *
     * @param pHidden true to hide the component, false to show it
     */
    public void setHidden(boolean pHidden){
        if(pHidden){
            this.hide();
        }else{
            this.show();
        }
    }

    /**
     * Returns true, if the component is hidden. The opposite of isVisible(), with the name used
     * in the library "Shapes and Sprites".
     *
     * @return true, if the component is hidden
     */
    public boolean getHidden(){
        return !this.isVisible();
    }

    /**
     * The component gets the input focus.
     */
    public void focus()
    {
        FxThread.run(() -> this.fxNode.requestFocus());
    }

    /**
     * Returns whether the component has the focus or not.
     *
     * @return true, if this component has the focus
     */
    public boolean hasFocus()
    {
        return this.hasFocus;
    }

    /**
     * Deactivates the component (greyed out, does not react to the user).
     */
    public void deactivate()
    {
        FxThread.run(() -> this.fxNode.setDisable(true));
    }

    /**
     * Activates the component.
     */
    public void activate()
    {
        FxThread.run(() -> this.fxNode.setDisable(false));
    }

    /**
     * Returns whether the component is active or not.
     *
     * @return true, if the component is active
     */
    public boolean isActive()
    {
        return FxThread.get(() -> !this.fxNode.isDisabled());
    }

    /**
     * Activates (true) or deactivates (false) this component. Same as activate() and deactivate(),
     * with the name used in the library "Shapes and Sprites".
     *
     * @param pActivated true to activate the component, false to deactivate it
     */
    public void setActivated(boolean pActivated)
    {
        if(pActivated){
            this.activate();
        }else{
            this.deactivate();
        }
    }

    /**
     * Returns true, if the component is active. Same as isActive(), with the name used in the
     * library "Shapes and Sprites".
     *
     * @return true, if the component is active
     */
    public boolean getActivated()
    {
        return this.isActive();
    }

    /**
     * Returns whether the component is active or not.
     *
     * @return true, if the component is active
     * @deprecated Use isActive() instead.
     */
    @Deprecated
    public boolean istActive()
    {
        return this.isActive();
    }

    /**
     * Returns the x-coordinate of the upper left corner of this component.
     *
     * @return The x-coordinate of this component
     */
    public double getX()
    {
        return FxThread.get(() -> this.fxNode.getLayoutX());
    }

    /**
     * Returns the y-coordinate of the upper left corner of this component.
     *
     * @return The y-coordinate of this component
     */
    public double getY()
    {
        return FxThread.get(() -> this.fxNode.getLayoutY());
    }

    /**
     * Moves the component to a new position (upper left corner).
     *
     * @param pX The new x-coordinate of the upper left corner
     * @param pY The new y-coordinate of the upper left corner
     */
    public void setPosition(double pX, double pY)
    {
        FxThread.run(() -> {
                this.fxNode.setLayoutX(pX);
                this.fxNode.setLayoutY(pY);
            });
    }
}
