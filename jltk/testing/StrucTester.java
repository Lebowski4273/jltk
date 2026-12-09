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

import jltk.struc.*;
import java.util.Random; 

/**
 * Test for the classes Queue and List of the package jltk.struc: each method changes the data
 * structure and prints it.
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public class StrucTester
{
    Queue<String> queue1;
    List<String> list1;
    Random rand;

    /**
     * Creates the tester.
     */
    public StrucTester()
    {
       this.rand = new Random();
    }

    
    public void generateQueue(int pAmountElement){
        this.queue1 = new Queue<String>();
        for(int i=0; i<pAmountElement;i++){
            this.queue1.enqueue( ((char)(this.rand.nextInt(26) + 65))+"" );
        }
        System.out.println(this.queue1.toString());
        this.queue1.setSeparator(" <- ");
        System.out.println(this.queue1.toString());
    }
    
    public void dequeue(){
        this.queue1.dequeue();
        System.out.println(this.queue1.toString());
    }
    
    public boolean isEmpty(){
        return this.queue1.isEmpty();
    }
    
    public void generateList(int pAmountElement){
        this.list1 = new List<String>();
        for(int i=0; i<pAmountElement;i++){
            this.list1.append( ((char)(this.rand.nextInt(26) + 65))+"" );
        }
        System.out.println(this.list1.toString()+"\nCurrent: "+this.list1.getContent()+" Last: "+this.list1.getLast().toString());
    }
    
    public void listRemove(){
        this.list1.remove();
        System.out.println(this.list1.toString()+"\nCurrent: "+this.list1.getContent()+" Last: "+this.list1.getLast());
    }
    
    public void listAppend(String pString){
        this.list1.append(pString);
        System.out.println(this.list1.toString()+"\nCurrent: "+this.list1.getContent()+" Last: "+this.list1.getLast().toString());
    }
    
    public void listNext(){
        this.list1.next();
        System.out.println(this.list1.toString()+"\nCurrent: "+this.list1.getContent()+" Last: "+this.list1.getLast().toString());
    }
    
     public void listInsert(String pString){
        this.list1.insert(pString);
        System.out.println(this.list1.toString()+"\nCurrent: "+this.list1.getContent()+" Last: "+this.list1.getLast().toString());
    }
    
     public void listToFirst(){
        this.list1.toFirst();
        System.out.println(this.list1.toString()+"\nCurrent: "+this.list1.getContent()+" Last: "+this.list1.getLast().toString());
    }
    
     public void listToLast(){
        this.list1.toLast();
        System.out.println(this.list1.toString()+"\nCurrent: "+this.list1.getContent()+" Last: "+this.list1.getLast().toString());
    }
    
}
