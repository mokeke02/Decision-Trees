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

        List<String[]> parsedLines = new ArrayList<>();

        // Open the file with a BufferedReader
        try (BufferedReader br = new BufferedReader(new FileReader(relativePath))) {
            String line;
            boolean isFirstLine = true;

            // Read each line in the file
            while ((line = br.readLine()) != null) {
                // If the first line is the header and ignoreHeader is true, skip it
                if (isFirstLine && ignoreHeader) {
                    isFirstLine = false;
                    continue;
                }

                // Split the line by the specified delimiter
                String[] values = line.split(delimiter);

                // Add the array of values to the parsedLines list
                parsedLines.add(values);

                // Set isFirstLine to false after the first iteration
                isFirstLine = false;
            }
        }
        return parsedLines;
    }

}
