package jltk.testing;
import jltk.struc.*;
import java.util.Random; 

/**
 * Beschreiben Sie hier die Klasse StrucTester.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class StrucTester
{
    Queue queue1;
    Random rand;
    public StrucTester()
    {
       this.rand = new Random();
    }

    
    public void generateQueue(int pAmountElement){
        queue1 = new Queue<String>();
        for(int i=0; i<pAmountElement;i++){
            queue1.enqueue( ((char)(rand.nextInt(26) + 65))+"" );
        }
        System.out.println(this.queue1.toString());
        //queue1.seperator = "\n";
        //System.out.println(this.queue1.toString());
    }
    
    public void dequeue(){
        this.queue1.dequeue();
        System.out.println(this.queue1.toString());
    }
    
    public boolean isEmpty(){
        return this.queue1.isEmpty();
    }
}
