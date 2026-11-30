package jltk;

import jltk.*;

public class Kugel
{
    private Pen stift;
    private int groesse;
    private Window meinTisch;

    public Kugel(int pX, int pY, int pGroesse, int pWinkel)
    {
        this.stift = new Pen();
        this.stift.setPosition(pX,pY);
        this.groesse = pGroesse;
        this.stift.setRotation(pWinkel);
    }

    public void rolle(double pGeschwindigkeit){
        this.loesche();
        this.stift.move(pGeschwindigkeit);
        if(this.stift.getX()>this.meinTisch.getWidth()-this.groesse || this.stift.getX()<0+this.groesse ){
            this.stift.setRotation(180-this.stift.getRotation());
        }
        if(this.stift.getY()>this.meinTisch.getHeight()-this.groesse || this.stift.getY() <0+this.groesse){
            this.stift.setRotation(360-this.stift.getRotation());
        }
       
       // System.out.println("x:"+stift.getX());
       // System.out.println("y:"+stift.getY());
        //println : printline
        this.zeichne();
    }

    public void zeichne(){
        this.stift.drawCircle(this.groesse);
    }

    public void loesche(){
        stift.enableEraseMode();
        this.zeichne();
        stift.enableDrawMode();
    }

    public void lerneTischKennen(Window pTisch){
        this.meinTisch = pTisch;
    }
}
