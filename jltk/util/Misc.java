package jltk.util;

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

import javafx.scene.text.*;
import java.util.List;

/**
 * Miscellaneous static helper methods, e.g. printAvailableFontNames() to print all fonts of the computer.
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public class Misc
{

    /**
     * There are no objects of this class, all methods are static.
     */
    private Misc()
    {
    }


    /**
     * Prints all fonts available on your system.
     *
     */
    public static void printAvailableFontNames(){
        List<String> fonts = Font.getFamilies();
        for(String font : fonts){
            System.out.println(font);
        }
    }

    /**
     * Creates a font from the specified family, size and style. (For internal use)
     *
     * @param pFamily The font family, e.g. "Arial"
     * @param pSize The font size
     * @param pBold true, if the font should be bold
     * @param pItalic true, if the font should be italic
     * @return The new font
     */
    public static Font createFont(String pFamily, double pSize, boolean pBold, boolean pItalic){
        FontWeight weight = pBold ? FontWeight.BOLD : FontWeight.NORMAL;
        FontPosture posture = pItalic ? FontPosture.ITALIC : FontPosture.REGULAR;
        return Font.font(pFamily, weight, posture, pSize);
    }

    /**
     * Converts a file path or a web address into a URL string, which can be used by
     * javafx.scene.image.Image or javafx.scene.media.Media. (For internal use)
     * <ul>
     *   <li>Addresses starting with http:, https:, file: or jar: are returned unchanged.</li>
     *   <li>Everything else is interpreted as a file path (relative to the project folder or absolute).
     *       Spaces, umlauts and Windows backslashes are allowed.</li>
     * </ul>
     * If the file does not exist, a message is printed to the console.
     *
     * @param pPath A file path or a web address
     * @return The path as URL string
     */
    public static String toUrl(String pPath){
        if(pPath == null){
            System.out.println("jltk: Es wurde keine Datei angegeben (null).");
            return "";
        }
        String lower = pPath.trim().toLowerCase();
        if(lower.startsWith("http:") || lower.startsWith("https:")
        || lower.startsWith("file:") || lower.startsWith("jar:")){
            return pPath.trim();
        }
        java.io.File file = new java.io.File(pPath);
        if(!file.exists()){
            System.out.println("jltk: Die Datei \"" + file.getAbsolutePath() + "\" wurde nicht gefunden.");
        }
        return file.toURI().toString();
    }
}
