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
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Objects of subclasses of the abstract class Client establish a network connection to a server
 * using TCP/IP. After the connection is established, strings can be sent to the server and
 * received from it. Receiving is concurrent: every received message is passed to the method
 * processMessage(String), which must be implemented in the subclass.
 * <p>
 * Sending and receiving work line by line: a line separator is added when a string is sent
 * and removed when a string is received. Errors are handled rudimentarily, so that e.g. an
 * interrupted connection does not crash the program. A closed connection cannot be reopened.
 * </p>
 * <p>Example:</p>
 * <pre>
 * public class EchoClient extends Client
 * {
 *     public EchoClient()
 *     {
 *         super("localhost", 7777);
 *     }
 *
 *     public void processMessage(String pMessage)
 *     {
 *         System.out.println(pMessage);
 *     }
 * }
 * </pre>
 * <p>The behaviour corresponds to the class Client of the NRW Zentralabitur.</p>
 *
 * @author M. Schulte
 * @version 07.12.2026
 */
public abstract class Client
{
    private MessageHandler messageHandler;

    // Inner class MessageHandler: receives the messages from the server in its own thread
    // and passes them to processMessage(String).
    private class MessageHandler extends Thread
    {
        private Socket socket;
        private BufferedReader fromServer;
        private PrintWriter toServer;
        // volatile: the flag is read and written by different threads
        private volatile boolean active;
        private Thread creator;

        /**
         * Creates the connection to the server and starts receiving.
         *
         * @param pServerIP The IP address or host name of the server
         * @param pServerPort The port of the service
         */
        private MessageHandler(String pServerIP, int pServerPort)
        {
            try{
                this.socket = new Socket(pServerIP, pServerPort);
                this.toServer = new PrintWriter(new OutputStreamWriter(this.socket.getOutputStream(), StandardCharsets.UTF_8), true);
                this.fromServer = new BufferedReader(new InputStreamReader(this.socket.getInputStream(), StandardCharsets.UTF_8));
            }
            catch(IOException e){
                this.socket = null;
                this.toServer = null;
                this.fromServer = null;
                System.err.println("jltk: Keine Verbindung zu " + pServerIP + ":" + pServerPort + " (" + e.getMessage() + ")");
            }
            // The flag has to be set before the thread starts, otherwise run() may end at once.
            this.active = (this.socket != null);
            this.creator = Thread.currentThread();
            if(this.active){
                this.start();
            }
        }

        /**
         * Receives messages until the connection is closed.
         */
        public void run()
        {
            waitForConstructor(this.creator, Client.this);
            while(this.active){
                String message = this.receive();
                if(message != null){
                    processMessage(message);
                }else{
                    this.close();
                }
            }
        }

        /**
         * Waits for a line from the server. Returns null, if the connection is interrupted or closed.
         */
        private String receive()
        {
            try{
                return this.fromServer.readLine();
            }
            catch(IOException e){
                return null;
            }
        }

        /**
         * Sends pMessage to the server, if the connection is active.
         */
        private void send(String pMessage)
        {
            if(this.active){
                this.toServer.println(pMessage);
            }
        }

        /**
         * Closes the connection. If the connection is already closed, nothing happens.
         */
        private synchronized void close()
        {
            if(this.active){
                this.active = false;
                try{
                    this.socket.close();
                }
                catch(IOException e){
                    // endpoint does not exist anymore: nothing happens
                }
            }
        }
    }

    /**
     * Creates a client, which connects to the server with the IP address (or host name) pServerIP
     * on the port pServerPort. If the server cannot be reached, the client is not connected
     * and a message is printed on the console.
     *
     * @param pServerIP The IP address or host name of the server
     * @param pServerPort The port of the service
     */
    public Client(String pServerIP, int pServerPort)
    {
        this.messageHandler = new MessageHandler(pServerIP, pServerPort);
    }

    /**
     * Returns true, if the client is connected to the server, else false.
     *
     * @return true, if the client is connected, else false
     */
    public boolean isConnected()
    {
        return this.messageHandler.active;
    }

    /**
     * Sends pMessage followed by a line separator to the server. If the client is not connected,
     * nothing happens.
     *
     * @param pMessage The message to be sent
     */
    public void send(String pMessage)
    {
        this.messageHandler.send(pMessage);
    }

    /**
     * Closes the connection to the server. If the client is not connected, nothing happens.
     */
    public void close()
    {
        this.messageHandler.close();
    }

    /**
     * This method is invoked for every message received from the server. It runs concurrently
     * in its own thread and must be implemented in the subclass.
     *
     * @param pMessage The received message without line separator
     */
    public abstract void processMessage(String pMessage);
    /**
     * Waits until the thread pCreator has finished the constructor of pObject, at most one second.
     * Field initializers and the constructor of a subclass run after super(...). Without waiting,
     * the event methods could be invoked while attributes of the subclass are still null.
     * (For internal use)
     *
     * @param pCreator The thread that creates pObject
     * @param pObject The object under construction
     */
    private static void waitForConstructor(Thread pCreator, Object pObject)
    {
        long end = System.currentTimeMillis() + 1000;
        while(System.currentTimeMillis() < end && pCreator.isAlive() && isConstructing(pCreator, pObject.getClass())){
            try{
                Thread.sleep(5);
            }
            catch(InterruptedException e){
                return;
            }
        }
    }

    /**
     * Returns true, if pThread currently runs a constructor of pClass or one of its superclasses.
     * (For internal use)
     */
    private static boolean isConstructing(Thread pThread, Class<?> pClass)
    {
        for(StackTraceElement frame : pThread.getStackTrace()){
            if(frame.getMethodName().equals("<init>")){
                for(Class<?> c = pClass; c != null; c = c.getSuperclass()){
                    if(c.getName().equals(frame.getClassName())){
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
