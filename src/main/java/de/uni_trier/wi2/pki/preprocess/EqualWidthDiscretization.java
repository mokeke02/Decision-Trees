package de.uni_trier.wi2.pki.preprocess;

import java.io.Console;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Class that holds logic for discretizing values.
 */
public class EqualWidthDiscretization extends BinningDiscretizer {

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

        // Step 1: Find the smallest and largest values of the specified attribute
        double min = determineMin(examples, attributeId);
        double max = determineMax(examples, attributeId);

        // Step 2: Calculate the width of each bin
        double binWidth = (max - min) / numberOfBins;

        // Step 3: Assign each example to a bin based on its attribute value
        for (Object[] example : examples) {

            // Copy the example to avoid modifying the original
            Object[] discretizedExample = example.clone();

            // Get the current value of the attribute
            double value = Double.parseDouble(example[attributeId].toString());

            // Determine which bin the value belongs to
            int binIndex = (int) ((value - min) / binWidth);

            // Ensure the maximum value goes into the last bin
            if (binIndex == numberOfBins) {
                binIndex = numberOfBins - 1;
            }

            // Set the bin index as the new value for the attribute
            discretizedExample[attributeId] = String.valueOf(binIndex);

            // Add the discretized example to the result list
            result.add(discretizedExample);
        }

        // Return the list of discretized examples
        return result;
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
}
