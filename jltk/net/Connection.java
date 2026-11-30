package jltk.net;

import java.net.*;
import java.io.*;

public class Connection
{
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public Connection(String pServerIP, int pServerPort){       
        try{
            this.socket = new Socket(pServerIP, pServerPort);
            this.out = new PrintWriter(this.socket.getOutputStream(), true);
            this.in = new BufferedReader(new InputStreamReader(this.socket.getInputStream()));
        }
        catch (Exception e){
            this.socket = null;
            this.out = null;
            this.in = null;
            e.printStackTrace();
        }
    }

    public String receive(){
        if(this.in != null){
            try
            {
                return this.in.readLine();
            }
            catch(Exception e) {
                // Some information about what is wrong
                e.printStackTrace();
            }
        }
        return null;
    }

    public void send(String pMessage){
        if(this.out != null){
            this.out.println(pMessage);
        }
    }

    public void close(){

        if(this.socket != null && !this.socket.isClosed()){
            try
            {
                this.socket.close();
            }
            catch (IOException e)
            {
                // If endpoint is not available
            }
            catch(Exception e) {
                // else
                e.printStackTrace();
            }
        }
    }
}