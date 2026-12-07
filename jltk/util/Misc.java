package jltk.util;

import javafx.scene.text.*;
import java.util.List;

/**
 * Miscellaneous static helper functions
 *
 * @author M. Schulte
 * @version 07.12.2026
 */
public class Misc
{

    public Misc()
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
            System.out.println("jltk: No file specified (null).");
            return "";
        }
        String lower = pPath.trim().toLowerCase();
        if(lower.startsWith("http:") || lower.startsWith("https:")
        || lower.startsWith("file:") || lower.startsWith("jar:")){
            return pPath.trim();
        }
        java.io.File file = new java.io.File(pPath);
        if(!file.exists()){
            System.out.println("jltk: File \"" + file.getAbsolutePath() + "\" not found.");
        }
        return file.toURI().toString();
    }
}
