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

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * An object of the class DatabaseConnector connects to a relational database. SQL statements can be
 * sent to the database with executeStatement. The result of a query (SELECT) can be read with
 * getCurrentQueryResult, the error message of the last statement with getErrorMessage.
 * <p>
 * <b>SQLite or MySQL/MariaDB:</b> If pIP is empty (or null) or pDatabase ends with .db, .db3, .sqlite
 * or .sqlite3, pDatabase is the file of an SQLite database; pIP, pPort, pUsername and pPassword are
 * ignored. Otherwise the connector connects to the MySQL or MariaDB server pIP:pPort.
 * </p>
 * <p>
 * The JDBC driver must be available, in BlueJ e.g. as jar file in the folder +libs of the project
 * (sqlite-jdbc for SQLite, mysql-connector-j or mariadb-java-client for MySQL/MariaDB).
 * </p>
 * <p>Example:</p>
 * <pre>
 * DatabaseConnector db = new DatabaseConnector("", 0, "schule.db", "", "");
 * db.executeStatement("SELECT name, vorname FROM schueler");
 * QueryResult result = db.getCurrentQueryResult();
 * if(result != null){
 *     for(int i = 0; i &lt; result.getRowCount(); i++){
 *         System.out.println(result.getData()[i][0] + ", " + result.getData()[i][1]);
 *     }
 * }else{
 *     System.out.println(db.getErrorMessage());
 * }
 * </pre>
 * <p>The behaviour corresponds to the class DatabaseConnector of the NRW Zentralabitur.</p>
 *
 * @author M. Schulte
 * @version 08.12.2026
 */
public class DatabaseConnector
{
    private Connection connection;
    private QueryResult currentQueryResult;
    private String message;

    /**
     * Creates a DatabaseConnector and connects to the database pDatabase, which can be reached at the
     * IP address pIP and the port pPort, with the user name pUsername and the password pPassword.
     * For an SQLite database (pIP empty or pDatabase ends with .db, .db3, .sqlite or .sqlite3)
     * pDatabase is the file name and the other parameters are ignored.
     * If the connection fails, getErrorMessage() returns the reason.
     *
     * @param pIP The IP address or host name of the database server (empty for SQLite)
     * @param pPort The port of the database server (e.g. 3306 for MySQL)
     * @param pDatabase The name of the database or the file of an SQLite database
     * @param pUsername The user name
     * @param pPassword The password
     */
    public DatabaseConnector(String pIP, int pPort, String pDatabase, String pUsername, String pPassword)
    {
        this.connection = null;
        this.currentQueryResult = null;
        this.message = null;
        try{
            if(isSQLite(pIP, pDatabase)){
                java.io.File file = new java.io.File(pDatabase);
                if(!file.exists()){
                    System.out.println("jltk: Die Datei " + file.getAbsolutePath() + " existiert nicht. Es wird eine neue, leere Datenbank angelegt.");
                }
                this.connection = this.connect("jdbc:sqlite:" + pDatabase, null, null,
                    "sqlite-jdbc (z. B. sqlite-jdbc-3.x.jar)");
            }else{
                String address = "//" + pIP + ":" + pPort + "/" + pDatabase;
                try{
                    this.connection = this.connect("jdbc:mysql:" + address, pUsername, pPassword, null);
                }
                catch(SQLException e){
                    if(!isMissingDriver(e)){
                        throw e;
                    }
                    // no MySQL driver: try the MariaDB driver
                    this.connection = this.connect("jdbc:mariadb:" + address, pUsername, pPassword,
                        "mysql-connector-j oder mariadb-java-client");
                }
            }
        }
        catch(Exception e){
            this.connection = null;
            this.message = e.getMessage();
        }
    }

    /**
     * Returns true, if the parameters describe an SQLite database. (For internal use)
     */
    private static boolean isSQLite(String pIP, String pDatabase)
    {
        if(pIP == null || pIP.trim().isEmpty()){
            return true;
        }
        String name = (pDatabase == null) ? "" : pDatabase.toLowerCase();
        return name.endsWith(".db") || name.endsWith(".db3") || name.endsWith(".sqlite") || name.endsWith(".sqlite3");
    }

    /**
     * Returns true, if the exception says that there is no suitable JDBC driver. (For internal use)
     */
    private static boolean isMissingDriver(SQLException pException)
    {
        return pException.getMessage() != null && pException.getMessage().toLowerCase().contains("no suitable driver");
    }

    /**
     * Opens a connection. If no driver is available and pDriverName is not null, the exception
     * gets an understandable message. (For internal use)
     */
    private Connection connect(String pUrl, String pUsername, String pPassword, String pDriverName) throws SQLException
    {
        try{
            if(pUsername == null){
                return DriverManager.getConnection(pUrl);
            }
            return DriverManager.getConnection(pUrl, pUsername, pPassword);
        }
        catch(SQLException e){
            if(pDriverName != null && isMissingDriver(e)){
                throw new SQLException("Kein passender JDBC-Treiber gefunden. Lege die Bibliothek " + pDriverName
                    + " als jar-Datei in den Ordner +libs des BlueJ-Projekts und starte BlueJ neu.", e);
            }
            throw e;
        }
    }

    /**
     * Sends the SQL statement pSQLStatement to the database. If the statement returns a result
     * table (e.g. SELECT), it can be read with getCurrentQueryResult(). Otherwise (e.g. INSERT,
     * UPDATE, DELETE or an error) getCurrentQueryResult() returns null. getErrorMessage() returns
     * the error message or null, if there was no error.
     *
     * @param pSQLStatement The SQL statement
     */
    public void executeStatement(String pSQLStatement)
    {
        this.currentQueryResult = null;
        this.message = null;
        if(this.connection == null){
            this.message = "Es besteht keine Verbindung zur Datenbank.";
            return;
        }
        if(pSQLStatement == null){
            this.message = "Die SQL-Anweisung ist null.";
            return;
        }
        try(Statement statement = this.connection.createStatement()){
            if(statement.execute(pSQLStatement)){
                try(ResultSet resultSet = statement.getResultSet()){
                    ResultSetMetaData metaData = resultSet.getMetaData();
                    int columnCount = metaData.getColumnCount();
                    String[] columnNames = new String[columnCount];
                    String[] columnTypes = new String[columnCount];
                    for(int i = 0; i < columnCount; i++){
                        columnNames[i] = metaData.getColumnLabel(i + 1);
                        columnTypes[i] = metaData.getColumnTypeName(i + 1);
                    }
                    ArrayList<String[]> rows = new ArrayList<String[]>();
                    while(resultSet.next()){
                        String[] row = new String[columnCount];
                        for(int i = 0; i < columnCount; i++){
                            row[i] = resultSet.getString(i + 1);
                        }
                        rows.add(row);
                    }
                    this.currentQueryResult = new QueryResult(rows.toArray(new String[0][]), columnNames, columnTypes);
                }
            }
        }
        catch(Exception e){
            this.currentQueryResult = null;
            this.message = e.getMessage();
        }
    }

    /**
     * Returns the result of the last statement sent with executeStatement as QueryResult.
     * If no statement was sent yet or the last statement returned no result table (e.g. INSERT
     * or an error), null is returned.
     *
     * @return The result of the last query or null
     */
    public QueryResult getCurrentQueryResult()
    {
        return this.currentQueryResult;
    }

    /**
     * Returns the error message of the last database operation (connecting or executeStatement)
     * or null, if there was no error.
     *
     * @return The error message or null
     */
    public String getErrorMessage()
    {
        return this.message;
    }

    /**
     * Closes the connection to the database. Afterwards no statements can be sent.
     */
    public void close()
    {
        try{
            if(this.connection != null){
                this.connection.close();
            }
        }
        catch(Exception e){
            this.message = e.getMessage();
        }
        this.connection = null;
    }
}
