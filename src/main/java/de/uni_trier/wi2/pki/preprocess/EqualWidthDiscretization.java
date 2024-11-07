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

        List<Object[]> outputList = new ArrayList<>();

        // Step 1: Find the minimum and maximum values for the attribute to determine the range
        double min = Double.MAX_VALUE;
        double max = Double.MIN_VALUE;

        for (Object[] example : examples) {
            double value = ((Number) example[attributeId]).doubleValue();
            if (value < min) min = value;
            if (value > max) max = value;
        }

        // Step 2: Calculate the width of each bin
        double binWidth = (max - min) / numberOfBins;


        // Step 3: Discretize each example's attribute based on the bin ranges
        for (Object[] example : examples) {

            // Clone to avoid modifying the original
            Object[] discretizedExample = example.clone();

            double value = ((Number) example[attributeId]).doubleValue();

            // Calculate the bin index for this value
            int binIndex = (int) ((value - min) / binWidth);
            if (binIndex == numberOfBins) {
                // Handle edge case where value == max
                binIndex = numberOfBins - 1;
            }

            // Replace the original attribute value with the bin index
            discretizedExample[attributeId] = binIndex;
            outputList.add(discretizedExample);
        }

        return outputList;
    }

}
