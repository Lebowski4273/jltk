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
 * An object of the class Edge represents an undirected, weighted edge of a graph. The edge
 * connects two vertices and can be marked.
 * <p>The behaviour corresponds to the class Edge of the NRW Zentralabitur.</p>
 *
 * @author M. Schulte
 * @version 07.12.2026
 */
public class Edge
{
    private Vertex[] vertices;
    private double weight;
    private boolean mark;

    /**
     * Creates a new edge between the vertices pVertex and pAnotherVertex with the weight pWeight.
     * The edge is not marked.
     *
     * @param pVertex The first vertex of the edge
     * @param pAnotherVertex The second vertex of the edge
     * @param pWeight The weight of the edge
     */
    public Edge(Vertex pVertex, Vertex pAnotherVertex, double pWeight)
    {
        this.vertices = new Vertex[2];
        this.vertices[0] = pVertex;
        this.vertices[1] = pAnotherVertex;
        this.weight = pWeight;
        this.mark = false;
    }

    /**
     * Returns a new array of length 2 with the two vertices of the edge.
     *
     * @return An array with the two vertices of the edge
     */
    public Vertex[] getVertices()
    {
        Vertex[] result = new Vertex[2];
        result[0] = this.vertices[0];
        result[1] = this.vertices[1];
        return result;
    }

    /**
     * Sets the weight of the edge to pWeight.
     *
     * @param pWeight The new weight of the edge
     */
    public void setWeight(double pWeight)
    {
        this.weight = pWeight;
    }

    /**
     * Returns the weight of the edge.
     *
     * @return The weight of the edge
     */
    public double getWeight()
    {
        return this.weight;
    }

    /**
     * Sets the mark of the edge to pMark.
     *
     * @param pMark true to mark the edge, false to remove the mark
     */
    public void setMark(boolean pMark)
    {
        this.mark = pMark;
    }

    /**
     * Returns true, if the edge is marked, else false.
     *
     * @return true, if the edge is marked, else false
     */
    public boolean isMarked()
    {
        return this.mark;
    }

    /**
     * Returns a string like "A-B (3.0)" with the identifiers of the vertices and the weight.
     * This method is not part of the NRW Zentralabitur.
     *
     * @return The string representation of the edge
     */
    public String toString()
    {
        return this.vertices[0] + "-" + this.vertices[1] + " (" + this.weight + ")";
    }
}
