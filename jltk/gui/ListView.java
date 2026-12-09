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
 * A list shows items (texts) line by line. The user can select one or more items and, if enabled,
 * edit them. The first item has the index 0.
 * <p>Events (see the set-methods): item selected (setOnItemSelected), item edited (setOnItemEdited).</p>
 *
 * @author Martin Schulte
 * @version 09.12.2026
 */
public class ListView extends Control
{
    protected javafx.scene.control.ListView<String> fxListView;
    private String onItemSelected ="";
    private String onItemEdited ="";
    /**
     * Creates an empty list on the default window (see Window.getDefaultWindow()).
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the list
     * @param pHeight The height of the list
     */
    public ListView(double pLeft, double pTop, double pWidth, double pHeight)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight); //default/first window 
    }

    /**
     * Creates an empty list on the specified window.
     *
     * @param pWindow The window, on which the list is placed
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the list
     * @param pHeight The height of the list
     */
    public ListView(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight)
    {
        this.fxListView = new javafx.scene.control.ListView<String>();
        this.init(pLeft, pTop, pWidth, pHeight, pWindow, this.fxListView);
        this.fxListView.getSelectionModel().selectedItemProperty().addListener((javafx.beans.value.ObservableValue<? extends String> ov, String old_val, String new_val) -> {
                this.runMethodByName(this.onItemSelected);
            });
        this.fxListView.setOnEditCommit((event) -> {
                event.getSource().getItems().set(event.getIndex(), event.getNewValue());  // set the new value into the ListView
                this.runMethodByName(this.onItemEdited);

            });

    }

    /**
     * Appends a text as new last item.
     *
     * @param pText The text to be appended
     */
    public void append(String pText){
        jltk.util.FxThread.run(() -> this.fxListView.getItems().add(pText));
    }

    /**
     * Appends an object as new last item.
     *
     * @param pObject The object to be appended
     */
    public void append(Object pObject){
        jltk.util.FxThread.run(() -> this.fxListView.getItems().add(pObject.toString()));
    }

    /**
     * Appends all elements of the array as new items.
     *
     * @param pArray The texts to be appended
     */
    public void append(String[] pArray){
        jltk.util.FxThread.run(() -> {
            for(String item : pArray){
                this.append(item);
            }
            });
    }

    /**
     * Appends all elements of the array as new items.
     *
     * @param pArray The objects to be appended
     */
    public void append(Object[] pArray){
        jltk.util.FxThread.run(() -> {
            for(Object item : pArray){
                this.append(item.toString());
            }
            });
    }

    /**
     * Inserts a text at the specified position. The item at this position and all following items
     * move down by one.
     *
     * @param pIndex The position of the new item
     * @param pText The text to be inserted
     */
    public void insert(int pIndex, String pText){
        jltk.util.FxThread.run(() -> this.fxListView.getItems().add(pIndex, pText));
    }

    /**
     * Inserts an object at the specified position. The item at this position and all following items
     * move down by one.
     *
     * @param pIndex The position of the new item
     * @param pObject The object to be inserted
     */
    public void insert(int pIndex, Object pObject){
        jltk.util.FxThread.run(() -> this.fxListView.getItems().add(pIndex, pObject.toString()));
    }

    /**
     * Replaces the item at the specified position by a text.
     *
     * @param pIndex The position of the item
     * @param pText The new text
     */
    public void set(int pIndex, String pText){
        jltk.util.FxThread.run(() -> this.fxListView.getItems().set(pIndex, pText));
    }

    /**
     * Replaces the item at the specified position by an object.
     *
     * @param pIndex The position of the item
     * @param pObject The new object
     */
    public void set(int pIndex, Object pObject){
        jltk.util.FxThread.run(() -> this.fxListView.getItems().set(pIndex, pObject.toString()));
    }

    /**
     * Removes the item at the specified position.
     *
     * @param pIndex The position of the item
     */
    public void remove(int pIndex){
        jltk.util.FxThread.run(() -> this.fxListView.getItems().remove(pIndex));
    }

    /**
     * Removes all items.
     */
    public void removeAll(){
        jltk.util.FxThread.run(() -> this.fxListView.getItems().clear());
    }

    /**
     * Selects (highlights) the item at the specified position.
     *
     * @param pIndex The position of the item
     */
    public void select(int pIndex){
        jltk.util.FxThread.run(() -> this.fxListView.getSelectionModel().select(pIndex));
    }

    /**
     * Deselects the item at the specified position.
     *
     * @param pIndex The position of the item
     */
    public void deselect(int pIndex){
        jltk.util.FxThread.run(() -> this.fxListView.getSelectionModel().clearSelection(pIndex));
    }

    /**
     * Removes the selection.
     */
    public void deselectAll(){
        jltk.util.FxThread.run(() -> this.fxListView.getSelectionModel().clearSelection());
    }

    /**
     * Returns true, if the item at the specified position is selected.
     *
     * @param pIndex The position of the item
     * @return true, if the item is selected
     */
    public boolean isSelected(int pIndex){
        return jltk.util.FxThread.get(() -> this.fxListView.getSelectionModel().isSelected(pIndex));
    }

    /**
     * Returns the position of the selected item. If no item is selected, -1 is returned.
     *
     * @return The position of the selected item or -1
     */
    public int getSelectedIndex(){
        return jltk.util.FxThread.get(() -> this.fxListView.getSelectionModel().getSelectedIndex());
    }

    /**
     * Returns the positions of all selected items (see enableMultiselect()).
     *
     * @return The positions of the selected items
     */
    public int[] getSelectedIndices(){
        return jltk.util.FxThread.<int[]>get(() -> {
            javafx.collections.ObservableList<Integer> lIndices = this.fxListView.getSelectionModel().getSelectedIndices();
            int[] lSelectedIndices = new int[lIndices.size()];
            for(int i = 0; i<lSelectedIndices.length;i++){
                lSelectedIndices[i] = lIndices.get(i).intValue();
            }
            return lSelectedIndices;
            });
    }

    /**
     * Returns the number of items.
     *
     * @return The number of items
     */
    public int getSize(){
        return jltk.util.FxThread.get(() -> this.fxListView.getItems().size());
    }

    /**
     * Returns the selected item as text. If no item is selected, an empty string is returned.
     *
     * @return The selected item
     */
    public String getSelectedItem(){
        return jltk.util.FxThread.<String>get(() -> {
            try{
                return this.fxListView.getSelectionModel().getSelectedItem().toString();
            }catch(Exception e){
                return "";
            }
            });
    }

    /**
     * Returns all selected items as string array (see enableMultiselect()).
     *
     * @return The selected items
     */
    public String[] getSelectedItems(){
        return jltk.util.FxThread.get(() -> this.fxListView.getSelectionModel().getSelectedItems().toArray(new String[0]));
    }

    /**
     * Returns all items as string array (text representation of each item).
     *
     * @return All items
     */
    public String[] getAllItems(){
        return jltk.util.FxThread.get(() -> this.fxListView.getItems().toArray(new String[0]));
    }

    /**
     * Sets the name of the method, which will be invoked, if an item of the list is selected.
     *
     * @param pMethodName The name of a method without parameters in the subclass of App
     */
    public void setOnItemSelected(String pMethodName){
        this.onItemSelected = pMethodName;
    }

    /**
     * Sets the name of the method, which will be invoked, if the user has edited an item
     * (see enableEditable()).
     *
     * @param pMethodName The name of a method without parameters in the subclass of App
     */
    public void setOnItemEdited(String pMethodName){
        this.onItemEdited = pMethodName;
    }

    /**
     * The user can select several items (with the control or shift key).
     */
    public void enableMultiselect(){
        jltk.util.FxThread.run(() -> this.fxListView.getSelectionModel().setSelectionMode(javafx.scene.control.SelectionMode.MULTIPLE));
    }

    /**
     * The user can select only one item (default).
     */
    public void disableMultiselect(){
        jltk.util.FxThread.run(() -> this.fxListView.getSelectionModel().setSelectionMode(javafx.scene.control.SelectionMode.SINGLE));
    }

    /**
     * The user can change an item with a double click (see setOnItemEdited(String)).
     */
    public void enableEditable(){
        jltk.util.FxThread.run(() -> {
            this.fxListView.setEditable(true);
            this.fxListView.setCellFactory(javafx.scene.control.cell.TextFieldListCell.forListView());
            });
    }

    /**
     * The user cannot change the items (default).
     */
    public void disableEditable(){
        jltk.util.FxThread.run(() -> this.fxListView.setEditable(false));
    }

}
