package jltk.testing;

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

import jltk.*;

/**
 * Test for the class App: prints mouse, keyboard and focus events and draws a moving circle in act().
 * Create an object in BlueJ and use the mouse and the keyboard on the window.
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public class AppTester extends App
{
    Pen pen;

    /**
     * Creates the window and a pen.
     */
    public AppTester()
    {
        super(400,500);
        this.pen = new Pen();
        this.pen.setPosition(100,100);
        this.window.setColor("blue");
    }

    public void onMouseMoved(int pX, int pY){
       // System.out.println("moved");
    }
    
    public void onMouseDoubleClicked(int pX, int pY){
        System.out.println("was double click");
    }
    
    public void onMouseClicked(int pX, int pY){
        System.out.println("was single click");
    }

    
    public void onKeyPressed(String pKey){
        System.out.println(pKey);
    }

    public void onKeyReleased(String pKey){
        System.out.println(pKey);
    }

    public void act(){ 
        this.pen.enableEraseMode();
        this.pen.drawCircle(10);
        this.pen.turn(5);
        this.pen.move(1);
        this.pen.enableDrawMode();
        this.pen.drawCircle(10);
        this.pen.delay(1);
        System.out.println("Hier");
    }

    public void onFocusGained(){
        System.out.println("Got focus"+this.getWindow().getHeight());

    }

    public void onFocusLost(){
        System.out.println("Lost focus"+this.getWindow().getWidth());
    }

}
