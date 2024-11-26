package de.uni_trier.wi2.pki.preprocess;

import java.util.*;

/**
 * Class that holds logic for discretizing values.
 */
public class EqualFrequencyDiscretization extends BinningDiscretizer {

    /**
     * Discretizes a collection of examples according to the number of bins and the respective attribute ID.
     *
     * @param numberOfBins Specifies the number of numeric ranges that the data will be split up in.
     * @param examples     The list of examples to discretize.
     * @param attributeId  The ID of the attribute to discretize.
     * @return the list of discretized examples.
     */
    public List<Object[]> discretize(int numberOfBins, List<Object[]> examples, int attributeId) {
        // Get min and max values for the specified attribute
        double min = determineMin(examples, attributeId);
        double max = determineMax(examples, attributeId);

        // Extract and sort the attribute values
        List<Double> attributeValues = extractAndSort(examples, attributeId);

        // Group the sorted values into bins and assign the bin index to the examples
        return assignBins(examples, attributeId, attributeValues, numberOfBins);
    }

    // Finds the smallest value for the specified attribute
    public double determineMin(List<Object[]> examples, int attributeId) {
        double min = Double.MAX_VALUE;

        for (Object[] example : examples) {
            double value = Double.parseDouble(example[attributeId].toString());
            if (value < min) min = value;
        }
        return min;
    }

    // Finds the largest value for the specified attribute
    public double determineMax(List<Object[]> examples, int attributeId) {
        double max = Double.MIN_VALUE;

        for (Object[] example : examples) {
            double value = Double.parseDouble(example[attributeId].toString());
            if (value > max) max = value;
        }
        return max;
    }

    // Extracts and sorts attribute values in ascending order
    public List<Double> extractAndSort(List<Object[]> examples, int attributeId) {
        List<Double> attributeValues = new ArrayList<>();
        for (Object[] example : examples) {
            attributeValues.add(((Number) example[attributeId]).doubleValue());
        }
        Collections.sort(attributeValues);
        return attributeValues;
    }

    // Assigns each example to a bin based on the attribute values
    public List<Object[]> assignBins(List<Object[]> examples, int attributeId, List<Double> attributeValues, int numberOfBins) {
        List<Object[]> result = new ArrayList<>();
        int binSize = attributeValues.size() / numberOfBins;

        int binIndex = 0;
        int currentCount = 0;

        for (int i = 0; i < attributeValues.size(); i++) {
            double value = attributeValues.get(i);

            // Move to next bin if current one is full
            if (currentCount >= binSize && binIndex < numberOfBins - 1) {
                binIndex++;
                currentCount = 0;
            }

            // Find the example corresponding to the current value
            for (Object[] example : examples) {
                double exampleValue = ((Number) example[attributeId]).doubleValue();
                if (exampleValue == value) {
                    Object[] clonedExample = example.clone();
                    clonedExample[attributeId] = binIndex;
                    result.add(clonedExample);
                    break; // Stop once the value is found
                }
            }

            currentCount++;
        }

        return result;
    }
}