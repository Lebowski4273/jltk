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
 * Objects of the generic class List manage any number of objects of type ContentType. The objects
 * are stored in a linear order. A list has a pointer to a current object, which can be used for
 * access. If there is no current object, hasAccess() returns false.
 * <p>The behaviour corresponds to the class List of the NRW Zentralabitur.</p>
 *
 * @param <ContentType> The type of the managed objects
 * @author M. Schulte
 * @version 09.12.2026
 */
public class List<ContentType>
{
    private Node first, last, current;
    private String separator = ";";

    // Inner class Node. It uses ContentType of the surrounding class List,
    // so it needs no own type parameter.
    private class Node
    {
        private ContentType content;
        private Node next;

        /**
         * A new node with the specified content will be created.
         * The successor is empty.
         *
         * @param pContent The content of the new node
         */
        public Node(ContentType pContent)
        {
            this.content = pContent;
            this.next = null;
        }

        /**
         * Returns the successor of this node.
         *
         * @return The successor of this node
         */
        public Node getNext(){
            return this.next;
        }

        /**
         * Sets the successor of this node to the specified node.
         *
         * @param pNode The new successor of this node
         */
        public void setNext(Node pNode){
            this.next = pNode;
        }

        /**
         * Sets the content of this node to the specified content.
         *
         * @param pContent The new content of this node.
         */
        public void setContent(ContentType pContent){
            this.content = pContent;
        }

        /**
         * Returns the content of this node.
         *
         * @return the content of this node.
         */
        public ContentType getContent(){
            return this.content;
        }
    }

    /**
     * Creates an empty list.
     *
     */
    public List()
    {
        this.first = null;
        this.last = null;
        this.current = null;
    }

    /**
     * Returns true, if the list is empty, else false.
     *
     * @return true, if this list is empty, else false.
     */
    public boolean isEmpty()
    {
        return this.first == null;
    }

    /**
     * Returns true, if a current object exists, else false.
     *
     * @return true, if access is possible, else false.
     */
    public boolean hasAccess()
    {
        return this.current != null;
    }

    /**
     * If the list is not empty, the first object becomes the current object.
     * Otherwise there is no current object (hasAccess() == false).
     *
     */
    public void toFirst()
    {
        this.current = this.first;
    }

    /**
     * If the list is not empty, the last object becomes the current object.
     * Otherwise there is no current object (hasAccess() == false).
     *
     */
    public void toLast()
    {
        this.current = this.last;
    }

    /**
     * Returns the previous node of the current node, or null if there is no previous node.
     *
     * @return The previous node of the current node or null.
     */
    private Node getPrevious(){
        return this.getPrevious(this.current);
    }

    /**
     * Returns the previous node of pNode, or null if there is no previous node or pNode is null.
     *
     * @param pNode The node for which to find the previous node.
     * @return The previous node of pNode or null
     */
    private Node getPrevious(Node pNode){
        if (this.first != null && pNode != null && pNode != this.first) {
            Node tmp = this.first;
            while (tmp != null && tmp.getNext() != pNode) {
                tmp = tmp.getNext();
            }
            return tmp;
        }else{
            return null;
        }
    }

    /**
     * If the list is not empty, hasAccess() is true and the current object
     * is not the last object, the current object is set to the successor of this
     * object. If the current object is the last object, there is no current object
     * any more, that means hasAccess() returns false. If there is no current object,
     * nothing happens.
     */
    public void next()
    {
        if(this.current != null){
            this.current = this.current.getNext();
        }
    }

    /**
     * If a current object exists (hasAccess() == true), the current object is
     * returned, otherwise null is returned.
     *
     * @return the current object or null.
     */
    public ContentType getContent()
    {
        if(this.current != null){
            return this.current.getContent();
        }
        return null;
    }

    /**
     * Returns the last object of this list, or null if the list is empty.
     * (Not part of the NRW specification.)
     *
     * @return the last object or null.
     */
    public ContentType getLast()
    {
        if(this.last != null){
            return this.last.getContent();
        }else{
            return null;
        }
    }

    /**
     * If a current object exists (hasAccess() == true) and pContent is not null,
     * the current object is replaced by pContent. Otherwise nothing happens.
     *
     * @param pContent The new content for the current object.
     */
    public void setContent(ContentType pContent)
    {
        if (pContent != null && this.hasAccess()) {
            this.current.setContent(pContent);
        }
    }

    /**
     * If a current object exists (hasAccess() == true), pContent is inserted before
     * the current object. The current object stays the same.<br>
     * If the list is empty, pContent is inserted into the list and there is still no
     * current object (hasAccess() == false).<br>
     * If there is no current object (hasAccess() == false) and the list is not empty,
     * or if pContent is null, nothing happens.
     *
     * @param pContent The object to be inserted
     */
    public void insert(ContentType pContent)
    {
        if(pContent != null){
            if(this.isEmpty()){
                // Empty list: first and last must both point to the new node.
                this.append(pContent);
            }else{
                if(this.hasAccess()){
                    Node newNode = new Node(pContent);
                    newNode.setNext(this.current);
                    if(this.current == this.first){
                        this.first = newNode;
                    }else{
                        Node previous = this.getPrevious();
                        previous.setNext(newNode);
                    }
                }
            }
        }
    }

    /**
     * pContent is appended to the end of the list. The current object stays the same.
     * If the list is empty, pContent is inserted and there is still no current object
     * (hasAccess() == false). If pContent is null, nothing happens.
     *
     * @param pContent The object to be appended
     */
    public void append(ContentType pContent)
    {
        if (pContent != null) {
            Node newNode = new Node(pContent);
            if(this.isEmpty()){
                this.first = newNode;
                this.last = newNode;
            }else{
                this.last.setNext(newNode);
                this.last = newNode;
            }
        }
    }

    /**
     * If there is a current object and the list is not empty, the current object is
     * removed and the successor of the removed object becomes the current object.
     * If the last object is removed, there is no current object any more.
     * Otherwise nothing happens.
     */
    public void remove()
    {
        if (this.hasAccess() && !this.isEmpty()) {
            Node previous = this.getPrevious();
            if(previous != null){ // not the first node
                if (this.current == this.last) { // delete the last node
                    this.last = previous;
                }
                previous.setNext(this.current.getNext());
            }else{ // first node
                this.first = this.first.getNext();
                if(this.isEmpty()){ // did we remove the only node?
                    this.last = null;
                }
            }
            Node tmp = this.current.getNext();
            // Let the garbage collector do its work
            this.current.setContent(null);
            this.current.setNext(null);
            this.current = tmp;
        }
    }

    /**
     * The list pList is appended to this list. Afterwards pList is an empty list.
     * The current object stays the same, so hasAccess() stays the same, too.
     * If pList is null, empty or this list itself, nothing happens.
     *
     * @param pList The list to be appended
     */
    public void concat(List<ContentType> pList) {
        if (pList != this && pList != null && !pList.isEmpty()) {
            if (this.isEmpty()) { // empty list
                this.first = pList.first;
                this.last = pList.last;
            } else {
                this.last.setNext(pList.first);
                this.last = pList.last;
            }
            // pList becomes an empty list
            pList.first = null;
            pList.last = null;
            pList.current = null;
        }
    }

    /**
     * Sets the string which separates the objects in the string representation
     * of this list (see toString()). The default is a semicolon.
     * (Not part of the NRW specification.)
     *
     * @param pSeparator The new separator
     */
    public void setSeparator(String pSeparator)
    {
        if (pSeparator != null)
        {
            this.separator = pSeparator;
        }
    }

    /**
     * Returns the string representation of this list, starting with the first object. To
     * represent an object, its toString() method is used. The objects are separated by a
     * semicolon (see setSeparator(String)). (Not part of the NRW specification.)
     *
     * @return The string representation of this list.
     */
    public String toString()
    {
        StringBuilder text = new StringBuilder();
        Node tmp = this.first;
        while (tmp != null)
        {
            text.append(tmp.getContent().toString());
            if (tmp.getNext() != null)
            {
                text.append(this.separator);
            }
            tmp = tmp.getNext();
        }
        return text.toString();
    }
}
