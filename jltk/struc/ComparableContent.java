package jltk.struc;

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
 * The generic interface ComparableContent describes objects that can be compared with each other.
 * Objects stored in a BinarySearchTree must implement this interface. For two objects a and b
 * exactly one of the methods isLess, isEqual and isGreater must return true.
 * <p>Example:</p>
 * <pre>
 * public class Word implements ComparableContent&lt;Word&gt;
 * {
 *     private String text;
 *
 *     public boolean isLess(Word pContent){
 *         return this.text.compareTo(pContent.text) &lt; 0;
 *     }
 *     ...
 * }
 * </pre>
 * <p>The behaviour corresponds to the interface ComparableContent of the NRW Zentralabitur.</p>
 *
 * @param <ContentType> The type of the objects, with which this object is compared
 * @author M. Schulte
 * @version 09.12.2026
 */
public interface ComparableContent<ContentType>
{
    /**
     * Returns true, if this object is greater than pComparableContent, else false.
     *
     * @param pComparableContent The object to compare with
     * @return true, if this object is greater than pComparableContent, else false
     */
    public boolean isGreater(ContentType pComparableContent);

    /**
     * Returns true, if this object is equal to pComparableContent, else false.
     *
     * @param pComparableContent The object to compare with
     * @return true, if this object is equal to pComparableContent, else false
     */
    public boolean isEqual(ContentType pComparableContent);

    /**
     * Returns true, if this object is less than pComparableContent, else false.
     *
     * @param pComparableContent The object to compare with
     * @return true, if this object is less than pComparableContent, else false
     */
    public boolean isLess(ContentType pComparableContent);
}
