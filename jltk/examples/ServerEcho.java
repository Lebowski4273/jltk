package jltk.examples;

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
import jltk.net.*;

/**
 * Example for a server: The echo server waits on port 7777 for clients. It greets every new
 * client and sends every received message back to its sender. If a client sends "QUIT",
 * the server says goodbye and closes the connection.
 * <p>Test it with ClientTesting or with a terminal: <code>telnet localhost 7777</code></p>
 *
 * @author M. Schulte
 * @version 08.12.2026
 */
public class ServerEcho extends Server
{
    /**
     * Creates the echo server on port 7777.
     */
    public ServerEcho()
    {
        super(7777);
    }

    /**
     * Greets the new client.
     *
     * @param pClientIP The IP address of the client
     * @param pClientPort The port of the client
     */
    public void processNewConnection(String pClientIP, int pClientPort)
    {
        System.out.println("New connection: " + pClientIP + ":" + pClientPort);
        this.send(pClientIP, pClientPort, "Hello " + pClientIP + ":" + pClientPort);
    }

    /**
     * Sends the message back to the client. "QUIT" closes the connection.
     *
     * @param pClientIP The IP address of the client
     * @param pClientPort The port of the client
     * @param pMessage The received message
     */
    public void processMessage(String pClientIP, int pClientPort, String pMessage)
    {
        if(pMessage.equals("QUIT")){
            this.closeConnection(pClientIP, pClientPort);
        }else{
            this.send(pClientIP, pClientPort, "Echo: " + pMessage);
        }
    }

    /**
     * Says goodbye. The message only arrives, if the server closes the connection.
     *
     * @param pClientIP The IP address of the client
     * @param pClientPort The port of the client
     */
    public void processClosingConnection(String pClientIP, int pClientPort)
    {
        System.out.println("Connection closed: " + pClientIP + ":" + pClientPort);
        this.send(pClientIP, pClientPort, "Bye");
    }
}
