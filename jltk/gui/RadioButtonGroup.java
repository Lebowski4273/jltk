package jltk.gui;
/*
This file is part of jltk (java learning toolkit). 
Copyright (C) 2022-2026 Martin Schulte

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program.  If not, see <https://www.gnu.org/licenses/>.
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
 * @version 10.12.2026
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
