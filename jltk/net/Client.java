package jltk.net;

import java.io.PrintWriter;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;
import java.io.IOException;

/**
 * Beschreiben Sie hier die Klasse Client.
 * You have to override processMessage(String pMessage).
 * 
 * @author mschulte
 * @version 1.0
 */
public abstract class Client
{

   private ClientConnection clientConnection;

    // Same as jltk.net.Connection, but as Thread. The run method
    // executes processMessage(String pMessage) of hte corresponding
    // client.
    private class ClientConnection extends Thread
    {
        private Socket socket;
        private BufferedReader in;
        private PrintWriter out;
        private boolean connected;

        private ClientConnection(String pServerIP, int pServerPort)
        {
            try
            {
                this.socket = new Socket(pServerIP, pServerPort);
                // if(socket != null){
                // this.active = true;
                // }
                this.out = new PrintWriter(this.socket.getOutputStream(), true);
                this.in = new BufferedReader(new InputStreamReader(this.socket.getInputStream()));
            }
            catch(Exception e) {
                this.socket = null;
                this.out = null;
                this.in = null;
                // Some information about what is wrong
                e.printStackTrace();
            }
            this.start();
            if(socket != null){
                this.connected = true;
            }
        }

        public boolean isConnected(){
            return this.connected;
        }

        public void run()
        {
            String message = null;
            while (this.connected)
            {

                if(this.in != null)
                    try{
                        message = this.in.readLine();
                    }
                    catch(Exception e) {
                        // Some information about what is wrong
                        e.printStackTrace();
                    }
                if (message != null){
                    processMessage(message);
                }else{
                    this.close();
                }
            }
        }

        private void send(String pMessage)
        {
            if(this.connected){
                if(this.out != null)
                {
                    this.out.println(pMessage);
                }
            }
        }

        private void close()
        {
            if(this.connected)
            {
                this.connected = false;
                if(socket != null){
                    try{
                        this.socket.close();
                    }
                    catch (IOException e){
                        // endpoint not available
                    }
                    catch(Exception e) {
                        // Some information about what is wrong
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    /**
     * Creates a new Client and bind him to the spcified server and port.
     * 
     *
     * @param pServerIP The IP-Adress of the server
     * @param pServerPort The port of the service
     */
    public Client(String pServerIP, int pServerPort){
        this.clientConnection = new ClientConnection(pServerIP, pServerPort);
    }

    public boolean isConnected(){
        return clientConnection.isConnected() ;
    }

    public void send(String pMessage){
        this.clientConnection.send(pMessage);
    }

    public void close(){
        this.clientConnection.close();
    }

    public abstract void processMessage(String pMessage);

}
