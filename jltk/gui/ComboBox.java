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
 * A combo box is a drop-down list: the user can open it and select one item. The items can be texts
 * or any objects (shown with toString()). The first item has the index 0.
 * <p>Events (see the set-methods): item selected (setOnItemSelected).</p>
 *
 * @author Martin Schulte
 * @version 09.12.2026
 */
public class ComboBox extends Control
{
    protected javafx.scene.control.ComboBox fxComboBox;
    private String onItemSelected ="";
    /**
     * Creates an empty combo box on the default window (see Window.getDefaultWindow()).
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the combo box
     * @param pHeight The height of the combo box
     */
    public ComboBox(double pLeft, double pTop, double pWidth, double pHeight)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight); //default/first window 
    }

    /**
     * Creates an empty combo box on the specified window.
     *
     * @param pWindow The window, on which the combo box is placed
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the combo box
     * @param pHeight The height of the combo box
     */
    public ComboBox(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight)
    {
        this.fxComboBox = new javafx.scene.control.ComboBox();
        this.init(pLeft, pTop, pWidth, pHeight, pWindow, this.fxComboBox);
        this.fxComboBox.setOnAction((event) -> {
                this.runMethodByName(this.onItemSelected);
            });
    }

    /**
     * Appends a text as new last item.
     *
     * @param pText The text to be appended
     */
    public void append(String pText){
        jltk.util.FxThread.run(() -> this.fxComboBox.getItems().add(pText));
    }

    /**
     * Appends an object as new last item.
     *
     * @param pObject The object to be appended
     */
    public void append(Object pObject){
        jltk.util.FxThread.run(() -> this.fxComboBox.getItems().add(pObject));
    }

    /**
     * Appends all elements of the array as new items.
     *
     * @param pArray The texts to be appended
     */
    public void append(String[] pArray){
        jltk.util.FxThread.run(() -> this.fxComboBox.getItems().addAll((Object[]) pArray));
    }

    /**
     * Appends all elements of the array as new items.
     *
     * @param pArray The objects to be appended
     */
    public void append(Object[] pArray){
        jltk.util.FxThread.run(() -> this.fxComboBox.getItems().addAll(pArray));
    }

    /**
     * Inserts a text at the specified position. The item at this position and all following items
     * move down by one.
     *
     * @param pIndex The position of the new item
     * @param pText The text to be inserted
     */
    public void insert(int pIndex, String pText){
        jltk.util.FxThread.run(() -> this.fxComboBox.getItems().add(pIndex, pText));
    }

    /**
     * Inserts an object at the specified position. The item at this position and all following items
     * move down by one.
     *
     * @param pIndex The position of the new item
     * @param pObject The object to be inserted
     */
    public void insert(int pIndex, Object pObject){
        jltk.util.FxThread.run(() -> this.fxComboBox.getItems().add(pIndex, pObject));
    }

    /**
     * Inserts pText at the specified position in this combo box.
     *
     * @param pIndex The position of the new item
     * @param pText The text to be inserted
     * @deprecated Use insert(int, String) instead (as in ListView).
     */
    @Deprecated
    public void add(int pIndex, String pText){
        this.insert(pIndex, pText);
    }

    /**
     * Inserts pObject at the specified position in this combo box.
     *
     * @param pIndex The position of the new item
     * @param pObject The object to be inserted
     * @deprecated Use insert(int, Object) instead (as in ListView).
     */
    @Deprecated
    public void add(int pIndex, Object pObject){
        this.insert(pIndex, pObject);
    }

    /**
     * Replaces the item at the specified position by a text.
     *
     * @param pIndex The position of the item
     * @param pText The new text
     */
    public void set(int pIndex, String pText){
        jltk.util.FxThread.run(() -> this.fxComboBox.getItems().set(pIndex, pText));
    }

    /**
     * Replaces the item at the specified position by an object.
     *
     * @param pIndex The position of the item
     * @param pObject The new object
     */
    public void set(int pIndex, Object pObject){
        jltk.util.FxThread.run(() -> this.fxComboBox.getItems().set(pIndex, pObject));
    }

    /**
     * Removes the item at the specified position.
     *
     * @param pIndex The position of the item
     */
    public void remove(int pIndex){
        jltk.util.FxThread.run(() -> this.fxComboBox.getItems().remove(pIndex));
    }

    /**
     * Removes all items.
     */
    public void removeAll(){
        jltk.util.FxThread.run(() -> this.fxComboBox.getItems().clear());
    }

    /**
     * Removes all items from the combo box.
     *
     * @deprecated Use removeAll() instead (as in ListView).
     */
    @Deprecated
    public void clear(){
        this.removeAll();
    }

    /**
     * Selects (highlights) the item at the specified position.
     *
     * @param pIndex The position of the item
     */
    public void select(int pIndex){
        jltk.util.FxThread.run(() -> this.fxComboBox.getSelectionModel().select(pIndex));
    }
    
    /**
     * Deselects the item at the specified position.
     *
     * @param pIndex The position of the item
     */
    public void deselect(int pIndex){
        jltk.util.FxThread.run(() -> this.fxComboBox.getSelectionModel().clearSelection(pIndex));
    }

    /**
     * Removes the selection.
     */
    public void deselectAll(){
        jltk.util.FxThread.run(() -> this.fxComboBox.getSelectionModel().clearSelection());
    }

    /**
     * Removes the selection.
     *
     * @deprecated Use deselectAll() instead (as in ListView and Table).
     */
    @Deprecated
    public void clearSelection(){
        this.deselectAll();
    }
    
     /**
     * Returns true, if the item at the specified position is selected.
     *
     * @param pIndex The position of the item
     * @return true, if the item is selected
     */
    public boolean isSelected(int pIndex){
        return jltk.util.FxThread.get(() -> this.fxComboBox.getSelectionModel().isSelected(pIndex));
    }
    
    /**
     * Returns the position of the selected item. If no item is selected, -1 is returned.
     *
     * @return The position of the selected item or -1
     */
    public int getSelectedIndex(){
        return jltk.util.FxThread.get(() -> this.fxComboBox.getSelectionModel().getSelectedIndex());
    }

    /**
     * Returns the selected item as object (the object, which was appended). If no item is selected,
     * null is returned. To get the text use getSelectedItemAsText().
     *
     * @return The selected item or null
     */
    public Object getSelectedItem(){
        return jltk.util.FxThread.get(() -> this.fxComboBox.getSelectionModel().getSelectedItem());
    }
    
    /**
     * Returns the number of items.
     *
     * @return The number of items
     */
    public int getSize(){
        return jltk.util.FxThread.get(() -> this.fxComboBox.getItems().size());
    }

    /**
     * Returns all items as string array (text representation of each item).
     *
     * @return All items
     */
    public String[] getAllItems(){
        return jltk.util.FxThread.<String[]>get(() -> {
            String[] items = new String[this.fxComboBox.getItems().size()];
            for(int i = 0; i < items.length; i++){
                Object item = this.fxComboBox.getItems().get(i);
                items[i] = item == null ? "" : item.toString();
            }
            return items;
            });
    }

    /**
     * Returns the selected item as text. If no item is selected, an empty string is returned.
     *
     * @return The selected item as text
     */
    public String getSelectedItemAsText(){
        return jltk.util.FxThread.<String>get(() -> {
            Object item = this.fxComboBox.getSelectionModel().getSelectedItem();
            return item == null ? "" : item.toString();
            });
    }
    
    
    /**
     * Sets the name of the method, which will be invoked, if an item of the combo box is selected.
     *
     * @param pMethodName The name of a method without parameters in the subclass of App
     */
    public void setOnItemSelected(String pMethodName){
        this.onItemSelected = pMethodName;
    }



}


