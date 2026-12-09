package jltk.testing;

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
 * Test for the class jltk.gui.Table: every method of this class calls the method of the table with
 * the same name, so all methods can be tested from the object bench in BlueJ. The event methods print
 * a message.
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public class TabellenTest extends App
{
    jltk.gui.Table tbl;
    /**
     * Creates the window and a table with two columns and one row.
     */
    public TabellenTest()
    {
        super(600,600);
        this.tbl = new jltk.gui.Table(20,20,500,550);
        this.tbl.setOnCellSelected("eventSelected");
        this.tbl.setOnCellEdited("eventEdited");
        this.tbl.setOnContentChanged("eventChanged");
        this.tbl.appendColumn("a");
        this.tbl.appendColumn("b");
        String[] a = {"1","2"};
        this.tbl.appendRow(a);
    }

    // Selection
    public void select(int pRow, int pColumn){
        this.tbl.select(pRow, pColumn);
    }

    public void select(int pRow){
        this.tbl.select(pRow);
    }

    public void selectAll(){
        this.tbl.selectAll();
    }

    public void deselect(int pRow, int pColumn){
        this.tbl.deselect(pRow, pColumn);
    }

    public void deselect(int pRow){
        this.tbl.deselect(pRow);
    }

    public void deselectAll(){
        this.tbl.deselectAll();
    }

    public void disableSelection(){
        this.tbl.disableSelection();
    }

    public void enableMultiSelection(){
        this.tbl.enableMultiSelection();
    }

    public void enableSingleSelection(){
        this.tbl.enableSingleSelection();
    }

    public void enableCellSelection(){
        this.tbl.enableCellSelection();
    }

    public void enableRowSelection(){
        this.tbl.enableRowSelection();
    }

    // get data
    public String[] getRow(int pIndex){
        return this.tbl.getRow(pIndex);
    }

    public String[] getColumn(int pIndex){
        return this.tbl.getColumn(pIndex);
    }

    public String getItem(int pRow, int pColumn){
        return this.tbl.getItem(pRow, pColumn);
    }

    // whole data
    public String[][] getItems(){
        return this.tbl.getItems();
    }

    // change data
    public void setItem(int pRow, int pColumn, String pText){
        this.tbl.setItem(pRow, pColumn, pText);
    }
    
    public void setItems(){
        String[][] c = {{"1","2","3","4"},{"5","6","7","8"},{"9","10","11","12"},{"13","14","15","16"},{"17","18","19","20"}};
        this.tbl.setItems(c);
    }
    
    public void setItems(String[] pTitle){
        String[][] c = {{"1","2","3","4"},{"5","6","7","8"},{"9","10","11","12"},{"13","14","15","16"},{"17","18","19","20"}};
        this.tbl.setItems(c,pTitle);
    }

    // columns
    public void appendColumn(String pText){
        this.tbl.appendColumn(pText);
    }

    public void appendColumn(String pText, String[] pContent){
        this.tbl.appendColumn(pText,pContent);
    }

    public void insertColumn(int pIndex, String pText){
        this.tbl.insertColumn(pIndex, pText);
    }

    public void insertColumn(int pIndex, String pText, String[] pContent){
        this.tbl.insertColumn(pIndex, pText, pContent);
    }

    public void removeColumns(int pIndex){
        this.tbl.removeColumn(pIndex);
    }
    
    public void createColumns(int pNumber){
        this.tbl.createColumns(pNumber);
    }
    
    public void createColumns(String[] pTitle){
        this.tbl.createColumns(pTitle);
    }
    
    public void createColumn(int pIndex, String pTitle){
        this.tbl.setColumnTitle(pIndex,pTitle);
    }

    //rows
    public void appendRow(){
        this.tbl.appendRow();
    }

    public void appendRow(Object[] pContent){
        this.tbl.appendRow(pContent);
    }

    public void insertRow(int pIndex, Object[] pContent){
        this.tbl.insertRow(pIndex,pContent);
    }

    public void insertRow(int pIndex){
        this.tbl.insertRow(pIndex);
    }

    public void removeRow(int pIndex){
        this.tbl.removeRow(pIndex);
    }

     
    
    // get selections
    public int getSelectedRowIndex(){
        return this.tbl.getSelectedRowIndex();
    }

    public int getSelectedColumnIndex(){
        return this.tbl.getSelectedColumnIndex();
    }

    public int[] getSelectedRowsIndices(){
        return this.tbl.getSelectedRowsIndices();
    }

    public int[][] getSelectedCellsIndices(){
        return this.tbl.getSelectedCellsIndices();
    }

    public String[] getSelectedRow(){
        return this.tbl.getSelectedRow();
    }

    public String[][] getSelectedRows(){
        return this.tbl.getSelectedRows();
    }

    public String[] getSelectedColumn(){
        return this.tbl.getSelectedColumn();
    }

    public String[][] getSelectedColumns(){
        return this.tbl.getSelectedColumns();
    }

    public String[] getSelectedItems(){
        return this.tbl.getSelectedItems();
    }

    public String getSelectedItem(){
        return this.tbl.getSelectedItem();
    }

    // test selections
    public boolean isSelected(int pRow){
        return this.tbl.isSelected(pRow);
    }

    public boolean isSelected(int pRow, int pColumn){
        return this.tbl.isSelected(pRow, pColumn);
    }

    //Eventhandler
    public void eventSelected(){
        System.out.println(this.tbl.getSelectedRowIndex()+"-"+this.tbl.getSelectedColumnIndex());
    }

    public void eventEdited(){
        System.out.println("Geändert");
    }

    public void eventChanged(){
        System.out.println("Daten geändert");
    }

    // Edit
    public void enableEditable(int pColumn){
        this.tbl.enableEditable(pColumn);
    }

    public void enableEditable(){
        this.tbl.enableEditable();
    }

    public void disableEditable(){
        this.tbl.disableEditable(); 
    }
    
    // refresh
    public void refresh(){
        this.tbl.refresh();
    }
    
    // clear
    public void clear(){
        this.tbl.clearAll();
    }
    
    
    public void autosize(){
        this.tbl.autosize();
    }

}
