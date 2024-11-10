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

        List<Object[]> result = new ArrayList<>();

        // Step 1: Determine the minimum and maximum values for the specified attribute
        double min = Double.MAX_VALUE;
        double max = Double.MIN_VALUE;

        for (Object[] example : examples) {
            double value = ((Number) example[attributeId]).doubleValue();
            if (value < min) min = value;
            if (value > max) max = value;
        }

        // Step 2: Extract and sort all values of the specified attribute
        List<Double> attributeValues = new ArrayList<>();
        for (Object[] example : examples) {
            attributeValues.add(((Number) example[attributeId]).doubleValue());
        }
        Collections.sort(attributeValues);

        // Calculate bin size based on the total number of values and requested number of bins
        int binSize = attributeValues.size() / numberOfBins;

        int binIndex = 0; // Initialize to first bin
        int currentCount = 0; // Track number of values assigned to the current bin

        // Step 3: Iterate over sorted attribute values, assigning them to bins
        for (int i = 0; i < attributeValues.size(); i++) {
            double value = attributeValues.get(i);

            // Move to the next bin once binSize values have been assigned to the current bin
            if (currentCount >= binSize && binIndex < numberOfBins - 1) {
                binIndex++;
                currentCount = 0; // Reset count for the new bin
            }

            // Find and clone the original example with the current value
            for (Object[] example : examples) {
                double exampleValue = ((Number) example[attributeId]).doubleValue();
                if (exampleValue == value) {
                    // Clone the example to avoid modifying the original
                    Object[] clonedExample = example.clone();

                    // Assign the current bin index to the attribute in the cloned example
                    clonedExample[attributeId] = binIndex;

                    // Add the modified example to the result list
                    result.add(clonedExample);

                    break; // Stop searching for this value once added
                }
            }

            currentCount++; // Increment count for values in the current bin
        }

        return result;
    }

}
