package de.uni_trier.wi2.pki.postprocess;

import de.uni_trier.wi2.pki.tree.DecisionTree;
import de.uni_trier.wi2.pki.util.ID3Utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Contains util methods for performing a cross-validation.
 */
public class CrossValidator {

    /**
     * Performs a cross-validation with the specified dataset and the function to train the model.
     *
     * @param dataset        the complete dataset to use.
     * @param labelAttribute the label attribute.
     * @param trainFunction  the function to train the model with.
     * @param numFolds       the number of data folds.
     */
    public static DecisionTree performCrossValidation(List<Object[]> dataset, int labelAttribute, BiFunction<List<Object[]>, Integer, DecisionTree> trainFunction,
                                                      int numFolds) {
        List<List<Object[]>> folds = createFolds(dataset, numFolds);
        DecisionTree bestModel = null;
        double accuracyBestModel = 0;
        for (int i=0; i<numFolds; i++){
            List<Object[]> testData = folds.get(i);
            List<Object[]> trainingData = getTrainingsData(folds, i, numFolds);
            DecisionTree model = trainFunction.apply(trainingData, labelAttribute);

            // Evaluiere das Modell
            double accuracy = evaluateModel(model, testData, labelAttribute);
            if (accuracy > accuracyBestModel) {
                accuracyBestModel = accuracy;
                bestModel = model;
            }
        }


        System.out.println("Classification accuracy of best model: " + accuracyBestModel);
        return bestModel;
    }

    public static List<List<Object[]>> createFolds(List<Object[]> dataset, int numFolds){
        // copy dataset into new List
        List<Object[]> shuffledDataset = new ArrayList<>(dataset);

        Collections.shuffle(shuffledDataset);

        List<List<Object[]>> folds = new ArrayList<>();
        for (int i = 0; i < numFolds; i++) {
            folds.add(new ArrayList<>()); // Initialisiere jeden Fold als leere Liste
        }
        // Verteile die Daten auf die Folds
        for (int i = 0; i < shuffledDataset.size(); i++) {
            folds.get(i % numFolds).add(shuffledDataset.get(i));
        }
        return folds;
    }

    public static List <Object[]> getTrainingsData(List<List<Object[]>> folds, int testIndex, int numFolds){
        List<Object[]> trainingData = new ArrayList<>();
        for (int j = 0; j < numFolds; j++) {
            if (j != testIndex) {
                trainingData.addAll(folds.get(j));
            }
        }
        return trainingData;
    }

    // !--- Entfernen und in getClassificationAccuracy übertragen und aufrufen ---!
    public static double evaluateModel(DecisionTree model, List<Object[]> testData, int labelIndex) {
        int correctPredictions = 0;

        for (Object[] example : testData) {
            // Hole das tatsächliche Label aus dem Beispiel
            String actualLabel = (String) example[labelIndex];

            // Lasse das Modell eine Vorhersage für das Beispiel treffen
            String predictedLabel = model.predict(example);

            // Überprüfe, ob die Vorhersage korrekt war
            if (actualLabel.equals(predictedLabel)) {
                correctPredictions++;
            }
        }

        // Berechne und gebe die Genauigkeit zurück
        return (double) correctPredictions / testData.size();
    }


}
