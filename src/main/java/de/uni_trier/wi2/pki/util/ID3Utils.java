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
        // Create a stack to simulate recursion
        Stack<TreeNodeTask> stack = new Stack<>();
        stack.push(new TreeNodeTask(examples, labelIndex, maximumDepth, currentDepth, parent));

        DecisionTreeNode rootNode = null;

        while (!stack.isEmpty()) {
            TreeNodeTask task = stack.pop();
            examples = task.examples;
            labelIndex = task.labelIndex;
            maximumDepth = task.maximumDepth;
            currentDepth = task.currentDepth;
            parent = task.parent;

            // case 1: no examples
            if (examples.isEmpty()) {
                String dominantClass = getDominantClass(parent.getElements(), labelIndex);
                rootNode = new DecisionTreeLeafNode(parent, examples, dominantClass);
                continue;
            }

            // case 2: all examples with same class
            Iterator<Object[]> iterator = examples.iterator();
            String firstLabel = (String) iterator.next()[labelIndex];
            boolean allSameClass = true;

            while (iterator.hasNext()) {
                Object[] example = iterator.next();
                if (!example[labelIndex].equals(firstLabel)) {
                    allSameClass = false;
                    break;
                }
            }

            if (allSameClass) {
                rootNode = new DecisionTreeLeafNode(parent, examples, firstLabel);
                continue;
            }

            // case 3: max depth reached
            if (maximumDepth != -1 && currentDepth >= maximumDepth) {
                String dominantClass = getDominantClass(examples, labelIndex);
                rootNode = new DecisionTreeLeafNode(parent, examples, dominantClass);
                continue;
            }

            // select best attribute
            int bestAttribute = selectEfficientAttribute(examples, labelIndex);

            // create node for best attribute
            DecisionTreeNode currentNode = new DecisionTreeNode(parent, examples, bestAttribute);

            // split data and create tree iteratively to avoid deep recursion
            Map<Object, Collection<Object[]>> partitions = partitionData(examples, bestAttribute);
            for (Map.Entry<Object, Collection<Object[]>> entry : partitions.entrySet()) {
                Object attributeValue = entry.getKey();
                Collection<Object[]> subset = entry.getValue();

                // Push the task onto the stack for the child node
                stack.push(new TreeNodeTask(subset, labelIndex, maximumDepth, currentDepth + 1, currentNode));

                currentNode.addSplit(attributeValue.toString(), rootNode);
            }
        }

        return rootNode;
    }

    /**
     * Helper class to simulate the recursive call stack
     */
    private static class TreeNodeTask {
        Collection<Object[]> examples;
        int labelIndex;
        int maximumDepth;
        int currentDepth;
        DecisionTreeNode parent;

        TreeNodeTask(Collection<Object[]> examples, int labelIndex, int maximumDepth, int currentDepth, DecisionTreeNode parent) {
            this.examples = examples;
            this.labelIndex = labelIndex;
            this.maximumDepth = maximumDepth;
            this.currentDepth = currentDepth;
            this.parent = parent;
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
        List<Double> informationGain= EntropyUtils.calcInformationGain(examples, labelIndex);

        double max = Double.MIN_VALUE;
        int index=0;
        for (int i=0;i<informationGain.size();i++){
            if (informationGain.get(i) > max) {
                if (i<labelIndex) {
                    max = informationGain.get(i);
                    index = i;
                }
                else{
                    max= informationGain.get(i);
                    index = i+1;
                }
            }
        }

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
        // Edge case: if examples is empty, return "Unknown"
        if (examples.isEmpty()) return "Unknown";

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

        // Return String "Unknown" in case dominantLabel has not been assigned a String
        if (dominantLabel == null){
            return "Unknown";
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
            // Get the actual label from the example
            String actualLabel = (String) example[labelIndex];

            // Make a prediction with the model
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

            // Check if the key is already present, if not, add it
            if (!partitions.containsKey(attributeValue)) {
                partitions.put(attributeValue, new ArrayList<>());
            }

            // Add the example to the corresponding list
            partitions.get(attributeValue).add(example);
        }

        return partitions;
    }
}