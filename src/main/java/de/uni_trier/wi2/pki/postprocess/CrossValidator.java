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
            // model = ID3Utils.createTree(trainingData,labelAttribute,10);

            // Evaluiere das Modell
            double accuracy = ID3Utils.getClassificationAccuracy(model, testData, labelAttribute);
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



    public static DecisionTree performCrossValidationPruning(List<Object[]> dataset, int labelAttribute,
                                                             BiFunction<List<Object[]>, Integer, DecisionTree> trainFunction,
                                                             BiFunction<DecisionTree, Collection<Object[]>, DecisionTree> pruneFunction,
                                                             int numFolds) {
        List<List<Object[]>> folds = createFolds(dataset, numFolds);
        DecisionTree bestModel = null;
        double accuracyBestModel = 0;

        for (int i = 0; i < numFolds; i++) {
            // Split into training and validation sets
            List<Object[]> testData = folds.get(i);
            List<Object[]> trainingData = getTrainingsData(folds, i, numFolds);

            // Further split training data into D1 (for training) and D2 (for pruning)
            int validationSize = (int) (trainingData.size() * 0.2);
            List<Object[]> validationData = trainingData.subList(0, validationSize);
            List<Object[]> trainData = trainingData.subList(validationSize, trainingData.size());

            // Train the model on D1
            DecisionTree model = trainFunction.apply(trainData, labelAttribute);

            // Prune the model using D2
            DecisionTree prunedModel = pruneFunction.apply(model, validationData);

            // Evaluate the pruned model on the test data
            double accuracy = ID3Utils.getClassificationAccuracy(prunedModel, testData, labelAttribute);

            // Save the best model
            if (accuracy > accuracyBestModel) {
                accuracyBestModel = accuracy;
                bestModel = prunedModel;
            }
        }

        System.out.println("Classification accuracy of best pruned model: " + accuracyBestModel);
        return bestModel;
    }

//


}
