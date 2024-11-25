package de.uni_trier.wi2.pki.io;

import de.uni_trier.wi2.pki.tree.DecisionTree;
import de.uni_trier.wi2.pki.tree.DecisionTreeLeafNode;
import de.uni_trier.wi2.pki.tree.DecisionTreeNode;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Serializes the decision tree in form of an XML structure.
 */
public class XMLWriter {

    public static final String N_DECISION_TREE = "DecisionTree";
    public static final String N_NODE = "Node";
    public static final String N_IF = "IF";
    public static final String N_LEAF_NODE = "LeafNode";

    public static final String A_ATTRIBUTE = "attributeIndex";
    public static final String A_VALUE = "value";
    public static final String A_CLASS = "class";

    /**
     * Serialize decision tree to specified path.
     *
     * @param path         the path to write to.
     * @param decisionTree the tree to serialize.
     * @throws IOException if something goes wrong.
     */
    public static void writeXML(String path, DecisionTree decisionTree) throws IOException {
        try (OutputStream outputStream = new FileOutputStream(path)) {
            writeXML(outputStream, decisionTree);
        } catch (IOException ioe) {
            System.out.println("Something went wrong: XML Writer");
        }
    }

    /**
     * Serialize decision tree to the specified output stream.
     *
     * @param outputStream the stream to write to.
     * @param decisionTree the tree to serialize.
     */
    public static void writeXML(OutputStream outputStream, DecisionTree decisionTree) {
        Document document = new Document();

        // Create root element
        Element root = new Element(N_DECISION_TREE);
        document.setRootElement(root);

        // Add nodes recursively starting from the root of the tree
        if (decisionTree != null) {
            addNode(decisionTree, root);
            System.out.println("Decision Tree successfully trained and saved.");
        } else {
            System.out.println("Cannot write XML File with empty DecisionTree");
        }

        // Write XML to the output stream
        XMLOutputter xmlOutputter = new XMLOutputter(Format.getPrettyFormat());
        try {
            xmlOutputter.output(document, outputStream);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Recursively adds nodes to the tree by being called for every subtree.
     *
     * @param decTreeNode   the decision tree node representing a subtree.
     * @param xmlParentElem the parent element in the XML to append to.
     */
    private static void addNode(DecisionTreeNode decTreeNode, Element xmlParentElem) {
        if (decTreeNode.getClass() == DecisionTreeLeafNode.class) {
            DecisionTreeLeafNode leafNode = (DecisionTreeLeafNode) decTreeNode;

            // Create leaf node element
            Element leafElement = new Element(N_LEAF_NODE);
            leafElement.setAttribute(A_CLASS, leafNode.getLabelClass());

            // Append leaf element to parent
            xmlParentElem.addContent(leafElement);
        } else {
            // Create decision node element
            Element nodeElement = new Element(N_NODE);
            nodeElement.setAttribute(A_ATTRIBUTE, String.valueOf(decTreeNode.getAttributeIndex()));

            // Add child nodes for each branch
            for (Map.Entry<String, DecisionTreeNode> branch : decTreeNode.getSplits().entrySet()) {
                Element ifElement = new Element(N_IF);
                ifElement.setAttribute(A_VALUE, branch.getKey().toString());

                // Recurse for the child node
                addNode(branch.getValue(), ifElement);

                // Append the "IF" element to the current node
                nodeElement.addContent(ifElement);
            }

            // Append the current node element to the parent
            xmlParentElem.addContent(nodeElement);
        }
    }

}
