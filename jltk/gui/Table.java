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
 * A table with columns and rows of strings. The first row and the first column have the index 0.
 * <p>Example:</p>
 * <pre>
 * Table table = new Table(10, 10, 300, 200);
 * table.createColumns(new String[]{"Name", "Vorname"});
 * table.appendRow(new String[]{"Mustermann", "Max"});
 * table.setOnContentChanged("tableChanged");
 * </pre>
 * <p>Events (see the set-methods): cell selected (setOnCellSelected), cell edited by the user
 * (setOnCellEdited), content changed by the program or the user (setOnContentChanged).</p>
 * 
 * @author M. Schulte
 * @version 09.12.2026
 */
public class Table extends Control
{
    protected javafx.scene.control.TableView<java.util.ArrayList<String>> fxTableView;
    private String onCellSelected ="";
    private String onCellEdited ="";
    private String onContentChanged = "";
    private javafx.scene.control.TableView.TableViewSelectionModel defaultSelectionModel;

    private javafx.collections.ObservableList<java.util.ArrayList<String>> items;
    // Content changed event: only fired once per (nested) change, never from inside the event method
    private int changeDepth = 0;
    private boolean contentModified = false;
    private boolean notifying = false;

    /**
     * Creates an empty table on the default window (see Window.getDefaultWindow()).
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the table
     * @param pHeight The height of the table
     */
    public Table(double pLeft, double pTop, double pWidth, double pHeight)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight); //default/first window 
    }

    /**
     * Creates an empty table on the specified window.
     *
     * @param pWindow The window, on which the table is placed
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the table
     * @param pHeight The height of the table
     */
    public Table(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight)
    {
        this.fxTableView = new javafx.scene.control.TableView<>();
        this.fxTableView.setColumnResizePolicy(javafx.scene.control.TableView.UNCONSTRAINED_RESIZE_POLICY);
        // Eventhandler selection changed
        this.fxTableView.getSelectionModel().getSelectedCells().addListener((javafx.collections.ListChangeListener)(c  -> {
                    this.runMethodByName(this.onCellSelected);
                }));
        this.defaultSelectionModel = this.fxTableView.getSelectionModel();
        this.items = javafx.collections.FXCollections.observableArrayList();
        this.fxTableView.setItems(this.items);
        this.init(pLeft, pTop, pWidth, pHeight, pWindow, this.fxTableView);
    }

    /**
     * Runs a change of the table data on the JavaFX thread. After the outermost change the method
     * set with setOnContentChanged is invoked once, if the data were modified. Changes made inside
     * this event method do not invoke it again. (For internal use)
     *
     * @param pChange The change
     */
    private void change(Runnable pChange){
        jltk.util.FxThread.run(() -> {
            this.changeDepth++;
            try{
                pChange.run();
            }finally{
                this.changeDepth--;
                if(this.changeDepth == 0 && this.contentModified){
                    this.contentModified = false;
                    if(!this.notifying){
                        this.notifying = true;
                        try{
                            this.runMethodByName(this.onContentChanged);
                        }finally{
                            this.notifying = false;
                        }
                    }
                }
            }
            });
    }

    private void addTableColumn(javafx.scene.control.TableColumn< java.util.ArrayList<String>, String> pColumn, int pIndex, int pCallbackIndex){
        // Add the new column and wait until it is ready. FxThread.runAndWait also works,
        // if this method is called from an event method (JavaFX application thread).
        jltk.util.FxThread.runAndWait(() -> {
                pColumn.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().get(pCallbackIndex)));
                this.contentModified = true;
                if(pIndex < 0){
                    this.fxTableView.getColumns().add(pColumn);
                }else{
                    this.fxTableView.getColumns().add(pIndex,pColumn);
                }
            });
    }

    /**
     * Appends an empty column at the right end of the table.
     *
     * @param pTitle The title of the new column
     */
    public void appendColumn(String pTitle){
        // The whole change runs on the JavaFX thread (data and columns belong together).
        this.change(() -> {
            javafx.scene.control.TableColumn< java.util.ArrayList<String>, String> column = new javafx.scene.control.TableColumn<>(pTitle);
            int columnCount = this.getColumnCount()+1;
            // Fix size for each row
            for(java.util.ArrayList<String> item : this.items){
                if(item.size() < columnCount){
                    // Fix missing before, maybe superfluous if remove works as expected
                    for(int i=item.size(); i<columnCount;i++){
                        item.add(i,"");
                    }
                }
            }
            //System.out.println("ColumnCount: "+columnCount);
            this.addTableColumn(column, -1, columnCount-1);
            //javafx.application.Platform.runLater(() ->this.fxTableView.getColumns().add(column));
            });
    }

    /**
     * Appends a column with the specified content at the right end of the table. pContent[i] is the
     * content of row i, objects are shown with toString().
     *
     * @param pTitle The title of the new column
     * @param pContent The content of the new column
     */
    public void appendColumn(String pTitle, Object[] pContent){
        this.change(() -> {
            javafx.scene.control.TableColumn< java.util.ArrayList<String>, String> column = new javafx.scene.control.TableColumn<>(pTitle);
            int columnCount = this.getColumnCount()+1;
            int row = 0;
            // Fix size for each row
            for(java.util.ArrayList<String> item : this.items){
                if(item.size() < columnCount){
                    // Fix missing before, maybe superfluous if remove works as expected
                    for(int i=item.size(); i<columnCount;i++){
                        item.add(i,"");
                    }
                }
                try{
                    item.set(columnCount-1, String.valueOf(pContent[row]));
                }catch(ArrayIndexOutOfBoundsException e) {
                    item.set(columnCount-1, "");
                    System.out.println("appendColumn(): Not enough data for this column. Fill up with empty strings.");
                }catch(Exception e){
                    e.printStackTrace();
                }
                row++;
            }
            this.addTableColumn(column, -1, columnCount-1);
            });
    }

    /**
     * Inserts an empty column at the specified position. The column at this position and all following
     * columns move one position to the right.
     *
     * @param pIndex The position of the new column
     * @param pTitle The title of the new column
     */
    public void insertColumn(int pIndex, String pTitle){
        this.change(() -> {
            String[] emptyContent = new String[this.getRowCount()];
            for(int i = 0; i< emptyContent.length; i++){
                emptyContent[i]="";
            }
            this.insertColumn(pIndex, pTitle, emptyContent);
            });
    }

    /**
     * Inserts a column with the specified content at the specified position. The column at this position
     * and all following columns move one position to the right. pContent[i] is the content of row i,
     * objects are shown with toString().
     *
     * @param pIndex The position of the new column
     * @param pTitle The title of the new column
     * @param pContent The content of the new column
     */
    public void insertColumn(int pIndex, String pTitle, Object[] pContent){
        // The whole change runs on the JavaFX thread (data and columns belong together).
        this.change(() -> {
            if(pIndex <= this.getColumnCount() && pIndex>=0){
                javafx.scene.control.TableColumn<java.util.ArrayList<String>, String> column = new javafx.scene.control.TableColumn<>(pTitle);
                int columnCount = this.fxTableView.getColumns().size()+1;
                int row = 0;
                for(java.util.ArrayList<String> item : this.items){
                    try{
                        item.add(pIndex,String.valueOf(pContent[row]));
                    }catch(ArrayIndexOutOfBoundsException e) {
                        item.add(pIndex, "");
                        System.out.println("insertColumn(): Not enough data for this column. Fill up with empty strings.");
                    }catch(Exception e){
                        e.printStackTrace();
                    }
                    row++;
                }
                //column.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().get(pIndex)));
                // Fix the callback for all following columns.
                this.addTableColumn(column, pIndex, pIndex);
                for(int i = pIndex+1; i<this.fxTableView.getColumns().size();i++){
                    final int index = i; // For lambda below
                    javafx.scene.control.TableColumn<java.util.ArrayList<String>, String> nextColumn =(javafx.scene.control.TableColumn<java.util.ArrayList<String>, String>) this.fxTableView.getColumns().get(i);
                    nextColumn.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().get(index)));
                }
                //javafx.application.Platform.runLater(() ->this.fxTableView.getColumns().add(pIndex,column));

            }
            });
    }

    /**
     * Removes the column at the specified position. All following columns move one position to the left.
     *
     * @param pIndex The position of the column
     */
    public void removeColumn(int pIndex){
        // The whole change runs on the JavaFX thread (data and columns belong together).
        this.change(() -> {
            if(pIndex < this.getColumnCount() && pIndex>=0){
                this.contentModified = true;
                // Remove data
                for(java.util.ArrayList<String> item : this.items){
                    item.remove(pIndex)   ;
                }
                // Fix the callback for all following columns.
                for(int i = pIndex+1; i<  this.fxTableView.getColumns().size();i++){
                    final int index = i; // For lambda below
                    javafx.scene.control.TableColumn<java.util.ArrayList<String>, String> nextColumn =(javafx.scene.control.TableColumn<java.util.ArrayList<String>, String>) this.fxTableView.getColumns().get(i);
                    nextColumn.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().get(index-1)));
                }
                // Wait until the column is removed, so getColumnCount() is correct afterwards.
                jltk.util.FxThread.runAndWait(() -> this.fxTableView.getColumns().remove(pIndex));
            }
            });
    }

    /**
     * Appends an empty row at the end of the table.
     */
    public void appendRow(){
        this.change(() -> {
            String[] newRow = new String[0];
            this.appendRow(newRow);
            });
    }

    /**
     * Appends a row with the specified content at the end of the table. pContent[i] is the content of
     * column i, objects are shown with toString().
     *
     * @param pContent The content of the new row
     */
    public void appendRow(Object[] pContent){
        this.change(() -> {
            java.util.ArrayList<String> newRow = new java.util.ArrayList<String>();
            for(Object item : pContent){
                newRow.add(String.valueOf(item));
            }
            // pContent to short?
            if(newRow.size()<this.getColumnCount()){
                // Then fill up with empty strings.
                for(int i=newRow.size();i<this.getColumnCount();i++){
                    newRow.add(i,"");
                }
            }
            this.items.add(newRow);
            this.contentModified = true;
            });
    }

    /**
     * Inserts a row with the specified content at the specified position. The row at this position and
     * all following rows move down by one.
     *
     * @param pIndex The position of the new row
     * @param pContent The content of the new row
     */
    public void insertRow(int pIndex, Object[] pContent){
        this.change(() -> {
            if(pIndex <= this.getRowCount() && pIndex>=0){
                java.util.ArrayList<String> newRow = new java.util.ArrayList<String>();
                for(Object item : pContent){
                    newRow.add(String.valueOf(item));
                }
                // pContent to short?
                if(newRow.size()<this.getColumnCount()){
                    // Then fill up with empty strings.
                    for(int i=newRow.size();i<this.getColumnCount();i++){
                        newRow.add(i,"");
                    }
                }
                this.items.add(pIndex,newRow);
                this.contentModified = true;
            }
            });
    }

    /**
     * Inserts an empty row at the specified position. The row at this position and all following rows
     * move down by one.
     *
     * @param pIndex The position of the new row
     */
    public void insertRow(int pIndex){
        this.change(() -> {
            String[] newRow = new String[0];
            this.insertRow(pIndex,newRow);
            });
    }

    /**
     * Removes the row at the specified position. All following rows move up by one.
     *
     * @param pIndex The position of the row
     */
    public void removeRow(int pIndex){
        this.change(() -> {
            if(pIndex < this.getRowCount() && pIndex>=0){
                this.items.remove(pIndex); // Remove data
                this.contentModified = true;
            }
            });
    }

    /**
     * Removes all columns and data and creates new empty columns with the specified titles.
     *
     * @param pTitles The titles of the new columns
     */
    public void createColumns(String[] pTitles){
        this.change(() -> {
            this.clearAll();
            for(String title : pTitles){
                this.appendColumn(title);
            }
            });
    }

    /**
     * Sets the title of the specified column.
     *
     * @param pIndex The position of the column
     * @param pTitle The new title
     */
    public void setColumnTitle(int pIndex, String pTitle){
        jltk.util.FxThread.run(() -> 
                this.fxTableView.getColumns().get(pIndex).setText(pTitle)
        );

    }

    /**
     * Removes all columns and data and creates the specified number of empty columns with the titles
     * A, B, C, ...
     *
     * @param pNumber The number of new columns
     */
    public void createColumns(int pNumber){
        this.change(() -> {
            this.clearAll();
            for(int i=0; i<pNumber;i++){
                this.appendColumn((char) (i+65)+"");
            }
            });
    }

    /**
     * Replaces the content of the table by pContent (pContent[row][column]). pTitles are the column titles.
     * If pTitles has fewer entries than the content has columns, the remaining columns are titled
     * A, B, C, ... If pTitles has more entries, the additional columns are empty.
     *
     * @param pContent The new content of the table
     * @param pTitles The titles of the table columns
     */
    public void setItems(Object[][] pContent, String[] pTitles){
        this.change(() -> {
            this.clearAll();
            int columnLength = pTitles.length;
            if(pContent.length >0 && pContent[0].length > pTitles.length){// More columns than titles
                columnLength = pContent[0].length;
            }

            for(int i =0;i<columnLength;i++){
                String title = "";
                try{
                    title = pTitles[i];
                }catch(Exception e){
                    title = (char) (i+65)+"";  // char for title
                }
                this.appendColumn(title);
            }

            for(Object[] obj : pContent){
                this.appendRow(obj);
            }
            //this.fixCallback();
            //this.refresh();
            });
    }

    /**
     * Replaces the content of the table by pContent (pContent[row][column]). The columns are titled
     * A, B, C, ...
     *
     * @param pContent The new content of the table
     */
    public void setItems(Object[][] pContent){
        this.change(() -> this.setItems(pContent, new String[0]));
    }

    /**
     * Shows the result of a database query (see jltk.db.DatabaseConnector) in this table. The column
     * titles are the column names of the query, the rows are the rows of the result. SQL NULL values
     * are shown as empty cells. If pResult is null (e.g. after an SQL error), the table is cleared.
     * <p>Example:</p>
     * <pre>
     * db.executeStatement("SELECT name, vorname FROM schueler");
     * table.setItems(db.getCurrentQueryResult());
     * </pre>
     *
     * @param pResult The result of a database query
     */
    public void setItems(jltk.db.QueryResult pResult){
        this.change(() -> {
            if(pResult == null){
                this.clearAll();
                return;
            }
            String[][] data = pResult.getData();
            String[][] content = new String[pResult.getRowCount()][pResult.getColumnCount()];
            for(int row = 0; row < content.length; row++){
                for(int column = 0; column < content[row].length; column++){
                    String value = (data[row] != null && column < data[row].length) ? data[row][column] : null;
                    content[row][column] = (value == null) ? "" : value;
                }
            }
            String[] titles = pResult.getColumnNames() != null ? pResult.getColumnNames() : new String[0];
            this.setItems(content, titles);
            });
    }

    /**
     * Connects the table cells with the right position in the data. (For internal use)
     */
    private void fixCallback(){
        for(int i = 0; i<this.fxTableView.getColumns().size();i++){
            final int index = i; // For lambda below
            javafx.scene.control.TableColumn<java.util.ArrayList<String>, String> nextColumn =(javafx.scene.control.TableColumn<java.util.ArrayList<String>, String>) this.fxTableView.getColumns().get(i);
            nextColumn.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().get(index)));
        }
    }

    /**
     * Redraws the table.
     */
    public void refresh(){
        jltk.util.FxThread.run(() -> {
            this.fixCallback();
            this.fxTableView.refresh();
            });
    }

    /**
     * Removes all data and all columns.
     */
    public void clearAll(){
        // The whole change runs on the JavaFX thread (data and columns belong together).
        this.change(() -> {
            this.clearData();
            if(!this.fxTableView.getColumns().isEmpty()){
                this.fxTableView.getColumns().clear();
                this.contentModified = true;
            }
            });
    }

    /**
     * Removes all data (rows). The columns remain.
     */
    public void clearData(){
        this.change(() -> {
            if(!this.items.isEmpty()){
                this.items.clear();
                this.contentModified = true;
            }
            });
    }

    /**
     * Replaces the content of the specified cell.
     *
     * @param pRow The position of the row
     * @param pColumn The position of the column
     * @param pText The new content
     */
    public void setItem(int pRow, int pColumn, String pText){
        this.change(() -> {
            if(pRow < 0 || pRow >= this.items.size() || pColumn < 0 || pColumn >= this.items.get(pRow).size()){
                System.out.println("jltk: Table.setItem(): Die Zelle (Zeile " + pRow + ", Spalte " + pColumn + ") gibt es nicht.");
                return;
            }
            this.items.get(pRow).set(pColumn, pText);
            this.contentModified = true;
            this.fxTableView.refresh();
            });
    }

    /**
     * Returns the number of rows.
     *
     * @return The number of rows
     */
    public int getRowCount(){
        return jltk.util.FxThread.get(() -> this.items.size());
    }

    /**
     * Returns the number of columns.
     *
     * @return The number of columns
     */
    public int getColumnCount(){
        return jltk.util.FxThread.get(() -> this.fxTableView.getColumns().size());
    }

    /**
     * Returns the content of the specified cell. If the cell does not exist, null is returned.
     *
     * @param pRow The position of the row
     * @param pColumn The position of the column
     * @return The content of the cell or null
     */
    public String getItem(int pRow, int pColumn){
        return jltk.util.FxThread.<String>get(() -> {
            if(pRow < this.getRowCount() && pColumn < this.getColumnCount() && pRow >=0 && pColumn >= 0){
                return this.items.get(pRow).get(pColumn);
            }else{
                return null;
            }
            });
    }

    /**
     * Returns the whole content of the table as 2D array (array[row][column]).
     *
     * @return The content of the table
     */
    public String[][] getItems(){
        return jltk.util.FxThread.<String[][]>get(() -> {
            String[][] itemsArray = new String[this.getRowCount()][this.getColumnCount()];
            for(int i=0;i<this.items.size();i++){
                itemsArray[i] = this.items.get(i).toArray(new String[this.getColumnCount()]);
            }
            return itemsArray;
            });
    }

    /**
     * Returns the specified row as string array. If the row does not exist, null is returned.
     *
     * @param pIndex The position of the row
     * @return The row or null
     */
    public String[] getRow(int pIndex){
        return jltk.util.FxThread.<String[]>get(() -> {
            if(pIndex < this.getRowCount()){
                return this.items.get(pIndex).toArray(new String[0]);
            }else{
                return null;
            }
            });
    }

    /**
     * Returns the specified column as string array. If the column does not exist, null is returned.
     *
     * @param pIndex The position of the column
     * @return The column or null
     */
    public String[] getColumn(int pIndex){
        return jltk.util.FxThread.<String[]>get(() -> {
            if(pIndex<this.getColumnCount()){
                String[] column = new String[this.getRowCount()];
                int row = 0;
                for(java.util.ArrayList<String> item : this.items){
                    try{
                        column[row] = item.get(pIndex);
                    }catch(Exception e){
                        e.printStackTrace();
                    }
                    row++;
                }
                return column;
            }else{
                return null;
            }
            });
    }

    /**
     * Returns the position of the selected row, -1 if nothing is selected. If several rows are selected
     * (see enableMultiSelection()), the smallest position is returned; getSelectedRowsIndices() returns all.
     *
     * @return The position of the selected row or -1
     */
    public int getSelectedRowIndex(){
        return jltk.util.FxThread.<Integer>get(() -> {
            if(this.fxTableView.getSelectionModel() != null){
                return this.fxTableView.getSelectionModel().getSelectedIndex();
            }
            return -1;
            });
    }

    /**
     * Returns the position of the column of the selected cell, -1 if nothing is selected. If several
     * cells are selected, the column of the first selected cell is returned; getSelectedCellsIndices()
     * returns all. With row selection (see enableRowSelection()) the result is always 0.
     *
     * @return The position of the selected column or -1
     */
    public int getSelectedColumnIndex(){
        return jltk.util.FxThread.<Integer>get(() -> {
            if(this.fxTableView.getSelectionModel() != null && !this.fxTableView.getSelectionModel().getSelectedCells().isEmpty()){
                return this.fxTableView.getSelectionModel().getSelectedCells().get(0).getColumn();
            }
            return -1;
            });
    }

    /**
     * Returns the column positions of all selected cells (one entry per selected cell).
     *
     * @return The column positions of the selected cells
     */
    public int[] getSelectedColumnsIndices(){
        return jltk.util.FxThread.<int[]>get(() -> {
            int[][] cellIndices = this.getSelectedCellsIndices();
            int[] indices = new int[cellIndices.length];

            for(int i = 0; i<cellIndices.length; i++){
                indices[i] = cellIndices[i][1];
            }
            return indices;
            });
    }

    /**
     * Returns the positions of all selected rows.
     *
     * @return The positions of the selected rows
     */
    public int[] getSelectedRowsIndices(){
        return jltk.util.FxThread.<int[]>get(() -> {
            if(this.fxTableView.getSelectionModel() != null){
                javafx.collections.ObservableList<Integer> selectedIndices = this.fxTableView.getSelectionModel().getSelectedIndices();
                Integer[] indices = selectedIndices.toArray(new Integer[selectedIndices.size()]);
                int[] intIndices = java.util.Arrays.stream(indices).mapToInt(Integer::intValue).toArray();
                return intIndices;
            }
            return new int[0];
            });
    }

    /**
     * Returns the positions of all selected cells as array with two columns: array[i][0] is the row
     * and array[i][1] the column of the i-th selected cell.
     *
     * @return The positions of the selected cells
     */
    public int[][] getSelectedCellsIndices(){
        return jltk.util.FxThread.<int[][]>get(() -> {
            if(this.fxTableView.getSelectionModel() != null){
                javafx.collections.ObservableList<javafx.scene.control.TablePosition> cells = this.fxTableView.getSelectionModel().getSelectedCells();
                int[][] indices = new int[cells.size()][2];
                int i = 0;
                for(javafx.scene.control.TablePosition cell : cells){
                    indices[i][0]= cell.getRow();
                    indices[i][1]= cell.getColumn();
                    i++;
                }
                return indices;
            }
            return new int[0][2];
            });
    }

    /**
     * Returns the selected row as string array. If nothing is selected, an empty array (length 0) is
     * returned. If several rows are selected, the row with the smallest position is returned;
     * getSelectedRows() returns all.
     *
     * @return The selected row
     */
    public String[] getSelectedRow(){
        return jltk.util.FxThread.<String[]>get(() -> {
            if(this.getSelectedRowIndex() != -1){
                return this.getRow(this.getSelectedRowIndex());
            }else{
                return new String[0];
            }
            });
    }

    /**
     * Returns all selected rows: array[0] is the first selected row, array[1] the second, ...
     * If nothing is selected, the array is empty (length 0).
     *
     * @return The selected rows
     */
    public String[][] getSelectedRows(){
        return jltk.util.FxThread.<String[][]>get(() -> {
            int[] rowIndices = this.getSelectedRowsIndices();
            String[][] rows = new String[rowIndices.length][this.getColumnCount()];
            for(int i=0; i<rowIndices.length;i++){
                rows[i] = this.getRow(rowIndices[i]);
            }
            return rows;
            });
    }

    /**
     * Returns the column of the selected cell as string array. If nothing is selected, an empty array
     * (length 0) is returned.
     *
     * @return The selected column
     */
    public String[] getSelectedColumn(){
        return jltk.util.FxThread.<String[]>get(() -> {
            if(this.getSelectedColumnIndex() != -1){
                return this.getColumn(this.getSelectedColumnIndex());
            }else{
                return new String[0];
            }
            });
    }

    /**
     * Returns the columns of all selected cells: array[i] is the column of the i-th selected cell.
     *
     * @return The selected columns
     */
    public String[][] getSelectedColumns(){
        return jltk.util.FxThread.<String[][]>get(() -> {
            int[] columnIndices = this.getSelectedColumnsIndices();
            String[][] columns = new String[columnIndices.length][this.getRowCount()];
            for(int i=0; i<columnIndices.length;i++){
                columns[i] = this.getColumn(columnIndices[i]);
            }
            return columns;
            });
    }

    /**
     * Returns the contents of all selected cells.
     *
     * @return The contents of the selected cells
     */
    public String[] getSelectedItems(){
        return jltk.util.FxThread.<String[]>get(() -> {
            int[][] itemsIndices = this.getSelectedCellsIndices();
            String[] items = new String[itemsIndices.length];
            for(int i = 0; i< itemsIndices.length; i++){
                items[i] = this.getItem(itemsIndices[i][0], itemsIndices[i][1]);
            }
            return items;
            });
    }

    /**
     * Returns the content of the selected cell. If nothing is selected, an empty string is returned.
     *
     * @return The content of the selected cell
     */
    public String getSelectedItem(){
        return jltk.util.FxThread.<String>get(() -> {
            String item = this.getItem(this.getSelectedRowIndex(), this.getSelectedColumnIndex());
            if(item == null){
                return "";
            }else{
                return item;
            }
            });
    }

    /**
     * Returns true, if the specified cell is selected. With row selection (see enableRowSelection()) it
     * returns true, if the row is selected, no matter what pColumn is.
     *
     * @param pRow The position of the row
     * @param pColumn The position of the column
     * @return true, if the cell is selected
     */
    public boolean isSelected(int pRow, int pColumn){
        return jltk.util.FxThread.<Boolean>get(() -> {
            try{
                return this.fxTableView.getSelectionModel().isSelected(pRow, this.fxTableView.getColumns().get(pColumn));
            }catch(Exception e){
                return false;
            }
            });
    }

    /**
     * Returns true, if the specified row is selected.
     *
     * @param pRow The position of the row
     * @return true, if the row is selected
     */
    public boolean isSelected(int pRow){
        return jltk.util.FxThread.<Boolean>get(() -> {
            if(this.fxTableView.getSelectionModel() != null){
                return this.fxTableView.getSelectionModel().isSelected(pRow);
            }
            return false;
            });
    }

    /**
     * Sets the width of the specified column.
     *
     * @param pIndex The position of the column
     * @param pWidth The new width in pixels
     */
    public void setColumnWidth(int pIndex, int pWidth){
        jltk.util.FxThread.run(() -> {
            try{
                this.fxTableView.getColumns().get(pIndex).setPrefWidth(pWidth);
            }catch(Exception e){
                e.printStackTrace();
            }
            });
    }

    /**
     * Sets the width of all columns.
     *
     * @param pWidth The new width in pixels
     */
    public void setColumnWidth(int pWidth){
        jltk.util.FxThread.run(() -> {
            for(int i = 0; i<this.getColumnCount();i++){
                try{
                    this.fxTableView.getColumns().get(i).setPrefWidth(pWidth);
                }catch(Exception e){
                    e.printStackTrace();
                }
            }
            });
    }

    /**
     * Adjusts the widths of the columns, so that all columns fit into the visible part of the table.
     */
    public void autosize(){
        jltk.util.FxThread.run(() -> {
            double overallWidth = 0;
            int columnCount = this.getColumnCount();
            for(int i=0; i<columnCount; i++){
                overallWidth += this.fxTableView.getColumns().get(i).getWidth();
            }
            double extraSpace = (this.getWidth()-overallWidth)/columnCount;
            for(int i=0; i<columnCount; i++){
                this.setColumnWidth(i,(int)(this.fxTableView.getColumns().get(i).getWidth()+extraSpace));
            }
            });
    }

    /**
     * Selects the specified row.
     *
     * @param pRow The position of the row
     */
    public void select(int pRow){
        jltk.util.FxThread.run(() -> {
            if(this.fxTableView.getSelectionModel() != null){
                this.fxTableView.getSelectionModel().select(pRow);
            }
            });
    }

    /**
     * Selects the specified cell.
     *
     * @param pRow The position of the row
     * @param pColumn The position of the column
     */
    public void select(int pRow, int pColumn){
        jltk.util.FxThread.run(() -> {
            if(this.fxTableView.getSelectionModel() != null){
                this.fxTableView.getSelectionModel().select(pRow, this.fxTableView.getColumns().get(pColumn));
            }
            });
    }

    /**
     * Selects all cells. This only works if multi-selection is enabled (see enableMultiSelection()).
     */
    public void selectAll(){
        jltk.util.FxThread.run(() -> {
            if(this.fxTableView.getSelectionModel() != null){
                this.fxTableView.getSelectionModel().selectAll();
            }
            });
    }

    /**
     * Deselects the specified row.
     *
     * @param pRow The position of the row
     */
    public void deselect(int pRow){
        jltk.util.FxThread.run(() -> {
            if(this.fxTableView.getSelectionModel() != null){
                this.fxTableView.getSelectionModel().clearSelection(pRow);
            }
            });
    }

    /**
     * Deselects the specified cell.
     *
     * @param pRow The position of the row
     * @param pColumn The position of the column
     */
    public void deselect(int pRow, int pColumn){
        jltk.util.FxThread.run(() -> {
            if(this.fxTableView.getSelectionModel() != null){
                this.fxTableView.getSelectionModel().clearSelection(pRow, this.fxTableView.getColumns().get(pColumn));
            }
            });
    }

    /**
     * Removes the whole selection.
     */
    public void deselectAll(){
        jltk.util.FxThread.run(() -> {
            if(this.fxTableView.getSelectionModel() != null){
                this.fxTableView.getSelectionModel().clearSelection();
            }
            });
    }

    /**
     * The user cannot select cells or rows. enableCellSelection() or enableRowSelection() enable it again.
     */
    public void disableSelection(){
        jltk.util.FxThread.run(() -> this.fxTableView.setSelectionModel(null));
    }

    /**
     * The user selects single cells. enableMultiSelection() allows to select several cells.
     */
    public void enableCellSelection(){
        jltk.util.FxThread.run(() -> {
            if(this.fxTableView.getSelectionModel() == null){
                this.fxTableView.setSelectionModel(this.defaultSelectionModel);
            }
            this.fxTableView.getSelectionModel().setCellSelectionEnabled(true);
            });
    }

    /**
     * The user selects whole rows. enableMultiSelection() allows to select several rows.
     */
    public void enableRowSelection(){
        jltk.util.FxThread.run(() -> {
            if(this.fxTableView.getSelectionModel() == null){
                this.fxTableView.setSelectionModel(this.defaultSelectionModel);
            }
            this.fxTableView.getSelectionModel().setCellSelectionEnabled(false);
            });
    }

    /**
     * The user can select several cells or rows (with the control or shift key), depending on
     * enableCellSelection() and enableRowSelection().
     */
    public void enableMultiSelection(){
        jltk.util.FxThread.run(() -> {
            if(this.fxTableView.getSelectionModel() != null){
                this.fxTableView.getSelectionModel().setSelectionMode(javafx.scene.control.SelectionMode.MULTIPLE);
            }
            });
    }

    /**
     * The user can select only one cell or row at a time (default), depending on enableCellSelection()
     * and enableRowSelection().
     */
    public void enableSingleSelection(){
        jltk.util.FxThread.run(() -> {
            if(this.fxTableView.getSelectionModel() != null){
                this.fxTableView.getSelectionModel().setSelectionMode(javafx.scene.control.SelectionMode.SINGLE);
            }
            });
    }

    /**
     * Makes the specified column of this table editable. The user can change a cell with a double click.
     * After the change the methods set with setOnCellEdited and setOnContentChanged are invoked.
     *
     * @param pColumn The index of the column (first column has index 0)
     */
    public void enableEditable(int pColumn){
        jltk.util.FxThread.run(() -> {
            if(pColumn >= 0 && pColumn < this.getColumnCount()){
                this.fxTableView.setEditable(true);
                javafx.scene.control.TableColumn<java.util.ArrayList<String>, String> column =(javafx.scene.control.TableColumn<java.util.ArrayList<String>, String>) this.fxTableView.getColumns().get(pColumn);
                column.setCellFactory(javafx.scene.control.cell.TextFieldTableCell.forTableColumn());
                column.setOnEditCommit((event) -> {
                        // The edited cell (not the selected one): row from the event, column from the table
                        int row = event.getTablePosition().getRow();
                        int col = this.fxTableView.getColumns().indexOf(event.getTableColumn());
                        this.change(() -> {
                            this.setItem(row, col, event.getNewValue()); // Put the new value into the underlying data.
                            this.runMethodByName(this.onCellEdited);
                            });
                    });
            }
            });
    }

    /**
     * Makes all columns of this table editable. The user can change a cell with a double click.
     * After the change the methods set with setOnCellEdited and setOnContentChanged are invoked.
     * Columns added later are not editable.
     */
    public void enableEditable(){
        jltk.util.FxThread.run(() -> {
            for(int i=0; i<this.getColumnCount();i++){
                this.enableEditable(i);
            }
            });
    }

    /**
     * The user cannot change the cells (default).
     */
    public void disableEditable(){
        jltk.util.FxThread.run(() -> this.fxTableView.setEditable(false));
    }

    /**
     * Sets the name of the method, which is invoked, if the selection changes.
     *
     * @param pMethodName The name of a method without parameters in the subclass of App
     */
    public void setOnCellSelected(String pMethodName){
        this.onCellSelected = pMethodName;
    }

    /**
     * Sets the name of the method, which is invoked, if the user has edited a cell
     * (see enableEditable()).
     *
     * @param pMethodName The name of a method without parameters in the subclass of App
     */
    public void setOnCellEdited(String pMethodName){
        this.onCellEdited = pMethodName;
    }

    /**
     * Sets the name of the method, which is invoked, if the data of the table change. This happens
     * on every change of the data, by the program (e.g. appendRow(), setItem(), setItems(), clearData())
     * or by the user (editing a cell). A method like setItems(), which makes many changes, invokes the
     * method only once. Changes of the table inside this method do not invoke the method again.
     *
     * @param pMethodName The name of a method without parameters in the subclass of App
     */
    public void setOnContentChanged(String pMethodName){
        this.onContentChanged = pMethodName;
    }

}
