package jltk.db;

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
 * An object of the class QueryResult holds the result table of a database query, which was sent
 * with the method executeStatement of a DatabaseConnector. Objects of this class are only created
 * by the class DatabaseConnector, so there is no public constructor.
 * <p>
 * The entries of the table are strings. getData()[row][column] is the entry in the given row and
 * column, starting with 0. SQL NULL values are null.
 * </p>
 * <p>The behaviour corresponds to the class QueryResult of the NRW Zentralabitur.</p>
 *
 * @author M. Schulte
 * @version 08.12.2026
 */
public class QueryResult
{
    private String[][] data;
    private String[] columnNames;
    private String[] columnTypes;

    /**
     * Creates a QueryResult. Only used by DatabaseConnector.
     *
     * @param pData The entries of the table: pData[row][column]
     * @param pColumnNames The names of the columns
     * @param pColumnTypes The types of the columns, as defined in the database
     */
    QueryResult(String[][] pData, String[] pColumnNames, String[] pColumnTypes)
    {
        this.data = pData;
        this.columnNames = pColumnNames;
        this.columnTypes = pColumnTypes;
    }

    /**
     * Returns the entries of the result table as two-dimensional array of strings. The first index
     * is the row, the second the column: getData()[row][column]. SQL NULL values are null.
     *
     * @return The entries of the result table
     */
    public String[][] getData()
    {
        return this.data;
    }

    /**
     * Returns the names of the columns of the result table.
     *
     * @return The names of the columns
     */
    public String[] getColumnNames()
    {
        return this.columnNames;
    }

    /**
     * Returns the types of the columns of the result table, as defined in the database
     * (e.g. "VARCHAR" or "INTEGER").
     *
     * @return The types of the columns
     */
    public String[] getColumnTypes()
    {
        return this.columnTypes;
    }

    /**
     * Returns the number of rows of the result table.
     *
     * @return The number of rows
     */
    public int getRowCount()
    {
        if(this.data == null){
            return 0;
        }
        return this.data.length;
    }

    /**
     * Returns the number of columns of the result table.
     *
     * @return The number of columns
     */
    public int getColumnCount()
    {
        if(this.columnNames == null){
            return 0;
        }
        return this.columnNames.length;
    }
}
