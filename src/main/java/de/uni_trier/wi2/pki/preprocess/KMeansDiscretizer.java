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
        double[] values = new double[examples.size()];
        for (int i = 0; i < examples.size(); i++) {
            values[i] = (double) examples.get(i)[attributeId]; // Extract attribute value from each example
        }

        // Step 2: Initialize centroids using random values from the data
        double[] centroids = initializeCentroids(values, numberOfBins);

        // Step 3: Initialize the cluster array and set the flag indicating centroid changes
        int[] clusters = new int[values.length];
        boolean centroidsChanged = true;

        // Step 4: Iterate until centroids no longer change
        while (centroidsChanged) {
            centroidsChanged = false;

            // Step 4.1: Assign each value to the nearest centroid (cluster)
            for (int i = 0; i < values.length; i++) {
                // Find the closest centroid for the current value
                int nearestCentroid = findNearestCentroid(values[i], centroids);

                // If the cluster assignment changes, mark that centroids have changed
                if (clusters[i] != nearestCentroid) {
                    clusters[i] = nearestCentroid; // Assign the new cluster
                    centroidsChanged = true; // Indicate that centroids need recalculating
                }
            }

            // Step 4.2: Recalculate the centroids based on the new cluster assignments
            centroids = calculateNewCentroids(values, clusters, numberOfBins);
        }

        // Step 5: Create the discretized examples based on the final cluster assignments
        List<Object[]> result = new ArrayList<>();
        for (int i = 0; i < examples.size(); i++) {
            Object[] example = examples.get(i).clone(); // Clone the example to avoid modifying original data
            example[attributeId] = clusters[i]; // Replace the original attribute value with the cluster ID
            result.add(example); // Add the modified example to the result list
        }

        // Step 6: Return the list of discretized examples
        return result;
    }


    /**
     * Initializes the centroids for the K-means algorithm.
     *
     * @param values The values to be clustered.
     * @param numberOfBins The number of clusters (centroids).
     * @return An array of initial centroids.
     */
    private double[] initializeCentroids(double[] values, int numberOfBins) {

        // Step 1: Initialize the Random object for random number generation
        Random random = new Random();

        // Step 2: Create an array to store the centroids
        double[] centroids = new double[numberOfBins];

        // Step 3: Initialize a boolean array to keep track of which indices have already been used
        boolean[] usedIndices = new boolean[values.length];

        // Step 4: Randomly select unique values from 'values' to initialize centroids
        for (int i = 0; i < numberOfBins; i++) {
            int randomIndex = random.nextInt(values.length); // Generate a random index between 0 and values.length - 1

            // Step 5: Check if the random index has already been used
            if (!usedIndices[randomIndex]) {
                centroids[i] = values[randomIndex]; // Assign the value at randomIndex to the centroids array
                usedIndices[randomIndex] = true; // Mark this index as used
            } else {
                i--; // If the index was already used, repeat the iteration to pick a new random index
            }
        }

        // Step 6: Return the initialized centroids array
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

        double min = Double.MAX_VALUE; // Initialize minimum distance to a very large value
        double distance = 0; // Variable to store the calculated distance between value and centroids
        int nearestIndex = 0; // Variable to store the index of the nearest centroid

        // Step 1: Loop through each centroid to find the one closest to the given value
        for (int i = 0; i < centroids.length; i++) {
            // Step 2: Calculate the Euclidean distance between the current centroid and the value
            distance = Math.sqrt(Math.pow(value - centroids[i], 2));

            // Step 3: If the current distance is smaller than the previous minimum, update the minimum and the nearest centroid index
            if (distance < min) {
                min = distance;
                nearestIndex = i; // Update the index of the nearest centroid
            }
        }

        // Step 4: Return the index of the closest centroid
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

        // Step 1: Calculate the sum and count of values for each cluster
        for (int i = 0; i < numberOfBins; i++) {
            int clusterCounter = 0; // Count of values in the current cluster
            double clusterSum = 0; // Sum of values in the current cluster

            // Iterate over all data points to find those belonging to the current cluster
            for (int j = 0; j < clusters.length; j++) {
                if (clusters[j] == i) { // Check if the data point belongs to cluster i
                    clusterCounter++;
                    clusterSum += values[j];
                }
            }

            // Step 2: Calculate centroid for the cluster if it has values; otherwise, set to 0
            if (clusterCounter > 0) {
                centroids[i] = clusterSum / clusterCounter; // Average of cluster values
            } else {
                centroids[i] = 0; // Set centroid to 0 if the cluster is empty
            }
        }

        // Return the array of calculated centroids
        return centroids;
    }

}
