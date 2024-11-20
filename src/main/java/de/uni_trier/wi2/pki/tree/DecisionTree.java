package de.uni_trier.wi2.pki.tree;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class DecisionTree extends DecisionTreeNode {

    /**
     * Constructor for decision tree.
     *
     * @param attributeIndex Index for current attribute.
     * @param elements       Elements for current node.
     */
    public DecisionTree(int attributeIndex, Collection<Object[]> elements) {
        super(null, elements, attributeIndex);
    }

    /**
     * Predict the class of a single example.
     *
     * @param example the attribute array of the example to predict.
     * @return the predicted class as a string
     */
    public String predict(Object[] example) {

        // Traverse the tree to find the classification node (leaf node)
        DecisionTreeNode leafNode = getClassificationNode(example);

        // Ensure the leafNode is not null and is indeed a leaf node
        if (leafNode != null && (leafNode.getClass() == DecisionTreeLeafNode.class)) {
            // Return the label class from the leaf node
            return ((DecisionTreeLeafNode) leafNode).getLabelClass();
        }

        // Handle cases where classification fails
        return null;
    }

    /**
     * Predict the class of multiple examples.
     *
     * @param examples the list of examples
     * @return a list of string values that represent the predicted classes
     */
    public List<String> predictAll(List<Object[]> examples) {
        ArrayList<String> results = new ArrayList<>();

        // Iterate through each example and predict its class
        for (Object[] example : examples) {
            results.add(predict(example));
        }

        return results;
    }

}