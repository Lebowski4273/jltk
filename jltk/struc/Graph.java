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
 * An object of the class Graph represents an undirected, weighted graph. The graph manages
 * objects of the classes Vertex and Edge. The identifiers of the vertices are unique, and between
 * two vertices there is at most one edge. Edges connecting a vertex with itself are not allowed.
 * <p>The behaviour corresponds to the class Graph of the NRW Zentralabitur.</p>
 *
 * @author M. Schulte
 * @version 07.12.2026
 */
public class Graph
{
    private List<Vertex> vertices;
    private List<Edge> edges;

    /**
     * Creates an empty graph without vertices and edges.
     */
    public Graph()
    {
        this.vertices = new List<Vertex>();
        this.edges = new List<Edge>();
    }

    /**
     * Returns a new list with all vertices of the graph. If the graph has no vertices,
     * an empty list is returned.
     *
     * @return A list with all vertices of the graph
     */
    public List<Vertex> getVertices()
    {
        List<Vertex> result = new List<Vertex>();
        this.vertices.toFirst();
        while(this.vertices.hasAccess()){
            result.append(this.vertices.getContent());
            this.vertices.next();
        }
        return result;
    }

    /**
     * Returns a new list with all edges of the graph. If the graph has no edges,
     * an empty list is returned.
     *
     * @return A list with all edges of the graph
     */
    public List<Edge> getEdges()
    {
        List<Edge> result = new List<Edge>();
        this.edges.toFirst();
        while(this.edges.hasAccess()){
            result.append(this.edges.getContent());
            this.edges.next();
        }
        return result;
    }

    /**
     * Returns the vertex with the identifier pID. If there is no such vertex, null is returned.
     *
     * @param pID The identifier of the vertex
     * @return The vertex with the identifier pID or null
     */
    public Vertex getVertex(String pID)
    {
        if(pID == null){
            return null;
        }
        this.vertices.toFirst();
        while(this.vertices.hasAccess()){
            Vertex vertex = this.vertices.getContent();
            if(pID.equals(vertex.getID())){
                return vertex;
            }
            this.vertices.next();
        }
        return null;
    }

    /**
     * Adds the vertex pVertex to the graph, if pVertex is not null, has an identifier and
     * there is no other vertex with the same identifier in the graph. Otherwise nothing happens.
     * (addVertex(new Vertex(null)) is ignored, this differs to thr original class from the 
     * NRW Zentralabitur classes)
     *
     * @param pVertex The vertex to be added
     */
    public void addVertex(Vertex pVertex)
    {
        if(pVertex != null && pVertex.getID() != null && this.getVertex(pVertex.getID()) == null){
            this.vertices.append(pVertex);
        }
    }

    /**
     * Adds the edge pEdge to the graph, if pEdge is not null, both vertices of the edge are part
     * of the graph, the two vertices are not identical and there is no edge between these two
     * vertices yet. Otherwise nothing happens.
     *
     * @param pEdge The edge to be added
     */
    public void addEdge(Edge pEdge)
    {
        if(pEdge == null){
            return;
        }
        Vertex[] edgeVertices = pEdge.getVertices();
        if(edgeVertices[0] != null && edgeVertices[1] != null
            && edgeVertices[0] != edgeVertices[1]
            && this.containsVertex(edgeVertices[0]) && this.containsVertex(edgeVertices[1])
            && this.getEdge(edgeVertices[0], edgeVertices[1]) == null){
            this.edges.append(pEdge);
        }
    }

    /**
     * Removes the vertex pVertex and all edges connected to it from the graph.
     * If pVertex is not part of the graph, nothing happens.
     *
     * @param pVertex The vertex to be removed
     */
    public void removeVertex(Vertex pVertex)
    {
        // remove all edges of the vertex
        this.edges.toFirst();
        while(this.edges.hasAccess()){
            Vertex[] edgeVertices = this.edges.getContent().getVertices();
            if(edgeVertices[0] == pVertex || edgeVertices[1] == pVertex){
                this.edges.remove(); // current moves to the next edge
            }else{
                this.edges.next();
            }
        }
        // remove the vertex
        this.vertices.toFirst();
        while(this.vertices.hasAccess()){
            if(this.vertices.getContent() == pVertex){
                this.vertices.remove();
                return;
            }
            this.vertices.next();
        }
    }

    /**
     * Removes the edge pEdge from the graph. If pEdge is not part of the graph, nothing happens.
     *
     * @param pEdge The edge to be removed
     */
    public void removeEdge(Edge pEdge)
    {
        this.edges.toFirst();
        while(this.edges.hasAccess()){
            if(this.edges.getContent() == pEdge){
                this.edges.remove();
                return;
            }
            this.edges.next();
        }
    }

    /**
     * Sets the marks of all vertices of the graph to pMark.
     *
     * @param pMark The new mark of all vertices
     */
    public void setAllVertexMarks(boolean pMark)
    {
        this.vertices.toFirst();
        while(this.vertices.hasAccess()){
            this.vertices.getContent().setMark(pMark);
            this.vertices.next();
        }
    }

    /**
     * Sets the marks of all edges of the graph to pMark.
     *
     * @param pMark The new mark of all edges
     */
    public void setAllEdgeMarks(boolean pMark)
    {
        this.edges.toFirst();
        while(this.edges.hasAccess()){
            this.edges.getContent().setMark(pMark);
            this.edges.next();
        }
    }

    /**
     * Returns true, if all vertices of the graph are marked, else false.
     * If the graph has no vertices, true is returned.
     *
     * @return true, if all vertices are marked, else false
     */
    public boolean allVerticesMarked()
    {
        this.vertices.toFirst();
        while(this.vertices.hasAccess()){
            if(!this.vertices.getContent().isMarked()){
                return false;
            }
            this.vertices.next();
        }
        return true;
    }

    /**
     * Returns true, if all edges of the graph are marked, else false.
     * If the graph has no edges, true is returned.
     *
     * @return true, if all edges are marked, else false
     */
    public boolean allEdgesMarked()
    {
        this.edges.toFirst();
        while(this.edges.hasAccess()){
            if(!this.edges.getContent().isMarked()){
                return false;
            }
            this.edges.next();
        }
        return true;
    }

    /**
     * Returns a new list with all vertices that are connected to pVertex by an edge.
     * If pVertex has no neighbours or is not part of the graph, an empty list is returned.
     *
     * @param pVertex The vertex whose neighbours are wanted
     * @return A list with all neighbours of pVertex
     */
    public List<Vertex> getNeighbours(Vertex pVertex)
    {
        List<Vertex> result = new List<Vertex>();
        this.edges.toFirst();
        while(this.edges.hasAccess()){
            Vertex[] edgeVertices = this.edges.getContent().getVertices();
            if(edgeVertices[0] == pVertex){
                result.append(edgeVertices[1]);
            }else if(edgeVertices[1] == pVertex){
                result.append(edgeVertices[0]);
            }
            this.edges.next();
        }
        return result;
    }

    /**
     * Returns a new list with all edges that are connected to pVertex.
     * If pVertex has no edges or is not part of the graph, an empty list is returned.
     *
     * @param pVertex The vertex whose edges are wanted
     * @return A list with all edges of pVertex
     */
    public List<Edge> getEdges(Vertex pVertex)
    {
        List<Edge> result = new List<Edge>();
        this.edges.toFirst();
        while(this.edges.hasAccess()){
            Edge edge = this.edges.getContent();
            Vertex[] edgeVertices = edge.getVertices();
            if(edgeVertices[0] == pVertex || edgeVertices[1] == pVertex){
                result.append(edge);
            }
            this.edges.next();
        }
        return result;
    }

    /**
     * Returns the edge between pVertex and pAnotherVertex. If there is no such edge,
     * null is returned.
     *
     * @param pVertex The first vertex
     * @param pAnotherVertex The second vertex
     * @return The edge between the two vertices or null
     */
    public Edge getEdge(Vertex pVertex, Vertex pAnotherVertex)
    {
        this.edges.toFirst();
        while(this.edges.hasAccess()){
            Edge edge = this.edges.getContent();
            Vertex[] edgeVertices = edge.getVertices();
            if((edgeVertices[0] == pVertex && edgeVertices[1] == pAnotherVertex)
                || (edgeVertices[0] == pAnotherVertex && edgeVertices[1] == pVertex)){
                return edge;
            }
            this.edges.next();
        }
        return null;
    }

    /**
     * Returns true, if the graph has no vertices, else false.
     *
     * @return true, if the graph is empty, else false
     */
    public boolean isEmpty()
    {
        return this.vertices.isEmpty();
    }

    /**
     * Returns true, if pVertex is part of the graph. (For internal use)
     *
     * @param pVertex The vertex to look for
     * @return true, if pVertex is part of the graph, else false
     */
    private boolean containsVertex(Vertex pVertex)
    {
        this.vertices.toFirst();
        while(this.vertices.hasAccess()){
            if(this.vertices.getContent() == pVertex){
                return true;
            }
            this.vertices.next();
        }
        return false;
    }
}
