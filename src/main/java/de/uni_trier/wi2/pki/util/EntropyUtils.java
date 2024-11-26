package de.uni_trier.wi2.pki.util;

import java.util.*;

/**
 * Contains methods that help with computing the entropy.
 */
public class EntropyUtils {


    /**
     * Calculates the information gain for all attributes
     *
     * @param matrix     Matrix of the training data (example data), e.g. ArrayList<String[]>
     * @param labelIndex the index of the attribute that contains the class. If the dataset is [Temperature,Weather,PlayFootball] and you want to predict playing
     *                   football, than labelIndex is 2
     * @return the information gain for each attribute
     */
    public static List<Double> calcInformationGain(Collection<Object[]> matrix, int labelIndex) {
        List<Double> informationGain = new ArrayList<>();
        int numAttributes = ((Object[]) matrix.toArray()[0]).length;

        // Step 1: Loop over all attributes except the label
        for (int i = 0; i < numAttributes; i++) {
            // Step 2: Skip the label attribute
            if (i != labelIndex) {
                // Step 3: Calculate information gain for the current attribute
                informationGain.add(calcInformationGainForAttribute(i, matrix, labelIndex));
            }
        }

        // Step 4: Return the list of information gains
        return informationGain;
    }

    /**
     * Calculates the information gain for the given attributes.
     *
     * @param attributeIndex the index of the attribute for which the entropy is to be calculated.
     * @param matrix         Matrix of the training data (example data), e.g. ArrayList<String[]>
     * @param labelIndex     the index of the attribute that contains the class. If the dataset is [Temperature,Weather,PlayFootball] and you want to predict playing
     *                       football, than labelIndex is 2
     * @return the information gain for a single attribute
     */
    public static double calcInformationGainForAttribute(int attributeIndex, Collection<Object[]> matrix, int labelIndex) {
        Map<Object, Long> labelCounts = new HashMap<>();

        // Step 1: Count the occurrences of each label in the dataset
        for (Object[] row : matrix) {
            Object label = row[labelIndex];
            // Update the count for the class label in the map
            labelCounts.put(label, labelCounts.getOrDefault(label, 0L) + 1);
        }

        // Step 2: Convert the label counts to a long array for entropy calculation
        long[] counts = new long[labelCounts.size()];
        int i = 0;
        for (Long count : labelCounts.values()) {
            counts[i++] = count;
        }

        // Step 3: Calculate the entropy of the entire dataset (Entropy(H))
        double EntropieH = calculateEntropy(counts);

        // Step 4: Calculate the rest entropy for the specified attribute (Rest Entropy for A)
        double restEntropieA = calculateRestEntropyForAttribute(attributeIndex, matrix, labelIndex);

        // Step 5: Calculate and return the Information Gain (Entropy(H) - Rest Entropy for A)
        return EntropieH - restEntropieA;
    }

    /**
     * Calculates the entropy for the given parts of the classes. e.g. counts = [3,5] returns entropy 0.954434002924965.
     *
     * @param counts the list containing the sum for each label / value
     * @return the entropy for the given array
     */
    public static double calculateEntropy(long[] counts) {
        double entropy = 0.0;
        long sum = 0;

        // Calcuate the total sum of all counts
        for (long count : counts) {
            sum += count;
        }

        // Calculate the entropy
        for (long count : counts){
            double probability = (double) count / sum;
            entropy -= probability * (Math.log(probability) / Math.log(2));
        }

        return entropy;
    }

    /**
     * Compute the rest entropy for a single attribute.
     *
     * @param attributeIndex the index of the attribute for which the entropy is to be calculated.
     * @param matrix         Matrix of the training data (example data), e.g. ArrayList<String[]>
     * @param labelIndex     the index of the attribute that contains the class. If the dataset is [Temperature,Weather,PlayFootball] and you want to predict playing
     *                       football, than labelIndex is 2
     * @return the rest entropy for a single attribute
     */
    public static double calculateRestEntropyForAttribute(int attributeIndex, Collection<Object[]> matrix, int labelIndex) {
        double restEntropy = 0;
        long countE = matrix.size();
        Map<Object, Long> labelCounts = new HashMap<>();

        // Step 1: Count occurrences of each attribute value in the dataset
        for (Object[] row : matrix) {
            Object attributeValue = row[attributeIndex];
            labelCounts.put(attributeValue, labelCounts.getOrDefault(attributeValue, 0L) + 1);
        }

        // Step 2: Calculate entropy for each attribute value and sum their weighted contributions
        for (Map.Entry<Object, Long> entry : labelCounts.entrySet()) {
            Object attributeValue = entry.getKey();
            long countEi = entry.getValue();

            double probabilityEi = (double) countEi / countE;  // Probability of this attribute value
            double entropyEi = calculateEntropyForAttributeValue(attributeIndex, matrix, attributeValue, labelIndex);  // Entropy for this attribute value

            restEntropy += probabilityEi * entropyEi;  // Add the weighted entropy to the total
        }

        // Return the total rest entropy
        return restEntropy;
    }

    /**
     * Computes the entropy for an attribute value.
     *
     * @param attributeIndex the index of the attribute for which the entropy is to be calculated.
     * @param matrix         Matrix of the training data (example data), e.g. ArrayList<String[]>
     * @param value          attribute value (z.B. 'huge', 'small')
     * @param labelIndex     the index of the attribute that contains the class. If the dataset is [Temperature,Weather,PlayFootball] and you want to predict playing
     *                       football, than labelIndex is 2
     * @return the entropy an attribute value
     */
    public static double calculateEntropyForAttributeValue(int attributeIndex, Collection<Object[]> matrix, Object value, int labelIndex) {
        // Initialize a map to track label counts for the given attribute value
        Map<Object, Long> labelCounts = new HashMap<>();

        // Count label occurrences for rows matching the specified attribute value
        for (Object[] row : matrix) {
            if (row[attributeIndex].equals(value)) {
                Object label = row[labelIndex];
                labelCounts.put(label, labelCounts.getOrDefault(label, 0L) + 1);
            }
        }

        // Convert label counts to an array for entropy calculation
        long[] counts = new long[labelCounts.size()];
        int i = 0;
        for (Long count : labelCounts.values()) {
            counts[i++] = count;
        }

        // Return the entropy based on the counts
        return calculateEntropy(counts);
    }
}