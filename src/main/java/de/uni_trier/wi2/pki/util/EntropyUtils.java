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
        int length = ((Object[]) matrix.toArray()[0]).length;

        for (int i = 0; i < length; i++) {
            if (i!=labelIndex){
            informationGain.add(calcInformationGainForAttribute(i,matrix,labelIndex));
            }
        }

        return  informationGain;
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

        // Step 1: Filter rows by attribute value and count class labels
        for (Object[] row : matrix) {
                Object label = row[labelIndex];
                labelCounts.put(label, labelCounts.getOrDefault(label, 0L) + 1);
        }
        // Directly convert labelCounts to a long array
        long[] counts = new long[labelCounts.size()];
        int i = 0;
        for (Long count : labelCounts.values()) {
            counts[i++] = count;
        }
        double EntropieH = calculateEntropy(counts);
        double restEntropieA = calculateRestEntropyForAttribute(attributeIndex, matrix, labelIndex);
        // return Information Gain for attribute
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

        double restEntropy=0;
        long countE=matrix.size();
        Map<Object, Long> labelCounts = new HashMap<>();

        // Step 1: Filter rows by attribute value and count class labels
        for (Object[] row : matrix) {
            Object label = row[attributeIndex];
            labelCounts.put(label, labelCounts.getOrDefault(label, 0L) + 1);
        }

        // Schritt 2: Durchlaufe die HashMap und berechne die Formel für jedes Schlüssel-Wert-Paar
        for (Map.Entry<Object, Long> entry : labelCounts.entrySet()) {
            Object attributeValue = entry.getKey(); // Schlüssel (z.B. "groß" oder "klein")
            long countEi = entry.getValue();        // Wert |E_i| (z.B. Anzahl der "groß" Einträge)

            // Berechne |E_i| / |E|
            double probabilityEi = (double) countEi / countE;

            // Berechne die Entropie H(E_i) für den aktuellen Attributwert
            double entropyEi = calculateEntropyForAttributeValue(attributeIndex, matrix, attributeValue, labelIndex);

            // Berechne den Beitrag zur Restentropie und addiere ihn zu restEntropy
            restEntropy += probabilityEi * entropyEi;
        }

        // Calculate and return the rest entropy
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

        // Initialize a map to count occurences of each label class for the given attribute value
        Map<Object, Long> labelCounts = new HashMap<>();

        // Step 1: Filter rows by attribute value and count class labels
        for (Object[] row : matrix) {
            if (row[attributeIndex].equals(value)) {
                Object label = row[labelIndex];
                labelCounts.put(label, labelCounts.getOrDefault(label, 0L) + 1);
            }
        }

        // Directly convert labelCounts to a long array
        long[] counts = new long[labelCounts.size()];
        int i = 0;
        for (Long count : labelCounts.values()) {
            counts[i++] = count;
        }

        // Calculate and return the entropy
        return calculateEntropy(counts);
    }

}