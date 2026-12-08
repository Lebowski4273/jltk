package jltk.net;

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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Objects of the class Connection establish a network connection to a server using TCP/IP.
 * After the connection is established, strings can be sent to the server and received from it.
 * Sending and receiving work line by line: a line separator is added when a string is sent
 * and removed when a string is received.
 * <p>
 * Receiving is not concurrent: receive() waits until a line from the server arrives.
 * Errors are handled rudimentarily, so that e.g. using an interrupted or closed connection
 * does not crash the program. A closed connection cannot be reopened.
 * </p>
 * <p>The behaviour corresponds to the class Connection of the NRW Zentralabitur.</p>
 *
 * @author M. Schulte
 * @version 07.12.2026
 */
public class Connection
{
    private Socket socket;
    private BufferedReader fromServer;
    private PrintWriter toServer;

    /**
     * Creates a connection to the server with the IP address (or host name) pServerIP
     * on the port pServerPort. If the server cannot be reached, the connection is not
     * established and a message is printed on the console.
     *
     * @param pServerIP The IP address or host name of the server
     * @param pServerPort The port of the service
     */
    public Connection(String pServerIP, int pServerPort)
    {
        try{
            this.socket = new Socket(pServerIP, pServerPort);
            this.toServer = new PrintWriter(new java.io.OutputStreamWriter(this.socket.getOutputStream(), StandardCharsets.UTF_8), true);
            this.fromServer = new BufferedReader(new InputStreamReader(this.socket.getInputStream(), StandardCharsets.UTF_8));
        }
        catch(Exception e){
            this.socket = null;
            this.toServer = null;
            this.fromServer = null;
            System.err.println("jltk: Keine Verbindung zu " + pServerIP + ":" + pServerPort + " (" + e.getMessage() + ")");
        }
    }

    /**
     * Waits until a line from the server arrives and returns it without the line separator.
     * If the connection is not established, interrupted or closed, null is returned.
     *
     * @return The received line or null
     */
    public String receive()
    {
        if(this.fromServer != null){
            try{
                return this.fromServer.readLine();
            }
            catch(IOException e){
                // connection interrupted or closed: null is returned
            }
        }
        return null;
    }

    /**
     * Sends pMessage followed by a line separator to the server. If the connection is not
     * established or closed, nothing happens.
     *
     * @param pMessage The message to be sent
     */
    public void send(String pMessage)
    {
        if(this.toServer != null){
            this.toServer.println(pMessage);
        }
    }

    /**
     * Closes the connection. If the connection is not established or already closed,
     * nothing happens.
     */
    public void close()
    {
        if(this.socket != null && !this.socket.isClosed()){
            try{
                this.socket.close();
            }
            catch(IOException e){
                // endpoint does not exist anymore: nothing happens
            }
        }
    }
}
