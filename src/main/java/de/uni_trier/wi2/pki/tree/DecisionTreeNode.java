package de.uni_trier.wi2.pki.tree;

import java.util.Collection;
import java.util.HashMap;
import java.util.Random;

/**
 * Class for representing a node in the decision tree.
 */
public class DecisionTreeNode {

    /**
     * Constructor for decision tree node.
     *
     * @param parent         Parent node of current node.
     * @param elements       Elements for current node.
     * @param attributeIndex Index for current attribute.
     */

    public DecisionTreeNode(DecisionTreeNode parent, Collection<Object[]> elements, int attributeIndex) {
        this.parent = parent;
        this.attributeIndex = attributeIndex;
        this.elements = elements;
        splits = new HashMap<>();
    }

    // TODO: Nicht im Baum zwischenspeichern /* IGNORE COMMENT! */
    private Collection<Object[]> elements;

    /**
     * The parent node in the decision tree.
     */
    protected DecisionTreeNode parent;

    /**
     * The attribute index to check.
     */
    protected int attributeIndex;

    /**
     * The checked split condition values and the nodes for these conditions.
     */
    HashMap<String, DecisionTreeNode> splits;

    /**
     * Adds a split to the current node.
     *
     * @param Object     CSV attribute for which a split is made.
     * @param decisionTreeNode Child decision tree node.
     */

    public void addSplit(String Object, DecisionTreeNode decisionTreeNode) {
        splits.put(Object, decisionTreeNode);
    }

    /**
     * Returns the leaf node used for classification.
     *
     * @param example the attributes of a single example.
     * @return the leaf node.
     */
    protected DecisionTreeNode getClassificationNode(Object[] example) {

        // If this is a leaf node, return the current node
        if (isLeafNode()) {
            return this;
        }

        // Get the value of the attribute in the current example for the split condition
        Object attributeValue = example[attributeIndex];

        // Get the child node for the attribute value from the splits map
        DecisionTreeNode childNode = splits.get(attributeValue.toString());

        // If no child node is found for the value, return null or handle the case appropriately
        if (childNode == null) {
            return null; // or throw an exception, or some default behavior
        }

        // Recursively call getClassificationNode on the child node to continue the classification process
        return childNode.getClassificationNode(example);
    }

    /**
     * Returns the index of the attribute used in the current node.
     *
     * @return Index of the attribute used in the current node.
     */
    public int getAttributeIndex() {
        return attributeIndex;
    }

    /**
     * Returns parent node of current node.
     *
     * @return Parent node of current node.
     */
    public DecisionTreeNode getParent() {
        return parent;
    }

    /**
     * Returns the checked split condition values and the nodes for these conditions.
     *
     * @return The checked split condition values and the nodes for these conditions.
     */
    public HashMap<String, DecisionTreeNode> getSplits() {
        return splits;
    }

    /**
     * Returns elements of current node.
     *
     * @return Elements of current node.
     */

    public Collection<Object[]> getElements() {
        return elements;
    }

    /**
     * Checks if current node is a leaf node.
     *
     * @return True, if leaf node.
     */
    public boolean isLeafNode() {
        return splits.isEmpty();
    }

    /**
     * Returns the root node of the tree containing this node.
     *
     * @return The root node.
     */
    public DecisionTreeNode getRootNode() {
        DecisionTreeNode node = this;
        while (node.getParent() != null) {
            node = node.getParent();
        }
        return node;
    }

}
