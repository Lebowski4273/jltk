package jltk.net;


/**
 * Beschreiben Sie hier die Klasse ServerEcho.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class ServerEcho extends Server
{
    // Instanzvariablen - ersetzen Sie das folgende Beispiel mit Ihren Variablen
   
    public ServerEcho()
    {
        super(7777);
    }
    
    public void processNewConnection(String pClientIP, int pClientPort){
        this.send(pClientIP,pClientPort,"hello");
    }

    public void processMessage(String pClientIP, int pClientPort, String pMessage){
        this.send(pClientIP,pClientPort,pMessage+"3");
        
    }

    public void processClosingConnection(String pClientIP, int pClientPort){
        this.send(pClientIP,pClientPort,"Bye");
    }

   
}
