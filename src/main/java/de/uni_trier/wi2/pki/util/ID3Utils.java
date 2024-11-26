package de.uni_trier.wi2.pki.util;

import de.uni_trier.wi2.pki.postprocess.CrossValidator;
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
        try {
            if (createTree(examples, labelIndex, maximumDepth, 1, null).getClass() == DecisionTree.class) {
                return (DecisionTree) createTree(examples, labelIndex, maximumDepth, 1, null);
            } else return null;
        } catch (ClassCastException cce) {
            System.out.println("Something went wrong: createTree");
            return null;
        }
    }

    private static DecisionTreeNode createTree(Collection<Object[]> examples, int labelIndex, int maximumDepth, int currentDepth, DecisionTreeNode parent) {
        // Base case 1: No examples left to process
        if (examples.isEmpty()) {
            // If no examples, choose the dominant class from the parent node and create a leaf
            String dominantClass = getDominantClass(parent.getElements(), labelIndex);
            return new DecisionTreeLeafNode(parent, Collections.emptyList(), dominantClass);
        }

        // Base case 2: All examples have the same class
        if (allExamplesHaveSameClass(examples, labelIndex)) {
            // If all examples have the same class, create a leaf with that class
            String firstLabel = (String) examples.iterator().next()[labelIndex];
            return new DecisionTreeLeafNode(parent, examples, firstLabel);
        }

        // Base case 3: Maximum depth reached
        if (maximumDepth != -1 && currentDepth >= maximumDepth) {
            // If maximum depth is reached, create a leaf with the dominant class of the current examples
            String dominantClass = getDominantClass(examples, labelIndex);
            return new DecisionTreeLeafNode(parent, examples, dominantClass);
        }

        // Step 1: Select the best attribute for splitting based on the current data
        int bestAttribute = selectEfficientAttribute(examples, labelIndex);

        // Step 2: Create a new node (root node if parent is null, otherwise a child node)
        DecisionTreeNode currentNode = (parent == null)
                ? new DecisionTree(bestAttribute, examples) // Create a root node
                : new DecisionTreeNode(parent, examples, bestAttribute); // Create a child node

        // Step 3: Partition the data based on the selected attribute
        Map<Object, Collection<Object[]>> partitions = partitionData(examples, bestAttribute);

        // Step 4: Add child nodes based on each partition of the data
        for (Map.Entry<Object, Collection<Object[]>> entry : partitions.entrySet()) {
            addChildNode(currentNode, entry, labelIndex, maximumDepth, currentDepth);
        }

        // Return the current node
        return currentNode;
    }

    private static boolean allExamplesHaveSameClass(Collection<Object[]> examples, int labelIndex) {
        // Create an iterator to loop through the examples
        Iterator<Object[]> iterator = examples.iterator();

        // Get the label of the first example
        String firstLabel = (String) iterator.next()[labelIndex];

        // Iterate through the rest of the examples
        while (iterator.hasNext()) {
            // If any example has a different label, return false
            if (!iterator.next()[labelIndex].equals(firstLabel)) {
                return false;
            }
        }

        // If all examples have the same label, return true
        return true;
    }

    private static void addChildNode(DecisionTreeNode currentNode, Map.Entry<Object, Collection<Object[]>> entry, int labelIndex, int maximumDepth, int currentDepth) {
        // Get the attribute value for which we are partitioning the data
        Object attributeValue = entry.getKey();

        // Get the subset of examples that correspond to this attribute value
        Collection<Object[]> subset = entry.getValue();

        // Check if the subset is empty
        if (subset.isEmpty()) {
            // If the subset is empty, create a leaf node with the dominant class from the parent node's elements
            String dominantClass = getDominantClass(currentNode.getElements(), labelIndex);
            currentNode.addSplit(attributeValue.toString(), new DecisionTreeLeafNode(currentNode, subset, dominantClass));
        } else {
            // If the subset is not empty, recursively create a decision tree for the subset
            DecisionTreeNode childNode = createTree(subset, labelIndex, maximumDepth, currentDepth + 1, currentNode);

            // Add the created child node as a split for the current node
            currentNode.addSplit(attributeValue.toString(), childNode);
        }
    }

    /**
     * Selects the most efficient attribute.
     *
     * @param examples   The examples to train with. This is a collection of arrays.
     * @param labelIndex The label of the attribute that should be used as an index.
     * @return the index of the attribute to select next.
     */
    public static int selectEfficientAttribute(Collection<Object[]> examples, int labelIndex) {
        // Step 1: Calculate the information gain for all attributes (except the label)
        List<Double> informationGain = EntropyUtils.calcInformationGain(examples, labelIndex);

        // Step 2: Initialize variables to track the maximum information gain and its corresponding attribute index
        double max = Double.MIN_VALUE;
        int index = 0;

        // Step 3: Loop through the information gain values to find the attribute with the highest gain
        for (int i = 0; i < informationGain.size(); i++) {
            // Check if the current attribute's information gain is higher than the previous maximum
            if (informationGain.get(i) > max) {
                // If the current attribute is the label index, skip it by adjusting the index
                if (i < labelIndex) {
                    max = informationGain.get(i);
                    index = i;
                } else {
                    // Adjust index if the current attribute is after the labelIndex
                    max = informationGain.get(i);
                    index = i + 1;
                }
            }
        }

        // Step 4: Return the index of the attribute with the highest information gain
        return index;
    }

    /**
     * Determines the dominant label type for the given examples.
     *
     * @param examples   the examples to evaluate.
     * @param labelIndex the label index
     * @return the class name of the dominant class.
     */
    public static String getDominantClass(Collection<Object[]> examples, int labelIndex) {
        // Edge case: if examples is empty, return "Example is empty"
        if (examples.isEmpty()) return "Example is empty";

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

        // Return String "dominantLabel has not been assigned" incase dominantLabel has not been assigned a String
        if (dominantLabel == null){
            return "dominantLabel has not been assigned";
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

        for (Object[] example : validationExamples) {
            // Retrieve the actual label from the example
            String actualLabel = (String) example[labelIndex];

            // Let the model make a prediction for the example
            String predictedLabel = decisionTree.predict(example);

            // Check if the prediction was correct
            if (actualLabel.equals(predictedLabel)) {
                correctPredictions++;
            }
        }

        // Calculate and return the accuracy
        return (double) correctPredictions / validationExamples.size();
    }

    public static Map<Object, Collection<Object[]>> partitionData(Collection<Object[]> examples, int attributeIndex) {
        Map<Object, Collection<Object[]>> partitions = new HashMap<>();

        for (Object[] example : examples) {
            Object attributeValue = example[attributeIndex];

            // Check if the key is present, and if not, add it
            if (!partitions.containsKey(attributeValue)) {
                partitions.put(attributeValue, new ArrayList<>());
            }

            // Add the example to the corresponding list
            partitions.get(attributeValue).add(example);
        }

        return partitions;
    }
}