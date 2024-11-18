package de.uni_trier.wi2.pki.util;

import de.uni_trier.wi2.pki.tree.DecisionTree;
import de.uni_trier.wi2.pki.tree.DecisionTreeLeafNode;
import de.uni_trier.wi2.pki.tree.DecisionTreeNode;

import java.util.*;

/**
 * Utility class for creating a decision tree with the ID3 algorithm.
 */
public class ID3Utils {

    /**
     * Create the decision tree given the example and the index of the label attribute.
     *
     * @param examples   The examples to train with. This is a collection of arrays.
     * @param labelIndex The label of the attribute that should be used as an index.
     * @return The root node of the decision tree
     */
    public static DecisionTree createTree(Collection<Object[]> examples, int labelIndex) {
        return createTree(examples, labelIndex, -1);
    }

    /**
     * Create the decision tree given the example and the index of the label attribute.
     *
     * @param examples     The examples to train with. This is a collection of arrays.
     * @param labelIndex   The label of the attribute that should be used as an index.
     * @param maximumDepth Maximum depth of tree.
     * @return The root node of the decision tree
     */
    public static DecisionTree createTree(Collection<Object[]> examples, int labelIndex, int maximumDepth) {
        return (DecisionTree) createTree(examples, labelIndex, maximumDepth, 1, null);
    }

    private static DecisionTreeNode createTree(Collection<Object[]> examples, int labelIndex, int maximumDepth, int currentDepth, DecisionTreeNode parent) {

        // case 1: no examples
        if (examples.isEmpty()) {
            String dominantClass = getDominantClass(parent.getElements(), labelIndex);
            return new DecisionTreeLeafNode(parent, examples, dominantClass);
        }

        // case 2: all examples with same class
        String firstLabel = (String) examples.iterator().next()[labelIndex];
        boolean allSameClass = examples.stream().allMatch(e -> e[labelIndex].equals(firstLabel));
        if (allSameClass) {
            return new DecisionTreeLeafNode(parent, examples, firstLabel);
        }

        // case 3: max depth reached
        if (maximumDepth != -1 && currentDepth >= maximumDepth) {
            String dominantClass = getDominantClass(examples, labelIndex);
            return new DecisionTreeLeafNode(parent, examples, dominantClass);
        }

        // select best attribute
        int bestAttribute = selectEfficientAttribute(examples, labelIndex);


        // create node for best attribute
        DecisionTreeNode currentNode = new DecisionTreeNode(parent, examples, bestAttribute);

        // split data and create recursive tree
        Map<Object, Collection<Object[]>> partitions = partitionData(examples, bestAttribute);
        for (Map.Entry<Object, Collection<Object[]>> entry : partitions.entrySet()) {
            Object attributeValue = entry.getKey();
            Collection<Object[]> subset = entry.getValue();

            // create subtree recursively and add it
            DecisionTreeNode childNode = createTree(subset, labelIndex, maximumDepth, currentDepth + 1, currentNode);
            currentNode.addSplit(attributeValue.toString(), childNode);
        }

        return currentNode;
    }

    /**
     * Selects the most efficient attribute.
     *
     * @param examples   The examples to train with. This is a collection of arrays.
     * @param labelIndex The label of the attribute that should be used as an index.
     * @return the index of the attribute to select next.
     */
    public static int selectEfficientAttribute(Collection<Object[]> examples, int labelIndex) {

    }

    /**
     * Determines the dominant label type for the given examples.
     *
     * @param examples   the examples to evaluate.
     * @param labelIndex the label index
     * @return the class name of the dominant class.
     */
    public static String getDominantClass(Collection<Object[]> examples, int labelIndex) {

        // Edge case: if examples is empty, return null
        if (examples.isEmpty()) return null;

        Map<Object, Integer> labelCounts = new HashMap<>();

        // First loop: Count each label's occurrences
        for (Object[] example : examples) {
            Object label = example[labelIndex];
            labelCounts.put(label, labelCounts.getOrDefault(label, 0) + 1);
        }

        // Second loop: Find the label with the highest count
        Object dominantLabel = null;
        int maxCount = 0;

        for (Map.Entry<Object, Integer> entry : labelCounts.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                dominantLabel = entry.getKey();
            }
        }

        // Return null incase dominantLabel has not been assigned a String
        if (dominantLabel == null){
            return null;
        } else {
            return dominantLabel.toString();
        }

    }

    /**
     * Compute the classification accuracy for the given decision tree and the examples.
     *
     * @param decisionTree       the decision tree to use for predictions.
     * @param validationExamples the examples to evaluate.
     * @param labelIndex         the index of the label attribute.
     * @return the classification accuracy.
     */
    public static double getClassificationAccuracy(DecisionTree decisionTree, Collection<Object[]> validationExamples, int labelIndex) {
        int correctPredictions = 0;
        int totalExamples = validationExamples.size();

        for (Object[] example : validationExamples) {
            String predictedClass = decisionTree.predict(example);
            String actualClass = example[labelIndex].toString();

            if (predictedClass.equals(actualClass)) {
                correctPredictions++;
            }
        }

        return (double) correctPredictions / totalExamples;

    }
}