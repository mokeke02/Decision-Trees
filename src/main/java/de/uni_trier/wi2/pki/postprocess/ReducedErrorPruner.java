package de.uni_trier.wi2.pki.postprocess;

import de.uni_trier.wi2.pki.tree.DecisionTree;
import de.uni_trier.wi2.pki.tree.DecisionTreeLeafNode;
import de.uni_trier.wi2.pki.tree.DecisionTreeNode;
import de.uni_trier.wi2.pki.util.ID3Utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Prunes a trained decision tree in a post-pruning way.
 */
public class ReducedErrorPruner {

    /**
     * The starting classification accuracy.
     */
    private double classificationAccuracy;

    /**
     * The decision tree along the pruning procedure.
     */
    private DecisionTree decisionTree;

    /**
     * Prunes the given decision tree in-place.
     *
     * @param trainedDecisionTree The decision tree to prune.
     * @param validationExamples  the examples to validate the pruning with.
     * @param labelAttributeId    The label attribute.
     */
    public void prune(DecisionTree trainedDecisionTree, Collection<Object[]> validationExamples, int labelAttributeId) {

        this.decisionTree = trainedDecisionTree;
        this.classificationAccuracy = ID3Utils.getClassificationAccuracy(trainedDecisionTree, validationExamples, labelAttributeId);

        pruneTree(trainedDecisionTree, validationExamples, labelAttributeId);
    }

    /**
     * Recursive method for pruning the tree along certain paths.
     *
     * @param currentDecisionTreeNode the current tree node to start from.
     * @param validationExamples      the validation examples.
     * @param labelAttributeIndex     the label attribute index
     */
    private void pruneTree(DecisionTreeNode currentDecisionTreeNode, Collection<Object[]> validationExamples, int labelAttributeIndex) {
        if (currentDecisionTreeNode.isLeafNode()) {
            return; // No need to prune further if it's already a leaf node
        }

        // Recursively prune child nodes first (post-order traversal)
        for (DecisionTreeNode child : currentDecisionTreeNode.getSplits().values()) {
            pruneTree(child, validationExamples, labelAttributeIndex);
        }

        // Attempt to prune this node
        DecisionTreeLeafNode prunedNode = createLeafNode(currentDecisionTreeNode, labelAttributeIndex);
        DecisionTreeNode originalNode = currentDecisionTreeNode.getRootNode(); // Assuming access to root

        // Replace current node with the pruned node temporarily
        replaceNode(currentDecisionTreeNode, prunedNode);

        // Calculate the classification accuracy after pruning
        double newAccuracy = ID3Utils.getClassificationAccuracy(this.decisionTree, validationExamples, labelAttributeIndex);

        if (newAccuracy < classificationAccuracy) {
            // If the accuracy decreases, restore the original node
            replaceNode(prunedNode, originalNode);
        } else {
            // Otherwise, keep the pruned version and update the accuracy
            classificationAccuracy = newAccuracy;
        }
    }

    /**
     * Creates a leaf node by determining the majority class label for the examples passing through this node.
     *
     * @param node              The node to prune.
     * @param labelAttributeId  The label attribute index.
     * @return A new leaf node.
     */
    private DecisionTreeLeafNode createLeafNode(DecisionTreeNode node, int labelAttributeId) {
        String majorityLabel = ID3Utils.getDominantClass(node.getElements(), labelAttributeId);
        return new DecisionTreeLeafNode(node.getParent(), node.getElements(), majorityLabel);
    }

    /**
     * Replaces one node with another in the tree.
     *
     * @param oldNode The node to be replaced.
     * @param newNode The node to replace with.
     */
    private void replaceNode(DecisionTreeNode oldNode, DecisionTreeNode newNode) {
        if (oldNode.getParent() != null) {
            DecisionTreeNode parent = oldNode.getParent();
            for (String key : parent.getSplits().keySet()) {
                if (parent.getSplits().get(key) == oldNode) {
                    parent.getSplits().put(key, newNode);
                    break;
                }
            }
        }
    }

}
