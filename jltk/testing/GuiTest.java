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
 * Test for the gui elements of the package jltk.gui: creates one element of each kind on two windows.
 * The other methods can be called from the object bench in BlueJ or are used as event methods.
 * The image and the video are loaded from the internet.
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public class GuiTest extends App
{
    jltk.gui.RadioButtonGroup group;
    jltk.Window window2;
    jltk.gui.ComboBox c;
    jltk.gui.Button btn;
    jltk.gui.CheckBox chk;
    jltk.gui.RadioButton rbtn, rbtn2;
    jltk.gui.Label lbl;
    jltk.gui.Spinner spn;
    jltk.gui.Slider sld;
    jltk.gui.TextField txt;
    jltk.gui.PasswordField pwd;
    jltk.gui.TextArea txA;
    jltk.gui.ListView lst;
    jltk.gui.ProgressIndicator pgi;
    jltk.gui.ProgressBar pgb;
    jltk.gui.Table tbl;
    jltk.gui.Image img, img2;
    jltk.gui.Video vid1;
    jltk.gui.Separator sep;

    /**
     * Creates the windows and all gui elements.
     */
    public GuiTest()
    {
        super(600,800);
        this.window2 = new jltk.Window(500,500);
        // Combobox
        this.c = new jltk.gui.ComboBox(20,60,120,25);
        this.c.append("Hallo Welt");
        this.c.append("Hello World");
        this.c.append(Integer.valueOf(54));
        this.c.insert(2,"Hello World1");
        this.c.set(1,"abc");
        this.c.remove(2);
        this.c.select(2);
        this.c.setOnItemSelected("abc");
        this.c.setOnFocusGained("abc2");

        // Button
        this.btn = new jltk.gui.Button(60,60,100,25,"Hallo Welt");
        this.btn.setOnButtonClicked("videoInfo");
        this.btn.setUnderline(true);
        this.btn.setTooltip("Hallo Welt");
        this.c.focus();
        this.btn.setColor("red");

        //CheckBox
        this.chk = new jltk.gui.CheckBox(20,90,400,25,"Hake \n mich an");
        this.chk.setOnSelected("a1");
        this.chk.setOnDeselected("a2");

        // Radiobutton
        this.rbtn = new jltk.gui.RadioButton(20,110,200,25,"Hake mich an");
        this.rbtn2 = new jltk.gui.RadioButton(20,140,200,25,"Hake mich nicht an");
        this.group = new jltk.gui.RadioButtonGroup();
        this.group.add(this.rbtn);
        this.group.add(this.rbtn2);

        this.rbtn.setOnSelected("a1");
        this.rbtn.setOnDeselected("a2");

        this.lbl = new jltk.gui.Label(this.window2,20,170,200,25,"Ich bin ein Label");
        System.out.println("lbl: "+this.lbl.getWidth()+"-"+this.lbl.getHeight());
        this.lbl.setFontColor("blue");
        this.lbl.setTextAlignment("");
        jltk.gui.Label lbl1 = new jltk.gui.Label(this.window2,20,200,200,25,"Ich bin kein Label");
        lbl1.setColor("green");
        lbl1.setFontColor(1, 0, 0.2);

        // Spinner
        this.spn = new jltk.gui.Spinner(300,20,50,25,1,100,4,2);
        //Slider
        this.sld = new jltk.gui.Slider(300,50,200,25,1,20,4,2);
        this.sld.setLabeledTickDistance(50);
        this.sld.setUnlabeledTickCount(5);
        this.sld.enableSnapping();
        this.sld.setOnChanged("abc");

        this.txt = new jltk.gui.TextField(20,250,200,25,"Hallo");
        this.txt.setFont("OpenDyslexicMono");
        this.txt.setFontSize(6);
        this.txt.setOnSelectionChanged("textFieldAction");
        this.txt.disableEdit();

        this.pwd = new jltk.gui.PasswordField(20,280,200,25,"");

        this.txA = new jltk.gui.TextArea(250,250,200,100);
        String[] arr = {"a","b","c","d"};
        this.txA.setContent(arr);
        this.txA.setFontStyle(true,true);

        this.lst = new jltk.gui.ListView(20,375,80,100);
        this.lst.append("Hallo");
        String[] items = {"A","B","C"};
        Integer[] numbers = {1,2,3,4,5};
        this.lst.append(items);
        this.lst.append(numbers);
        this.lst.enableMultiselect();
        this.lst.enableEditable();
        this.lst.setOnItemSelected("listViewAction");
        this.lst.setOnItemEdited("abc");
        this.lst.select(3);

        this.pgi = new jltk.gui.ProgressIndicator(300,70,30,30);

        this.pgb = new jltk.gui.ProgressBar(300,110,100,30,50,100);


        this.img = new jltk.gui.Image(400,310,100,300,"https://www.bluej.org/bluej-icon-256-2x.png");
        this.img.setOnImageClicked("imageClicked");
        this.img2 = new jltk.gui.Image(400,650,100,"https://www.bluej.org/bluej-icon-256-2x.png");
        this.img2.setOnImageClicked("image2Clicked");
        System.out.println("img: "+this.img.getWidth()+"-"+this.img.getHeight()+"  img2: "+this.img2.getWidth()+"-"+this.img2.getHeight());
        this.vid1 = new jltk.gui.Video(100,650,100,-1,"https://download.samplelib.com/mp4/sample-5s.mp4");
        this.vid1.autoplay();
        System.out.println(this.vid1.getDuration()+"V:"+this.vid1.getVolume());
        this.sep = new jltk.gui.Separator(95,645,20,100);
    }
    
    public void videoInfo(){
        System.out.println("Duration:" +this.vid1.getDuration());
        System.out.println("Volume:" +this.vid1.getVolume());
        System.out.println("CurrentTime:" +this.vid1.getCurrentTime());
    }

    public void image2Clicked(){
        this.img2.setImage("img2.png");
        this.img.show();
    }

    public void imageClicked(){
        this.img.hide();
    }

    public void pgbSetValue(double pValue ){
        System.out.print(""+this.pgb.getValue());
        this.pgb.setValue(pValue);
        System.out.println(":"+this.pgb.getValue());
    }

    public void pgbDecrement(int pValue){
        this.pgb.decrement(pValue);
    }

    public void pgbIncrement(int pValue){
        this.pgb.increment(pValue);
    }

    public void listViewSelect(int pIndex){
        this.lst.select(pIndex);
    }

    public void listDeselect(int pIndex){
        this.lst.deselect(pIndex);
    }

    public void listDeselectAll(){
        this.lst.deselectAll();
    }

    public boolean listIsSelected(int pIndex){
        return this.lst.isSelected(pIndex);
    }

    public void listViewAction(){
        int[]lSelectedIndices = this.lst.getSelectedIndices();
        System.out.println("getSelectedIndices");
        for(int i: lSelectedIndices){
            System.out.print(i+";");
        }
        System.out.println("");
        int lSelectedIndex = this.lst.getSelectedIndex();
        System.out.println("getSelectedIndex: "+lSelectedIndex);
        String[] lSelectedItems = this.lst.getSelectedItems();
        System.out.println("getSelectedItems");
        for(String s : lSelectedItems){
            System.out.print(s+";");
        }
        System.out.println("");
        String lSelectedItem = this.lst.getSelectedItem();
        System.out.println("getSelectedItem: "+lSelectedItem);
        String[] lAllItems = this.lst.getAllItems();
        System.out.println("getAllItems");
        for(String s : lAllItems){
            System.out.print(s+";");
        }
        System.out.println("");
        System.out.println("#################################");
        System.out.println("#################################");
    }

    public void spinnerAction(){
        this.lbl.setText(this.spn.getValueAsInteger()+" - - "+this.spn.getValueAsDouble());
        this.spn.increment(4);

    }

    public void sliderAction(){
        this.sld.showTickMarks();
        this.sld.showTickLabels();

    }

    public void textFieldAction(){
        //this.txt.setContent("Ich wurde geändert");
        System.out.println(this.txt.getSelectedText());
        System.out.println(this.txt.getSelectionStart()+":"+this.txt.getSelectionEnd());

    }

    public void textFieldMarkierungSetzen(){
        this.txt.select(2,4);
        System.out.println("Markierung im Textfeld gesetzt: " + this.txt.getSelectedText());
    }

    public void abc(){
        System.out.println("Wurde geklickt");
       // this.sld.setValue(90);
        this.pwd.setWidth(20);

    }

    public void abc2(){
        System.out.println("1234rer");
        this.btn.setText("Geändert");
    }

    public void a1(){
        System.out.println("1");
    }

    public void a2(){
        System.out.println("2");
    }

}
