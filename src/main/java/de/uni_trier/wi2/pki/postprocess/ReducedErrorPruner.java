package de.uni_trier.wi2.pki.postprocess;

import de.uni_trier.wi2.pki.tree.DecisionTree;
import de.uni_trier.wi2.pki.tree.DecisionTreeLeafNode;
import de.uni_trier.wi2.pki.tree.DecisionTreeNode;
import de.uni_trier.wi2.pki.util.ID3Utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;


/**
 * Prunes a trained decision tree in a post-pruning way.
 */
public class ReducedErrorPruner {

    /**
     * The starting classification accuracy.
     */
    private double classificationAccuracy;

    /**
     * The decision tree along the pruning procedure.
     */
    private DecisionTree decisionTree;

    /**
     * Prunes the given decision tree in-place.
     *
     * @param trainedDecisionTree The decision tree to prune.
     * @param validationExamples  the examples to validate the pruning with.
     * @param labelAttributeId    The label attribute.
     */
    public void prune(DecisionTree trainedDecisionTree, Collection<Object[]> validationExamples, int labelAttributeId) {

        this.decisionTree = trainedDecisionTree;
        this.classificationAccuracy = ID3Utils.getClassificationAccuracy(trainedDecisionTree, validationExamples, labelAttributeId);

        pruneTree(trainedDecisionTree, validationExamples, labelAttributeId);
    }

    /**
     * Recursive method for pruning the tree along certain paths.
     *
     * @param currentDecisionTreeNode the current tree node to start from.
     * @param validationExamples      the validation examples.
     * @param labelAttributeIndex     the label attribute index
     */
    private void pruneTree(DecisionTreeNode currentDecisionTreeNode, Collection<Object[]> validationExamples, int labelAttributeIndex) {
        // Basisfall: Wenn der Knoten ein Blatt ist, nichts tun
        if (currentDecisionTreeNode.isLeafNode()) {
            return;
        }

        // Traverse rekursiv alle Kindknoten
        for (DecisionTreeNode child : currentDecisionTreeNode.getSplits().values()) {
            pruneTree(child, validationExamples, labelAttributeIndex);
        }

        // Prüfe, ob der aktuelle Knoten geprunt werden kann
        pruneCurrentNode(currentDecisionTreeNode, validationExamples, labelAttributeIndex);

    }

    private void pruneCurrentNode(DecisionTreeNode currentNode, Collection<Object[]> validationExamples, int labelAttributeIndex) {
        // Speichere die ursprünglichen Kinder
        HashMap<String, DecisionTreeNode> originalSplits = new HashMap<>(currentNode.getSplits());

        // Erstelle eine geprunte Variante (LeafNode) mit der dominanten Klasse
        String dominantClass = ID3Utils.getDominantClass(currentNode.getElements(), labelAttributeIndex);
        DecisionTreeLeafNode prunedNode = new DecisionTreeLeafNode(currentNode.getParent(), currentNode.getElements(), dominantClass);

        // Temporär den Knoten durch die geprunte Variante ersetzen
        currentNode.getSplits().clear(); // Entferne alle Kinder
        currentNode.addSplit("pruned", prunedNode); // Füge den Blattknoten hinzu

        // Berechne die Klassifikationsgüte der geprunten Variante
        double prunedAccuracy = ID3Utils.getClassificationAccuracy(this.decisionTree, validationExamples, labelAttributeIndex);

        // Vergleiche Klassifikationsgüten
        if (prunedAccuracy >= this.classificationAccuracy) {
            // Übernehme das Pruning
            this.classificationAccuracy = prunedAccuracy;
        } else {
            // Rückgängig machen, falls die geprunte Variante schlechter ist
            currentNode.getSplits().clear();
            currentNode.getSplits().putAll(originalSplits); // Wiederherstellen der ursprünglichen Kinder
        }
    }





}
