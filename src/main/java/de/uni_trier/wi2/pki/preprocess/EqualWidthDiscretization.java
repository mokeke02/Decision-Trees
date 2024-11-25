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

        // Step 1: Find the minimum and maximum values for the specified attribute
        double min = Double.MAX_VALUE;
        double max = Double.MIN_VALUE;

        for (Object[] example : examples) {
            double value = Double.parseDouble(example[attributeId].toString());

            if (value < min) min = value;
            if (value > max) max = value;
        }

        // Step 2: Calculate the width of each bin based on the range and number of bins
        double binWidth = (max - min) / numberOfBins;

        // Step 3: Assign each example's attribute value to a bin
        for (Object[] example : examples) {

            // Clone the example to avoid modifying the original data
            Object[] discretizedExample = example.clone();

            // Get the attribute value for binning
            double value = Double.parseDouble(example[attributeId].toString());

            // Calculate the bin index for this value
            int binIndex = (int) ((value - min) / binWidth);

            // Handle edge case where value == max to avoid an out-of-range index
            if (binIndex == numberOfBins) {
                binIndex = numberOfBins - 1;
            }

            // Replace the original attribute value with the calculated bin index
            discretizedExample[attributeId] = String.valueOf(binIndex);

            // Add the discretized example to the output list
            result.add(discretizedExample);
        }

        // Return the list of discretized examples
        return result;
    }


}
