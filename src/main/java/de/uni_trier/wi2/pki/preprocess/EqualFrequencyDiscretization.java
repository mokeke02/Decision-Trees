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
        // zuerst müssen min und max berechnet werden
        double min = Double.MAX_VALUE;
        double max = Double.MIN_VALUE;
        for (Object[] example : examples) {
            double value = ((Number) example[attributeId]).doubleValue();
            if (value < min) min = value;
            if (value > max) max = value;
        }

        List<Double> attributeValues = new ArrayList<>(); // Liste zum Speichern der Werte der Attribut-Spalte

        for (Object[] example : examples) {
            // Extrahiere den Wert der gewünschten Spalte, konvertiere ihn zu Double und füge ihn zur Liste hinzu
            attributeValues.add(((Number) example[attributeId]).doubleValue());
        }
        Collections.sort(attributeValues);

        int binSize = attributeValues.size() / numberOfBins;

        int binIndex = 0; // Startet mit dem ersten Bin
        int currentCount = 0;


        for (int i = 0; i < attributeValues.size(); i++) {
            double value = attributeValues.get(i);

            // Falls wir binSize Werte in diesem Bin haben, wechseln wir zum nächsten Bin
            if (currentCount >= binSize && binIndex < numberOfBins - 1) {
                binIndex++;
                currentCount = 0; // Zähler für den neuen Bin zurücksetzen
            }

            // Finde das entsprechende `example` mit dem Wert `value`
            for (Object[] example : examples) {
                double exampleValue = ((Number) example[attributeId]).doubleValue();
                if (exampleValue == value) {
                    // Klone das `example`
                    Object[] clonedExample = example.clone();

                    // Weisen Sie den `binIndex` im geklonten `example` an der Position `attributeId` zu
                    clonedExample[attributeId] = binIndex;

                    // Fügen Sie das geklonte und modifizierte `example` zur Ausgabe-Liste hinzu
                    result.add(clonedExample);

                    break; // Nach dem Hinzufügen zur Liste die innere Schleife beenden
                }
            }

            currentCount++; // Zähler für die Anzahl der Werte im aktuellen Bin erhöhen
        }

        return result;
    }

}
