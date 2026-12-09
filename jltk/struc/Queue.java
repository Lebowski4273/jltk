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
 * Objects of the generic class Queue manage any number of objects of type ContentType
 * in a FIFO order (First In, First Out). Objects are added at the end of the queue
 * (enqueue()) and read (front()) and removed (dequeue()) at the beginning.
 * <p>The behaviour corresponds to the class Queue of the NRW Zentralabitur.</p>
 *
 * @param <ContentType> The type of the managed objects
 * @author M. Schulte
 * @version 09.12.2026
 */
public class Queue<ContentType>
{
    private Node head;
    private Node tail;
    private String separator = ";";

    // Inner class Node. It uses ContentType of the surrounding class Queue,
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
         * Returns the content of this node.
         *
         * @return The content of this node
         */
        public ContentType getContent(){
            return this.content;
        }
    }

    /**
     * Creates an empty queue. Objects managed by this queue must be of type ContentType.
     *
     */
    public Queue()
    {
        this.head = null;
        this.tail = null;
    }

    /**
     * Returns true, if the queue contains no objects, else false.
     *
     * @return true, if the queue is empty, else false
     */
    public boolean isEmpty(){
        return this.head == null;
    }

    /**
     * The object pContent is added at the end of the queue. If pContent is null,
     * the queue remains unchanged.
     *
     * @param pContent The object to be added
     */
    public void enqueue(ContentType pContent){
        if(pContent != null){
            Node newNode = new Node(pContent);
            if(this.isEmpty()){
                this.head = newNode;
                this.tail = newNode;
            }else{
                this.tail.setNext(newNode);
                this.tail = newNode;
            }
        }
    }

    /**
     * The first object of the queue is removed. If the queue is empty, it remains unchanged.
     *
     */
    public void dequeue(){
        if(!this.isEmpty()){
            this.head = this.head.getNext();
            if(this.isEmpty()){
                // The last object was removed, so tail must be empty, too.
                this.tail = null;
            }
        }
    }

    /**
     * Returns the first object of the queue. The queue remains unchanged.
     * If the queue is empty, null is returned.
     *
     * @return The first object of the queue or null, if the queue is empty
     */
    public ContentType front(){
        if(this.isEmpty()){
            return null;
        }
        return this.head.getContent();
    }

    /**
     * Sets the string which separates the objects in the string representation
     * of this queue (see toString()). The default is a semicolon.
     * This method is not part of the NRW Zentralabitur.
     *
     * @param pSeparator The new separator
     */
    public void setSeparator(String pSeparator){
        if(pSeparator != null){
            this.separator = pSeparator;
        }
    }

    /**
     * Returns the string representation of this queue, starting with the first object.
     * To represent an object, its toString() method is used. The objects are separated
     * by a semicolon (see setSeparator(String)).
     * This method is not part of the NRW Zentralabitur.
     *
     * @return The string representation of this queue
     */
    public String toString(){
        StringBuilder text = new StringBuilder();
        Node tmp = this.head;
        while(tmp != null){
            text.append(tmp.getContent().toString());
            if(tmp.getNext() != null){
                text.append(this.separator);
            }
            tmp = tmp.getNext();
        }
        return text.toString();
    }
}
