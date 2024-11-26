package de.uni_trier.wi2.pki.preprocess;

import java.util.*;

/**
 * Class that holds logic for discretizing values using K-means clustering.
 */
public class KMeansDiscretizer extends BinningDiscretizer {

    /**
     * Discretizes a collection of examples according to the number of bins (clusters) and the respective attribute ID.
     *
     * @param numberOfBins Specifies the number of numeric clusters that the data will be split up in.
     * @param examples     The list of examples to discretize.
     * @param attributeId  The ID of the attribute to discretize.
     * @return the list of discretized examples.
     */
    public List<Object[]> discretize(int numberOfBins, List<Object[]> examples, int attributeId) {
        // Step 1: Extract the attribute values for discretization
        double[] values = extractAttributesForDiscretization(examples, attributeId);

        // Step 2: Initialize centroids by randomly selecting values
        double[] centroids = initializeCentroids(values, numberOfBins);

        // Step 3: Initialize the cluster assignments and flag for centroid changes
        int[] clusters = new int[values.length];
        boolean centroidsChanged = true;

        // Step 4: Iterate until centroids stabilize
        while (centroidsChanged) {
            centroidsChanged = false;

            // Step 4.1: Assign each value to the nearest centroid
            for (int i = 0; i < values.length; i++) {
                int nearestCentroid = findNearestCentroid(values[i], centroids);

                // If the assignment changes, mark centroids for recalculation
                if (clusters[i] != nearestCentroid) {
                    clusters[i] = nearestCentroid;
                    centroidsChanged = true;
                }
            }

            // Step 4.2: Recalculate centroids based on current assignments
            centroids = calculateNewCentroids(values, clusters, numberOfBins);
        }

        // Step 5: Create and return discretized examples based on final clusters
        return createDiscretizedExamples(examples, clusters, attributeId);
    }


    /**
     * Initializes the centroids for the K-means algorithm.
     *
     * @param values The values to be clustered.
     * @param numberOfBins The number of clusters (centroids).
     * @return An array of initial centroids.
     */
    private double[] initializeCentroids(double[] values, int numberOfBins) {
        // Step 1: Create a Random object for generating random indices
        Random random = new Random();

        // Step 2: Initialize the centroids array
        double[] centroids = new double[numberOfBins];

        // Step 3: Track which indices have been selected
        boolean[] usedIndices = new boolean[values.length];

        // Step 4: Randomly select unique values as centroids
        for (int i = 0; i < numberOfBins; i++) {
            int randomIndex = random.nextInt(values.length);

            // Step 5: Check if the index is already used, if not, assign to centroids
            if (!usedIndices[randomIndex]) {
                centroids[i] = values[randomIndex];
                usedIndices[randomIndex] = true;
            } else {
                i--; // Retry if index is already used
            }
        }

        // Step 6: Return the centroids
        return centroids;
    }

    /**
     * Finds the nearest centroid for a given value.
     *
     * @param value The value to cluster.
     * @param centroids The array of centroid values.
     * @return The index of the nearest centroid.
     */
    private int findNearestCentroid(double value, double[] centroids) {
        double min = Double.MAX_VALUE;
        int nearestIndex = 0;

        // Step 1: Check each centroid to find the closest one
        for (int i = 0; i < centroids.length; i++) {
            // Step 2: Calculate the distance to the current centroid
            double distance = Math.abs(value - centroids[i]);

            // Step 3: If the current distance is smaller, update the closest centroid
            if (distance < min) {
                min = distance;
                nearestIndex = i;
            }
        }

        // Step 4: Return the closest centroid index
        return nearestIndex;
    }

    /**
     * Calculates new centroids based on current cluster assignments.
     *
     * @param values The original values.
     * @param clusters The current cluster assignments.
     * @param numberOfBins The number of clusters.
     * @return The recalculated centroids.
     */
    private double[] calculateNewCentroids(double[] values, int[] clusters, int numberOfBins) {
        double[] centroids = new double[numberOfBins];

        // Calculate the centroid for each cluster
        for (int i = 0; i < numberOfBins; i++) {
            double clusterSum = 0;
            int clusterCounter = 0;

            // Sum values for the current cluster
            for (int j = 0; j < clusters.length; j++) {
                if (clusters[j] == i) {
                    clusterSum += values[j];
                    clusterCounter++;
                }
            }

            // Calculate the centroid as the average if there are values, else set to 0
            centroids[i] = (clusterCounter > 0) ? clusterSum / clusterCounter : 0;
        }
        return centroids;
    }

    // Extract attribute values from examples for discretization
    private double[] extractAttributesForDiscretization(List<Object[]> examples, int attributeId) {
        double[] values = new double[examples.size()];
        for (int i = 0; i < examples.size(); i++) {
            values[i] = (double) examples.get(i)[attributeId]; // Get the attribute value
        }
        return values;
    }

    // Create discretized examples with cluster IDs replacing the attribute values
    private List<Object[]> createDiscretizedExamples(List<Object[]> examples, int[] clusters, int attributeId) {
        List<Object[]> result = new ArrayList<>();
        for (int i = 0; i < examples.size(); i++) {
            Object[] example = examples.get(i).clone();
            example[attributeId] = clusters[i]; // Replace attribute with cluster ID
            result.add(example);
        }
        return result;
    }
}
