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
        double[] values = new double[examples.size()];
        for (int i=0; i < examples.size(); i++){
            values[i] = (double) examples.get(i)[attributeId];
        }
        // Zentroiden initialisieren
        double[] centroids = initializeCentroids(values, numberOfBins);
        //Cluster Array bilden
        int[] clusters = new int[values.length];
        boolean centroidsChanged = true;

        while (centroidsChanged) {
            centroidsChanged = false;

            // 3.1 Weise jedem Wert das nächstgelegene Cluster zu
            for (int i = 0; i < values.length; i++) {
                int nearestCentroid = findNearestCentroid(values[i], centroids);
                if (clusters[i] != nearestCentroid) {
                    clusters[i] = nearestCentroid;
                    centroidsChanged = true;
                }
            }

            // 3.2 Berechne die neuen Zentroiden basierend auf den aktuellen Clusterzuweisungen
            centroids = calculateNewCentroids(values, clusters, numberOfBins);
        }


        // 4. Erstelle die diskretisierten Beispiele
        List<Object[]> result = new ArrayList<>();
        for (int i = 0; i < examples.size(); i++) {
            Object[] example = examples.get(i).clone(); // Kopie des Beispiels erstellen
            example[attributeId] = clusters[i]; // Ersetze den Attributwert durch die Cluster-ID
            result.add(example);
        }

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
        //Randomisierer intialisieren
        Random random = new Random();
        // Array für Centroide erstellen
        double[] centroids= new double[numberOfBins];
        // Für den Fall, dass ein Indize doppelt vorkommt wird für jeden Value ein Boolean auf false initialisiert
        boolean[] usedIndices = new boolean[values.length];

        for ( int i =0; i < numberOfBins; i++){
            int randomIndex = random.nextInt(values.length); // generiert eine random Zahl zwischen 0 und der Länge von values-1
            if (!usedIndices[randomIndex]){ //prüft ob der Index schon verwendet wurde
                centroids[i]= values[randomIndex];
                usedIndices[randomIndex]= true;

            }

        }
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
        double distance = 0;
        int nearestIndex = 0;
        for (int i = 0; i < centroids.length; i++){
            distance = Math.sqrt(Math.pow(value - centroids[i], 2));
            if (distance < min){
                min = distance;
                nearestIndex = i;
            }
        }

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
        double[] centroids= new double[numberOfBins];


        for (int i= 0; i < numberOfBins; i++){
            int clusterCounter = 0;
            double clusterSum = 0;
            for (int j=0; j < clusters.length; j++){
                if (clusters[j] == i){
                    clusterCounter++;
                    clusterSum= clusterSum + values[j];
                }
            }

            if (clusterCounter > 0) {
                centroids[i] = (1.0 / clusterCounter) * clusterSum;
            } else {
                centroids[i] = 0; // Zentroid auf 0 setzen, wenn das Cluster leer ist
            }
        }


        return centroids;
    }
}
