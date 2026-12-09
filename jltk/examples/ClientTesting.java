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
 * Example for a client: The client connects to the echo server (see ServerEcho) on the same
 * computer and prints every received message on the console. Use send(String) to send messages,
 * "QUIT" asks the server to close the connection.
 *
 * @author M. Schulte
 * @version 08.12.2026
 */
public class ClientTesting extends Client
{
    /**
     * Creates the client and connects it to localhost on port 7777.
     */
    public ClientTesting()
    {
        super("localhost", 7777);
    }

    /**
     * Prints the received message on the console.
     *
     * @param pMessage The received message
     */
    public void processMessage(String pMessage)
    {
        System.out.println(pMessage);
    }
}
