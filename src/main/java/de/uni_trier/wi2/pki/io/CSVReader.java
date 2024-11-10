package de.uni_trier.wi2.pki.io;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Is used to read in CSV files.
 */
public class CSVReader {

    /**
     * Read a CSV file and return a list of string arrays.
     *
     * @param relativePath the path where the CSV file is located (has to be relative path!)
     * @param delimiter    the delimiter symbol which is used in the CSV
     * @param ignoreHeader A boolean that indicates whether to ignore the header line or not, i.e., whether to include the first line into the list or not
     * @return A list that contains string arrays. Each string array stands for one parsed line of the CSV file
     * @throws IOException if something goes wrong. Exception should be handled at the calling function.
     */
    public static List<String[]> readCsvToArray(String relativePath, String delimiter, boolean ignoreHeader) throws IOException {

        // Initialize a list to store parsed lines as arrays of values
        List<String[]> parsedLines = new ArrayList<>();

        // Open the file using BufferedReader for efficient reading
        try (BufferedReader br = new BufferedReader(new FileReader(relativePath))) {
            String line;
            boolean isFirstLine = true;

            // Read each line until the end of the file
            while ((line = br.readLine()) != null) {

                // Skip the first line if it is a header and ignoreHeader is true
                if (isFirstLine && ignoreHeader) {
                    isFirstLine = false; // mark header as processed
                    continue;
                }

                // Split the line by the specified delimiter and store values in an array
                String[] values = line.split(delimiter);

                // Add the array of values to the parsedLines list
                parsedLines.add(values);

                // Mark that the first line is processed
                isFirstLine = false;
            }
        }
        // Return the list of parsed lines
        return parsedLines;
    }

}
