package jltk.gui;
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

/**
 * A radio button group contains several radio buttons. Only one radio button of the group can be
 * selected at a time: selecting one deselects the others.
 * <pre>
 * RadioButtonGroup group = new RadioButtonGroup();
 * group.add(radioButtonYes);
 * group.add(radioButtonNo);
 * </pre>
 * <p>Events: <i>none</i></p>
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public class RadioButtonGroup extends javafx.scene.control.ToggleGroup
{

    
    /**
     * Creates an empty radio button group.
     */
    public RadioButtonGroup()
    {
        super();
    }
    
    /**
     * Adds a radio button to this group.
     *
     * @param pRadioButton The radio button to be added
     */
    public void add(RadioButton pRadioButton){
        jltk.util.FxThread.run(() -> pRadioButton.fxRadioButton.setToggleGroup(this));
    }
    
    /**
     * Removes a radio button from this group.
     *
     * @param pRadioButton The radio button to be removed
     */
    public void remove(RadioButton pRadioButton){
        jltk.util.FxThread.run(() -> pRadioButton.fxRadioButton.setToggleGroup(null));
    }


   
}
