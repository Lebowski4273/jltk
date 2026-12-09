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
 * Objects of the generic class BinaryTree represent binary trees. Each tree is either empty or
 * consists of a content object of type ContentType and a left and a right subtree, which are
 * binary trees themselves.
 * <p>
 * A non-empty tree always has two subtrees. They are never null, but may be empty trees.
 * So it is always safe to write <code>tree.getLeftTree().isEmpty()</code> for a non-empty tree.
 * </p>
 * <p>The behaviour corresponds to the class BinaryTree of the NRW Zentralabitur.</p>
 *
 * @param <ContentType> The type of the managed objects
 * @author M. Schulte
 * @version 09.12.2026
 */
public class BinaryTree<ContentType>
{
    // Inner class TreeNode: holds the content and the two subtrees of a non-empty tree.
    // An empty tree is a BinaryTree whose node is null.
    private class TreeNode
    {
        private ContentType content;
        private BinaryTree<ContentType> left, right;

        /**
         * Creates a node with the specified content and two empty subtrees.
         *
         * @param pContent The content of the node
         */
        public TreeNode(ContentType pContent)
        {
            this.content = pContent;
            this.left = new BinaryTree<ContentType>();
            this.right = new BinaryTree<ContentType>();
        }
    }

    private TreeNode node;

    /**
     * Creates an empty tree.
     */
    public BinaryTree()
    {
        this.node = null;
    }

    /**
     * If pContent is not null, a tree with pContent as content and two empty subtrees is created.
     * If pContent is null, an empty tree is created.
     *
     * @param pContent The content of the root
     */
    public BinaryTree(ContentType pContent)
    {
        if(pContent != null){
            this.node = new TreeNode(pContent);
        }else{
            this.node = null;
        }
    }

    /**
     * If pContent is not null, a tree with pContent as content, pLeftTree as left subtree and
     * pRightTree as right subtree is created. If pLeftTree or pRightTree is null, the corresponding
     * subtree is an empty tree. If pContent is null, an empty tree is created.
     *
     * @param pContent The content of the root
     * @param pLeftTree The left subtree
     * @param pRightTree The right subtree
     */
    public BinaryTree(ContentType pContent, BinaryTree<ContentType> pLeftTree, BinaryTree<ContentType> pRightTree)
    {
        if(pContent != null){
            this.node = new TreeNode(pContent);
            if(pLeftTree != null){
                this.node.left = pLeftTree;
            }
            if(pRightTree != null){
                this.node.right = pRightTree;
            }
        }else{
            this.node = null;
        }
    }

    /**
     * Returns true, if this tree is empty, else false.
     *
     * @return true, if this tree is empty, else false
     */
    public boolean isEmpty()
    {
        return this.node == null;
    }

    /**
     * If pContent is null, nothing happens. Otherwise the content of this tree is set to pContent.
     * If the tree was empty before, it gets two empty subtrees.
     *
     * @param pContent The new content
     */
    public void setContent(ContentType pContent)
    {
        if(pContent != null){
            if(this.isEmpty()){
                this.node = new TreeNode(pContent);
            }else{
                this.node.content = pContent;
            }
        }
    }

    /**
     * Returns the content of this tree. If the tree is empty, null is returned.
     *
     * @return The content of this tree or null
     */
    public ContentType getContent()
    {
        if(this.isEmpty()){
            return null;
        }else{
            return this.node.content;
        }
    }

    /**
     * If this tree is not empty and pTree is not null, the left subtree is replaced by pTree.
     * Otherwise nothing happens.
     *
     * @param pTree The new left subtree
     */
    public void setLeftTree(BinaryTree<ContentType> pTree)
    {
        if(!this.isEmpty() && pTree != null){
            this.node.left = pTree;
        }
    }

    /**
     * If this tree is not empty and pTree is not null, the right subtree is replaced by pTree.
     * Otherwise nothing happens.
     *
     * @param pTree The new right subtree
     */
    public void setRightTree(BinaryTree<ContentType> pTree)
    {
        if(!this.isEmpty() && pTree != null){
            this.node.right = pTree;
        }
    }

    /**
     * Returns the left subtree. If this tree is empty, null is returned.
     * The left subtree of a non-empty tree is never null (but may be empty).
     *
     * @return The left subtree or null
     */
    public BinaryTree<ContentType> getLeftTree()
    {
        if(this.isEmpty()){
            return null;
        }else{
            return this.node.left;
        }
    }

    /**
     * Returns the right subtree. If this tree is empty, null is returned.
     * The right subtree of a non-empty tree is never null (but may be empty).
     *
     * @return The right subtree or null
     */
    public BinaryTree<ContentType> getRightTree()
    {
        if(this.isEmpty()){
            return null;
        }else{
            return this.node.right;
        }
    }
}
