package assignment;

import java.util.LinkedList;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Class implementing a Binary Search Tree. This is a tree where each node contains at minimum:
 * - A unique and comparable key
 * - References to the left and right subtrees
 * For each node, the key of the node is greater than the keys of the nodes in the left subtree,
 * and lesser than the keys of the nodes in the right subtree.
 * Each node also contains a value, and a reference to its parent node.
 * 
 * @author Leon Collins Lewsley
 */
public class BinarySearchTreeImpl<T> {
    protected static class Node<T> {
        public Node(int key, T value)
        {
            this.key = key;
            this.value = value;
        }
        public int key;
        public T value;
        public Node<T> parent = null;
        public Node<T> left = null;
        public Node<T> right = null;
    }
    protected Node<T> root = null;

    /**
     * Inserts a new Node with the given key and value into a valid position in the binary search tree.
     * @param x The Node where we look to insert.
     * @param key The key of the Node to insert.
     * @param value The value of the Node to insert.
     */
    protected void insert(Node<T> x, int key, T value) {
        // If a Node with the given key already exists, just update its value
        if (key == x.key) x.value = value;
        // Key < the Node x's key, insert the new Node as the left child if one does not exist
        // Otherwise, continue the search from the left child
        else if (key < x.key) {
            if (x.left == null) {
                x.left = new Node(key, value);
                x.left.parent = x;
            }
            else insert(x.left, key, value);
        }
        // Key > the Node x's key, insert the new Node as the right child if one does not exist
        // Otherwise, continue the search from the right child
        else {
            if (x.right == null) {
                x.right = new Node(key, value);
                x.right.parent = x;
            }
            else insert(x.right, key, value);
        }
    }

    /**
     * Walks the tree processing Nodes in order of increasing keys.
     * This returns a LinkedList of values of Nodes of the tree in ascending order of keys, i.e. sorted.
     * @param x The root of the tree/subtree to walk.
     * @return A LinkedList of values of Nodes of the tree in ascending order of keys.
     */
    protected LinkedList<T> inorderTreeWalk(Node<T> x)
    {
        if (x != null) {
            // Get the LinkedLists of the left and right subtrees
            LinkedList<T> l = inorderTreeWalk(x.left);
            LinkedList<T> r = inorderTreeWalk(x.right);
            // Create a LinkedList of the current Node
            LinkedList<T> c = new LinkedList<T>();
            c.addFirst(x.value);
            // Concatenate the LinkedLists to a single Stream of the left List's elements,
            // then the center List's element, then the right List's elements
            return Stream.concat(l.stream(), Stream.concat(c.stream(), r.stream()))
            // Collect the Stream back to a single LinkedList, return this
            .collect(Collectors.toCollection(LinkedList::new));
        }
        // If we have reached an empty Node, return an empty LinkedList
        else return new LinkedList<T>();
    }

    /**
     * Gets the Node with the given key.
     * @param x The root of the tree/subtree to search.
     * @param key The key of the Node to search for.
     * @return The Node with the given key, if it does not exist returns null.
     */
    protected Node<T> search(Node<T> x, int key) {
        // If a deadend is reached or we have found the Node with the key, return the Node
        if (x == null || key == x.key) return x;
        // If the key < the current Node's key, search the left Node's subtree
        if (key < x.key) return search(x.left, key);
        // If the key > the current Node's key, search the right Node's subtree
        else return search(x.right, key);
    }

    /**
     * Get the depth of the given Node's subtree, i.e. the longest path from the node
     * to a leaf node of the subtree.
     * @param x The Node to find the depth of its subtree.
     * @return The depth of the Node's subtree, -1 being the depth of an empty tree.
     */
    protected int depth(Node<T> x) {
        // If null was passed, i.e. an empty tree
        if (x == null) return -1;
        // The depth of the subtree of a node with no children is 0
        int d = 0;
        // Recursively get the depths of the left and right subtree
        int l = depth(x.left);
        int r = depth(x.right);
        // If the left subtree is deeper than the right subtree, our depth will be
        // the left depth + 1 to include the left subtree's parent (i.e. x)
        if (l > r) d = l + 1;
        // If the left subtree is not deeper, our depth will be the right subtree's
        // depth + 1 for its parent x
        else d = r + 1;
        // Return the depth
        return d;
    }

    /**
     * Get the Node with the smallest key in the tree.
     * @param x The root of the tree/subtree to find the minimum of.
     * @return The Node with the smallest key
     */
    protected Node<T> minimum(Node<T> x) {
        // In a BST the minimum can be attained by going as far left as possible
        while (x.left != null) x = x.left;
        return x;
    }

    /**
     * Get the Node with the largest key in the tree.
     * @param x The root of the tree/subtree to find the maximum of.
     * @return The Node with the largest key
     */
    protected Node<T> maximum(Node<T> x) {
        // In a BST the maximum can be attained by going as far right as possible
        while (x.right != null) x = x.right;
        return x;
    }

    /**
     * Gets the successor of the given Node, i.e. the Node with the next largest key.
     * @param x The Node to get the successor of.
     * @return The successor of the Node x.
     */
    protected Node<T> successor(Node<T> x)
    {
        // If there is a right subtree, the successor is the minimum of this subtree
        if (x.right != null) return minimum(x.right);
        // Otherwise, move up the tree until we are on the left branch of an ancestor Node
        // This ancestor Node will be the successor
        // If the Node is the maximum of the whole tree, this search will reach root's parent (i.e. null)
        // Null will be returned, as the maximum has no successor
        Node<T> parent = x.parent;
        while (parent != null && x == parent.right) {
            x = parent;
            parent = parent.parent;
        }
        return parent;
    }

    /**
     * Gets the predecessor of the given Node, i.e. the Node with the smallest key.
     * @param x The Node to get the predecessor of.
     * @return The predecessor of the Node x.
     */
    protected Node<T> predecessor(Node<T> x)
    {
        // If there is a left subtree, the predecessor is the maximum of this subtree
        if (x.left != null) return maximum(x.left);
        // Otherwise, move up the tree until we are on the right branch of an ancestor Node
        // This ancestor Node will be the predecessor
        // If the Node is the minimum of the whole tree, this search will reach root's parent (i.e. null)
        // Null will be returned, as the minimum has no predecessor
        Node<T> parent = x.parent;
        while (parent != null && x == parent.left) {
            x = parent;
            parent = parent.parent;
        }
        return parent;
    }

    /**
     * Replace the Node x in the tree with the Node y. Ignores the children of x.
     * @param x The Node to be replaced.
     * @param y The Node to replace the Node x.
     */
    protected void transplant(Node<T> x, Node<T> y) {
        // If x has no parent it is the root
        if (x.parent == null) root = y;
        // If x is the parent's left child, replace the parent's left child with y
        // Otherwise, replace the parent's right child with y
        else {
            if (x == x.parent.left) x.parent.left = y;
            else x.parent.right = y;
        }
        // If this is not a leaf Node make y's parent x's parent
        if (y != null) y.parent = x.parent;

        // x's children are ignored as its children will be the Nodes replacing
        // x's place in the tree in the delete method
    }

    /**
     * Deletes the given Node from the tree.
     * @param z The Node to delete from the tree.
     */
    protected void delete(Node<T> z)
    {
        // If one or both children are null, we can simply replace z with a
        // non-null child, or otherwise null
        if (z.left == null) transplant(z, z.right);
        else if (z.right == null) transplant(z, z.left);
        // Otherwise
        else {
            // Find the successor in the right subtree
            Node<T> y = minimum(z.right);
            // If the successor y is not an immediate child
            if (y != z.right) {
                // Cut y from the tree, reconnecting its only child
                transplant(y, y.right);
                // Make y's right child z's right child
                y.right = z.right;
                y.right.parent = y;
            }
            // Replace z with y
            transplant(z, y);
            // Make y's left child z's left child
            y.left = z.left;
            y.left.parent = y;
        }
    }
}
