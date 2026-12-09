package jltk.sasio;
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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

/**
 * Static methods to read and write text files. File names are relative to the project folder
 * or absolute. The files are read and written in UTF-8.
 * <pre>
 * StringFileTools.writeInFile("highscore.txt", "Anna;120");
 * String[] lines = StringFileTools.loadFileInStringArray("highscore.txt");
 * </pre>
 * <p>The behaviour corresponds to the class sasio.StringFileTools of the library "Shapes and Sprites" (SaS).</p>
 *
 * @author M. Schulte
 * @version 08.12.2026
 */
public class StringFileTools
{
    /**
     * There are no objects of this class, all methods are static.
     */
    private StringFileTools()
    {
    }

    /**
     * Returns true, if the file exists.
     *
     * @param pFile The file name
     * @return true, if the file exists
     */
    public static boolean fileExists(String pFile)
    {
        return pFile != null && Files.exists(Paths.get(pFile));
    }

    /**
     * Returns the lines of the file as array. If the file cannot be read, a message is printed
     * and an empty array is returned.
     *
     * @param pFile The file name
     * @return The lines of the file
     */
    public static String[] loadFileInStringArray(String pFile)
    {
        try{
            return Files.readAllLines(Paths.get(pFile), StandardCharsets.UTF_8).toArray(new String[0]);
        }catch(Exception e){
            System.out.println("jltk: Die Datei \"" + pFile + "\" kann nicht gelesen werden.");
            return new String[0];
        }
    }

    /**
     * Returns the content of the file as one string. The lines are separated by "\n".
     * If the file cannot be read, a message is printed and an empty string is returned.
     *
     * @param pFile The file name
     * @return The content of the file
     */
    public static String loadFileInString(String pFile)
    {
        return String.join("\n", loadFileInStringArray(pFile));
    }

    /**
     * Returns the number of lines of the file. If the file cannot be read, 0 is returned.
     *
     * @param pFile The file name
     * @return The number of lines
     */
    public static int countFileRows(String pFile)
    {
        return loadFileInStringArray(pFile).length;
    }

    /**
     * Writes pText and a line break into the file. An existing file is overwritten.
     *
     * @param pFile The file name
     * @param pText The text
     */
    public static void writeInFile(String pFile, String pText)
    {
        write(pFile, pText, false);
    }

    /**
     * Appends pText and a line break to the end of the file. If the file does not exist,
     * it is created.
     *
     * @param pFile The file name
     * @param pText The text
     */
    public static void appendToFile(String pFile, String pText)
    {
        write(pFile, pText, true);
    }

    /**
     * Writes or appends a line. (For internal use)
     */
    private static void write(String pFile, String pText, boolean pAppend)
    {
        try{
            Path path = Paths.get(pFile);
            String line = (pText == null ? "" : pText) + System.lineSeparator();
            if(pAppend){
                Files.write(path, line.getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            }else{
                Files.write(path, line.getBytes(StandardCharsets.UTF_8));
            }
        }catch(Exception e){
            System.out.println("jltk: In die Datei \"" + pFile + "\" kann nicht geschrieben werden.");
        }
    }
}
