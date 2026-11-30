package jltk.net;


/**
 * Beschreiben Sie hier die Klasse ClientNTP.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class ClientTesting extends Client
{
    
    
  
    public ClientTesting()
    {
     // super("time-a-g.nist.gov",13);
     super("localhost",7777); 
     this.send("§RE");
      
    }
    
    public void processMessage(String pMessage){
        System.out.println(pMessage);
    }
}
