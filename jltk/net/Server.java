package jltk.net;

import java.util.ArrayList; 
import java.util.List;
import java.util.Collections;
import java.net.*;
import java.io.*;
import java.util.Iterator;

public abstract class Server
{
    private NewConnectionHandler connectionHandler;
    private List<ClientHandler> clientHandlers;

    private class NewConnectionHandler extends Thread
    {
        private ServerSocket serverSocket;
        private boolean active;

        public NewConnectionHandler(int pPort){
            try{
                this.serverSocket = new ServerSocket(pPort);
                start();
                this.active = true;
            }
            catch(Exception e){
                this.serverSocket = null;
                this.active = false;
                //e.printStackTrace();
            }
        }

        public void run(){
            while (this.active){
                try{
                    // Wait for new connection
                    Socket clientSocket = this.serverSocket.accept();
                    addNewClientHandler(clientSocket);
                    processNewConnection(clientSocket.getInetAddress().getHostAddress(),clientSocket.getPort());
                }

                catch (IOException e){
                    // No connection to client
                }
                catch (Exception e){
                    e.printStackTrace();
                }
            }
        }

        public void close(){
            this.active = false;
            if(this.serverSocket != null)
                try{
                    this.serverSocket.close();
                }
                catch (IOException e){
                    // Closed before or never accepted
                }
                catch (Exception e){
                    e.printStackTrace();
                }
        }

        public boolean isActive(){
            return this.active;
        }
    }

    private class ClientHandler extends Thread
    {
        private Socket clientSocket;
        private BufferedReader in;
        private PrintWriter out;
        private boolean active;

        private ClientHandler(Socket pClientSocket){
            try{
                this.clientSocket = pClientSocket;
                this.out = new PrintWriter(this.clientSocket.getOutputStream(), true);
                this.in = new BufferedReader(new InputStreamReader(this.clientSocket.getInputStream()));
            }
            catch (IOException e){
                this.clientSocket = null;
                this.out = null;
                this.in = null;
            }
            catch(Exception e) {
                // Some information about what is wrong
                e.printStackTrace();
            }
            if(this.clientSocket!=null){
                start();
                this.active = true;
            }
            else{
                this.active = false;
            }
        }

        public void run()
        {
            String message = null;
            while (this.active)
            {
                if(this.in != null){
                    try{
                        message = this.in.readLine();
                    }
                    catch (IOException e){
                    }
                    catch(Exception e) {
                        e.printStackTrace();
                    }
                }
                if(this.clientSocket != null){
                    String address = this.clientSocket.getInetAddress().getHostAddress();
                    int port = this.clientSocket.getPort();
                    if (message != null)
                        processMessage(address, port , message);
                    else
                    {
                        ClientHandler clientHandler = findClientHandler(address, port);
                        if (clientHandler != null)
                        {
                            clientHandler.close();
                            removeClientHandler(clientHandler);
                            processClosingConnection(address, port);
                        }
                    }
                }
            }
        }

        public void send(String pMessage)
        {
            if(this.active && this.out != null)
            {
                this.out.println(pMessage);
            }
        }

        public void close()
        {
            if(this.active)
            {
                this.active=false;
                if(this.clientSocket != null){
                    try{
                        this.clientSocket.close();
                    }
                    catch (IOException e)
                    {
                        // If endpoint not exists
                    }
                    catch(Exception e) {
                        // Some information about what is wrong
                        e.printStackTrace();
                    }
                }
            }
        }

        public String getClientIP(){
            return this.clientSocket.getInetAddress().getHostAddress();
        }

        public int getClientPort(){
            return this.clientSocket.getPort();
        }

        public boolean isActive(){
            return this.active;
        }

    }

    public Server(int pPort){   
        this.connectionHandler = new NewConnectionHandler(pPort);
        // Make it synchronized
        this.clientHandlers = Collections.synchronizedList(new ArrayList<ClientHandler>());
    }

    public boolean isOpen(){
        return this.connectionHandler.isActive();
    }

    public boolean isConnectedTo(String pClientIP, int pClientPort)
    {
        ClientHandler clientHandler = findClientHandler(pClientIP, pClientPort);
        if (clientHandler != null){
            return clientHandler.isActive();
        }else{
            return false;
        }
    }

    public void send(String pClientIP, int pClientPort, String pMessage){
        ClientHandler clientHandler = this.findClientHandler(pClientIP, pClientPort);
        if (clientHandler != null){
            clientHandler.send(pMessage);
        }
    }

    public void sendToAll(String pMessage)
    {
        synchronized(this.clientHandlers)
        {
            for(ClientHandler c : this.clientHandlers){
                c.send(pMessage); 
            }
        }
    }

    //TODO
    public void closeConnection(String pClientIP, int pClientPort)
    {
        ClientHandler clientHandler = findClientHandler(pClientIP, pClientPort);
        if (clientHandler != null)
        {
            processClosingConnection(pClientIP, pClientPort);
            clientHandler.close();
            removeClientHandler(clientHandler);
        }

    }

    public void close()
    {
        this.connectionHandler.close();

        synchronized(this.clientHandlers){
            // Using Iterator (https://stackoverflow.com/questions/1196586/calling-remove-in-foreach-loop-in-java)
            Iterator<ClientHandler> iter = this.clientHandlers.iterator();
            while (iter.hasNext()) {
                ClientHandler c = iter.next();
                processClosingConnection(c.getClientIP(), c.getClientPort());
                c.close();
                iter.remove();
            }
        }
    }

    private void addNewClientHandler(Socket pClientSocket)
    {
        synchronized(this.clientHandlers)
        {
            this.clientHandlers.add(new Server.ClientHandler(pClientSocket));
        }
    }

    private void removeClientHandler(ClientHandler pClientHandler)
    {
        this.connectionHandler.close();
        synchronized(this.clientHandlers){
            // Using Iterator (https://stackoverflow.com/questions/1196586/calling-remove-in-foreach-loop-in-java)
            Iterator<ClientHandler> iter = this.clientHandlers.iterator();
            while (iter.hasNext()) {
                ClientHandler c = iter.next();
                processClosingConnection(c.getClientIP(), c.getClientPort());
                c.close();
                iter.remove();
            }
        }
    }

    private ClientHandler findClientHandler(String pClientIP, int pClientPort)
    {
        synchronized(this.clientHandlers)
        {
            for(ClientHandler c : this.clientHandlers){
                if(c.getClientIP().equals(pClientIP) && c.getClientPort() == pClientPort){
                    return c;
                }
            }
            return null;
        }
    }
    
    public abstract void processNewConnection(String pClientIP, int pClientPort);

    public abstract void processMessage(String pClientIP, int pClientPort, String pMessage);

    public abstract void processClosingConnection(String pClientIP, int pClientPort);


}