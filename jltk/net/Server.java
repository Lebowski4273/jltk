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
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * Objects of subclasses of the abstract class Server offer a service, so that clients can connect
 * to the server using TCP/IP. Accepting connections, receiving messages and closing connections
 * happen concurrently. The subclass must react to these events by implementing the methods
 * processNewConnection, processMessage and processClosingConnection.
 * <p>
 * A client is identified by its IP address and port. Sending and receiving work line by line:
 * a line separator is added when a string is sent and removed when a string is received.
 * Errors are handled rudimentarily, so that e.g. an interrupted connection does not crash
 * the program. A closed connection cannot be reopened.
 * </p>
 * <p>Example:</p>
 * <pre>
 * public class EchoServer extends Server
 * {
 *     public EchoServer()
 *     {
 *         super(7777);
 *     }
 *
 *     public void processNewConnection(String pClientIP, int pClientPort)
 *     {
 *         this.send(pClientIP, pClientPort, "Welcome");
 *     }
 *
 *     public void processMessage(String pClientIP, int pClientPort, String pMessage)
 *     {
 *         this.send(pClientIP, pClientPort, pMessage);
 *     }
 *
 *     public void processClosingConnection(String pClientIP, int pClientPort)
 *     {
 *         System.out.println(pClientIP + ":" + pClientPort + " left");
 *     }
 * }
 * </pre>
 * <p>The behaviour corresponds to the class Server of the NRW Zentralabitur.</p>
 *
 * @author M. Schulte
 * @version 07.12.2026
 */
public abstract class Server
{
    private NewConnectionHandler connectionHandler;
    private ArrayList<ClientMessageHandler> messageHandlers;

    // Inner class NewConnectionHandler: waits in its own thread for new connections.
    private class NewConnectionHandler extends Thread
    {
        private ServerSocket serverSocket;
        // volatile: the flag is read and written by different threads
        private volatile boolean active;
        private Thread creator;

        /**
         * Opens the port pPort and starts waiting for connections. If the port cannot
         * be opened (e.g. because it is already in use), the server is not open.
         */
        private NewConnectionHandler(int pPort)
        {
            try{
                this.serverSocket = new ServerSocket(pPort);
            }
            catch(Exception e){
                this.serverSocket = null;
                System.err.println("jltk: Der Port " + pPort + " kann nicht geöffnet werden (" + e.getMessage() + ")");
            }
            // The flag has to be set before the thread starts, otherwise run() may end at once.
            this.active = (this.serverSocket != null);
            this.creator = Thread.currentThread();
            if(this.active){
                this.start();
            }
        }

        /**
         * Accepts new connections until the server is closed.
         */
        public void run()
        {
            // New connections wait in the queue of the server socket meanwhile.
            waitForConstructor(this.creator, Server.this);
            while(this.active){
                try{
                    Socket clientSocket = this.serverSocket.accept();
                    ClientMessageHandler handler = new ClientMessageHandler(clientSocket);
                    if(handler.isActive()){
                        addClientMessageHandler(handler);
                        processNewConnection(handler.getClientIP(), handler.getClientPort());
                        // Receiving starts after processNewConnection, so processMessage is never
                        // invoked before processNewConnection for the same client.
                        handler.start();
                    }
                }
                catch(IOException e){
                    // The connection could not be accepted or the server socket was closed:
                    // nothing happens.
                }
            }
        }

        /**
         * Stops accepting new connections.
         */
        private void close()
        {
            this.active = false;
            if(this.serverSocket != null){
                try{
                    this.serverSocket.close();
                }
                catch(IOException e){
                    // already closed: nothing happens
                }
            }
        }
    }

    // Inner class ClientMessageHandler: holds the connection to one client and receives
    // its messages in its own thread.
    private class ClientMessageHandler extends Thread
    {
        private Socket clientSocket;
        private BufferedReader fromClient;
        private PrintWriter toClient;
        private String clientIP;
        private int clientPort;
        // volatile: the flag is read and written by different threads
        private volatile boolean active;

        /**
         * Creates the handler for the connection pClientSocket. The thread is started later.
         */
        private ClientMessageHandler(Socket pClientSocket)
        {
            try{
                this.clientSocket = pClientSocket;
                this.clientIP = pClientSocket.getInetAddress().getHostAddress();
                this.clientPort = pClientSocket.getPort();
                this.toClient = new PrintWriter(new OutputStreamWriter(pClientSocket.getOutputStream(), StandardCharsets.UTF_8), true);
                this.fromClient = new BufferedReader(new InputStreamReader(pClientSocket.getInputStream(), StandardCharsets.UTF_8));
                this.active = true;
            }
            catch(IOException e){
                this.active = false;
            }
        }

        /**
         * Receives messages until the connection is closed. If the client closes the
         * connection, the handler is removed and processClosingConnection is invoked.
         */
        public void run()
        {
            while(this.active){
                String message = this.receive();
                if(message != null){
                    processMessage(this.clientIP, this.clientPort, message);
                }else if(this.deactivate()){
                    // The client closed the connection (and not the server).
                    this.closeSocket();
                    removeClientMessageHandler(this);
                    processClosingConnection(this.clientIP, this.clientPort);
                }
            }
        }

        /**
         * Waits for a line from the client. Returns null, if the connection is interrupted or closed.
         */
        private String receive()
        {
            try{
                return this.fromClient.readLine();
            }
            catch(IOException e){
                return null;
            }
        }

        /**
         * Sends pMessage to the client, as long as the socket is open.
         */
        private void send(String pMessage)
        {
            if(!this.clientSocket.isClosed()){
                this.toClient.println(pMessage);
            }
        }

        /**
         * Marks the connection as closed. Returns true, if it was active before. Because this
         * method is synchronized, only one thread (receiving thread or server) can close the
         * connection, so processClosingConnection is invoked exactly once.
         */
        private synchronized boolean deactivate()
        {
            if(this.active){
                this.active = false;
                return true;
            }
            return false;
        }

        /**
         * Closes the socket of this connection.
         */
        private void closeSocket()
        {
            try{
                this.clientSocket.close();
            }
            catch(IOException e){
                // endpoint does not exist anymore: nothing happens
            }
        }

        private boolean isActive()
        {
            return this.active;
        }

        private String getClientIP()
        {
            return this.clientIP;
        }

        private int getClientPort()
        {
            return this.clientPort;
        }
    }

    /**
     * Creates a server, which waits for connections on the port pPort. If the port cannot be
     * opened (e.g. because it is already in use), the server is not open (see isOpen()) and a
     * message is printed on the console.
     *
     * @param pPort The port of the service
     */
    public Server(int pPort)
    {
        // The list must exist before the first client can connect.
        this.messageHandlers = new ArrayList<ClientMessageHandler>();
        this.connectionHandler = new NewConnectionHandler(pPort);
    }

    /**
     * Returns true, if the server accepts new connections, else false.
     *
     * @return true, if the server is open, else false
     */
    public boolean isOpen()
    {
        return this.connectionHandler.active;
    }

    /**
     * Returns true, if there is a connection to the client with the IP address pClientIP and the
     * port pClientPort, else false.
     *
     * @param pClientIP The IP address of the client
     * @param pClientPort The port of the client
     * @return true, if the client is connected, else false
     */
    public boolean isConnectedTo(String pClientIP, int pClientPort)
    {
        ClientMessageHandler handler = this.findClientMessageHandler(pClientIP, pClientPort);
        return handler != null && handler.isActive();
    }

    /**
     * Sends pMessage followed by a line separator to the client with the IP address pClientIP
     * and the port pClientPort. If there is no such connection, nothing happens.
     *
     * @param pClientIP The IP address of the client
     * @param pClientPort The port of the client
     * @param pMessage The message to be sent
     */
    public void send(String pClientIP, int pClientPort, String pMessage)
    {
        ClientMessageHandler handler = this.findClientMessageHandler(pClientIP, pClientPort);
        if(handler != null){
            handler.send(pMessage);
        }
    }

    /**
     * Sends pMessage followed by a line separator to all connected clients.
     *
     * @param pMessage The message to be sent
     */
    public void sendToAll(String pMessage)
    {
        synchronized(this.messageHandlers){
            for(ClientMessageHandler handler : this.messageHandlers){
                handler.send(pMessage);
            }
        }
    }

    /**
     * Closes the connection to the client with the IP address pClientIP and the port pClientPort.
     * Before the connection is closed, processClosingConnection is invoked, so a last message can
     * still be sent to the client. If there is no such connection, nothing happens.
     *
     * @param pClientIP The IP address of the client
     * @param pClientPort The port of the client
     */
    public void closeConnection(String pClientIP, int pClientPort)
    {
        ClientMessageHandler handler = this.findClientMessageHandler(pClientIP, pClientPort);
        if(handler != null && handler.deactivate()){
            processClosingConnection(pClientIP, pClientPort);
            handler.closeSocket();
            this.removeClientMessageHandler(handler);
        }
    }

    /**
     * Closes all connections and stops accepting new connections. For each connection
     * processClosingConnection is invoked before it is closed. A closed server cannot be reopened.
     */
    public void close()
    {
        this.connectionHandler.close();
        // Work on a copy, so the list is not locked while processClosingConnection runs.
        ArrayList<ClientMessageHandler> handlers;
        synchronized(this.messageHandlers){
            handlers = new ArrayList<ClientMessageHandler>(this.messageHandlers);
        }
        for(ClientMessageHandler handler : handlers){
            if(handler.deactivate()){
                processClosingConnection(handler.getClientIP(), handler.getClientPort());
                handler.closeSocket();
                this.removeClientMessageHandler(handler);
            }
        }
    }

    /**
     * This method is invoked, when a new client has connected to the server. It runs concurrently.
     *
     * @param pClientIP The IP address of the client
     * @param pClientPort The port of the client
     */
    public abstract void processNewConnection(String pClientIP, int pClientPort);

    /**
     * This method is invoked for every message received from a client. It runs concurrently.
     *
     * @param pClientIP The IP address of the client
     * @param pClientPort The port of the client
     * @param pMessage The received message without line separator
     */
    public abstract void processMessage(String pClientIP, int pClientPort, String pMessage);

    /**
     * This method is invoked, when a connection ends. If the server closes the connection
     * (closeConnection or close), it is invoked before the connection is closed, so a last
     * message can be sent. If the client closes the connection, it is invoked afterwards.
     *
     * @param pClientIP The IP address of the client
     * @param pClientPort The port of the client
     */
    public abstract void processClosingConnection(String pClientIP, int pClientPort);

    /**
     * Adds pHandler to the list of connections. (For internal use)
     */
    private void addClientMessageHandler(ClientMessageHandler pHandler)
    {
        synchronized(this.messageHandlers){
            this.messageHandlers.add(pHandler);
        }
    }

    /**
     * Removes only pHandler from the list of connections. (For internal use)
     */
    private void removeClientMessageHandler(ClientMessageHandler pHandler)
    {
        synchronized(this.messageHandlers){
            this.messageHandlers.remove(pHandler);
        }
    }

    /**
     * Returns the handler for the client with the IP address pClientIP and the port pClientPort
     * or null, if there is no such connection. (For internal use)
     */
    private ClientMessageHandler findClientMessageHandler(String pClientIP, int pClientPort)
    {
        synchronized(this.messageHandlers){
            for(ClientMessageHandler handler : this.messageHandlers){
                if(handler.getClientIP().equals(pClientIP) && handler.getClientPort() == pClientPort){
                    return handler;
                }
            }
            return null;
        }
    }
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
