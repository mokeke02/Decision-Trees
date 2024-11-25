package de.uni_trier.wi2.pki;


import de.uni_trier.wi2.pki.io.CSVReader;
import de.uni_trier.wi2.pki.io.XMLWriter;
import de.uni_trier.wi2.pki.postprocess.CrossValidator;
import de.uni_trier.wi2.pki.postprocess.ReducedErrorPruner;
import de.uni_trier.wi2.pki.preprocess.BinningDiscretizer;
import de.uni_trier.wi2.pki.preprocess.EqualWidthDiscretization;
import de.uni_trier.wi2.pki.tree.DecisionTree;
import de.uni_trier.wi2.pki.util.ID3Utils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Main {

    public static void main(String[] args) {
        // some constants
        final String FILE_NAME = "churn_data.csv";
        final int LABEL_ATTR_INDEX = 10;

        // parse CSV data
        List<String[]> parsedLines = null;
        try {
            parsedLines = CSVReader.readCsvToArray("target/classes/" + FILE_NAME, ";", true);
        } catch (IOException e) {
            e.printStackTrace();
        }

        // define data types of the dataset
        ArrayList<Boolean> attrIsContinuous = new ArrayList<>();
        attrIsContinuous.add(0, true);
        attrIsContinuous.add(1, false);
        attrIsContinuous.add(2, false);
        attrIsContinuous.add(3, true);
        attrIsContinuous.add(4, true);
        attrIsContinuous.add(5, true);
        attrIsContinuous.add(6, true);
        attrIsContinuous.add(7, false);
        attrIsContinuous.add(8, false);
        attrIsContinuous.add(9, true);
        attrIsContinuous.add(10, false);

        // Train model, evaluate model, write XML, ...



        // 2. Konvertiere in Object[]-Format
        List<Object[]> parsedDataset = new ArrayList<>();
        for (String[] line : Objects.requireNonNull(parsedLines)) {
            parsedDataset.add(line);
        }

        // 3. Daten vorbereiten (optional diskretisieren)
        List<Object[]> dataset = discretizeDataset(parsedDataset, attrIsContinuous, 5);

        // 4. Entscheidungsbaum trainieren
        DecisionTree decisionTree = ID3Utils.createTree(dataset, LABEL_ATTR_INDEX, 10);

        // 5.1 Cross-Validation durchführen
        DecisionTree bestModel = CrossValidator.performCrossValidation(
                dataset,
                LABEL_ATTR_INDEX,
                (data, labelIndex) -> ID3Utils.createTree(data, labelIndex, 10),
                5
        );

        // 5.2 Cross-Validation mit Pruning durchführen
        DecisionTree bestPrunedModel = CrossValidator.performCrossValidationPruning(
                dataset, // Der vollständige Datensatz
                LABEL_ATTR_INDEX, // Index des Label-Attributs
                (data, labelIndex) -> ID3Utils.createTree(data, labelIndex, 10), // Trainingsfunktion (mit Maximaler Tiefe von 10)
                (tree, validationData) -> { // Pruning-Funktion
                    ReducedErrorPruner pruner = new ReducedErrorPruner();
                    pruner.prune(tree, validationData, LABEL_ATTR_INDEX); // Pruning durchführen
                    return tree; // Geprunter Baum wird zurückgegeben
                },
                5 // Anzahl der Folds
        );

        //System.out.println("Beste Klassifikationsgüte mit Pruning erreicht.");


        // 6. Entscheidungsbaum speichern
        try {
            XMLWriter.writeXML("decision_tree.xml", bestModel);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public static List<Object[]> discretizeDataset(List<Object[]> dataset, List<Boolean> attrIsContinuous, int numberOfBins) {
        // Erstelle eine neue Liste, die den diskretisierten Datensatz speichern wird
        List<Object[]> discretizedDataset = new ArrayList<>(dataset);

        // Iteriere über alle Attribute
        for (int attributeIndex = 0; attributeIndex < attrIsContinuous.size(); attributeIndex++) {
            // Prüfe, ob das aktuelle Attribut kontinuierlich ist
            if (attrIsContinuous.get(attributeIndex)) {
                // Diskretisiere das Attribut
                BinningDiscretizer discretizer = new EqualWidthDiscretization(); // Oder ein anderer Diskretisierer
                discretizedDataset = discretizer.discretize(numberOfBins, discretizedDataset, attributeIndex);
            }
        } //

        return discretizedDataset;
    }

}
