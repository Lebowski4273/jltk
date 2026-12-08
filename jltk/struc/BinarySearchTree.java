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
 * Objects of the generic class BinarySearchTree represent binary search trees. The objects must be of a
 * type that implements the interface ComparableContent. For each non-empty tree the following holds:
 * all objects in the left subtree are less than the content of the root, all objects in the right
 * subtree are greater. So each object occurs at most once in the tree.
 * <p>
 * A non-empty tree always has two subtrees. They are never null, but may be empty trees.
 * The subtrees can only be read, not set, so the tree always stays a binary search tree.
 * </p>
 * <p>The behaviour corresponds to the class BinarySearchTree of the NRW Zentralabitur.</p>
 *
 * @author M. Schulte
 * @version 07.12.2026
 */
public class BinarySearchTree<ContentType extends ComparableContent<ContentType>>
{
    // Inner class BSTNode: holds the content and the two subtrees of a non-empty tree.
    // An empty tree is a BinarySearchTree whose node is null.
    private class BSTNode
    {
        private ContentType content;
        private BinarySearchTree<ContentType> left, right;

        /**
         * Creates a node with the specified content and two empty subtrees.
         *
         * @param pContent The content of the node
         */
        public BSTNode(ContentType pContent)
        {
            this.content = pContent;
            this.left = new BinarySearchTree<ContentType>();
            this.right = new BinarySearchTree<ContentType>();
        }
    }

    private BSTNode node;

    /**
     * Creates an empty binary search tree.
     */
    public BinarySearchTree()
    {
        this.node = null;
    }

    /**
     * Returns true, if the tree is empty, else false.
     *
     * @return true, if the tree is empty, else false
     */
    public boolean isEmpty()
    {
        return this.node == null;
    }

    /**
     * Inserts pContent into the tree, so that it stays a binary search tree.
     * If the tree already contains an object equal to pContent (see isEqual) or
     * pContent is null, the tree remains unchanged.
     *
     * @param pContent The object to be inserted
     */
    public void insert(ContentType pContent)
    {
        if(pContent == null){
            return;
        }
        if(this.isEmpty()){
            this.node = new BSTNode(pContent);
        }else if(pContent.isLess(this.node.content)){
            this.node.left.insert(pContent);
        }else if(pContent.isGreater(this.node.content)){
            this.node.right.insert(pContent);
        }
        // equal: nothing happens
    }

    /**
     * Returns the object of the tree, which is equal to pContent (see isEqual).
     * If there is no such object or pContent is null, null is returned.
     *
     * @param pContent The object to search for
     * @return The object of the tree equal to pContent or null
     */
    public ContentType search(ContentType pContent)
    {
        if(pContent == null || this.isEmpty()){
            return null;
        }
        if(pContent.isLess(this.node.content)){
            return this.node.left.search(pContent);
        }
        if(pContent.isGreater(this.node.content)){
            return this.node.right.search(pContent);
        }
        return this.node.content;
    }

    /**
     * Removes the object which is equal to pContent (see isEqual) from the tree, so that it
     * stays a binary search tree. If there is no such object or pContent is null, the tree
     * remains unchanged.
     *
     * @param pContent The object to be removed
     */
    public void remove(ContentType pContent)
    {
        if(pContent == null || this.isEmpty()){
            return;
        }
        if(pContent.isLess(this.node.content)){
            this.node.left.remove(pContent);
        }else if(pContent.isGreater(this.node.content)){
            this.node.right.remove(pContent);
        }else{
            // The root has to be removed.
            if(this.node.left.isEmpty()){
                // no left subtree: the right subtree (maybe empty) takes the place of the root
                this.node = this.node.right.node;
            }else if(this.node.right.isEmpty()){
                // no right subtree: the left subtree takes the place of the root
                this.node = this.node.left.node;
            }else{
                // two subtrees: replace the content by the smallest object of the right subtree
                // and remove this object from the right subtree.
                ContentType smallest = this.node.right.getSmallest();
                this.node.content = smallest;
                this.node.right.remove(smallest);
            }
        }
    }

    /**
     * Returns the smallest object of this non-empty tree. (For internal use)
     *
     * @return The smallest object of the tree
     */
    private ContentType getSmallest()
    {
        BinarySearchTree<ContentType> tree = this;
        while(!tree.node.left.isEmpty()){
            tree = tree.node.left;
        }
        return tree.node.content;
    }

    /**
     * Returns the content of the root. If the tree is empty, null is returned.
     *
     * @return The content of the root or null, if the tree is empty
     */
    public ContentType getContent()
    {
        if(this.isEmpty()){
            return null;
        }
        return this.node.content;
    }

    /**
     * Returns the left subtree. If the tree is empty, null is returned.
     *
     * @return The left subtree or null, if the tree is empty
     */
    public BinarySearchTree<ContentType> getLeftTree()
    {
        if(this.isEmpty()){
            return null;
        }
        return this.node.left;
    }

    /**
     * Returns the right subtree. If the tree is empty, null is returned.
     *
     * @return The right subtree or null, if the tree is empty
     */
    public BinarySearchTree<ContentType> getRightTree()
    {
        if(this.isEmpty()){
            return null;
        }
        return this.node.right;
    }
}
