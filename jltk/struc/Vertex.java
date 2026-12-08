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
 * An object of the class Vertex represents a vertex of a graph. A vertex has an identifier (ID)
 * and can be marked.
 * <p>The behaviour corresponds to the class Vertex of the NRW Zentralabitur.</p>
 *
 * @author M. Schulte
 * @version 07.12.2026
 */
public class Vertex
{
    private String id;
    private boolean mark;

    /**
     * Creates a new vertex with the identifier pID. The vertex is not marked.
     *
     * @param pID The identifier of the vertex
     */
    public Vertex(String pID)
    {
        this.id = pID;
        this.mark = false;
    }

    /**
     * Returns the identifier of the vertex.
     *
     * @return The identifier of the vertex
     */
    public String getID()
    {
        return this.id;
    }

    /**
     * Sets the mark of the vertex to pMark.
     *
     * @param pMark true to mark the vertex, false to remove the mark
     */
    public void setMark(boolean pMark)
    {
        this.mark = pMark;
    }

    /**
     * Returns true, if the vertex is marked, else false.
     *
     * @return true, if the vertex is marked, else false
     */
    public boolean isMarked()
    {
        return this.mark;
    }

    /**
     * Returns the identifier of the vertex. This method is not part of the NRW Zentralabitur.
     *
     * @return The identifier of the vertex
     */
    public String toString()
    {
        return this.id;
    }
}
