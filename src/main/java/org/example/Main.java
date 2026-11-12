package org.example;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Main {

    public static void main(String[] args) throws ParserConfigurationException, IOException, SAXException {

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Set<String> stopwords = new HashSet<String>();
        Map<String, Integer> dictionarGlobal = new HashMap<>();
        Map<Integer, Map<Integer,Integer>> documentswords = new HashMap<>();
        Map<Integer, String> docClasses = new HashMap<>();
        Map<String, Integer> globalClassCounts = new HashMap<>();
        int idCurent = 0;
        try {
            Path stop = Path.of("src/stopwords.txt");
            List<String> lines = Files.readAllLines(stop);
            for (String line : lines) {
                stopwords.add(line.trim().toLowerCase());
            }
        } catch (IOException e) {

        }
        int totalDocsCount = 0;
        for (int i = 2504; i <= 2848; i++) {

            String path = "src/Testing/" + i + "NEWS.XML";
            File xmlfile = new File(path);


            if (!xmlfile.exists()) {
                continue;
            }
            HashMap<Integer, Integer> words = new HashMap<>();
            try {
                Document doc = builder.parse(xmlfile);
                totalDocsCount++;
                String clasaDocument = "necunoscut";
                NodeList codesList = doc.getElementsByTagName("codes");

                for (int c = 0; c < codesList.getLength(); c++) {
                    Node codesNode = codesList.item(c);

                    if (codesNode.getNodeType() == Node.ELEMENT_NODE) {
                        org.w3c.dom.Element codesElement = (org.w3c.dom.Element) codesNode;

                        if (codesElement.getAttribute("class").equals("bip:topics:1.0")) {
                            NodeList codeTags = codesElement.getElementsByTagName("code");

                            if (codeTags.getLength() > 0) {
                                org.w3c.dom.Element firstCode = (org.w3c.dom.Element) codeTags.item(0);
                                clasaDocument = firstCode.getAttribute("code");
                                break;
                            }
                        }
                    }
                }

                docClasses.put(i, clasaDocument);
                globalClassCounts.put(clasaDocument, globalClassCounts.getOrDefault(clasaDocument, 0) + 1);

                try (FileWriter myWriter = new FileWriter(i+".txt")) {

                    NodeList titlu = doc.getElementsByTagName("title");
                    for (int r = 0; r < titlu.getLength(); r++) {
                        Node node = titlu.item(r);
                        String continutTitlu = node.getTextContent().toLowerCase().replaceAll("\\p{Punct}+", " ").replaceAll("\\p{javaDigit}+", " ");
                        String[] cuvinte = continutTitlu.split("\\s+");
                        for (String cuvant : cuvinte) {

                            if (!cuvant.isEmpty() && !stopwords.contains(cuvant) && cuvant.length()>2 ) {
                                if (!dictionarGlobal.containsKey(cuvant)) {
                                    dictionarGlobal.put(cuvant, idCurent);
                                    idCurent++;
                                }

                                int wordId = dictionarGlobal.get(cuvant);


                                words.put(wordId, words.getOrDefault(wordId, 0) + 1);
                                myWriter.write(cuvant + " ");
                            }



                        }


                    }
                    myWriter.write("\n");


                    NodeList text = doc.getElementsByTagName("text");
                    for (int t = 0; t < text.getLength(); t++) {
                        Node node = text.item(t);
                        String continutText = node.getTextContent().toLowerCase().replaceAll("\\p{Punct}+"," ").replaceAll("\\p{javaDigit}+"," " );
                        String[] cuvinte = continutText.split("\\s+");
                        for (String cuvant : cuvinte) {

                            if (!cuvant.isEmpty() && !stopwords.contains(cuvant) && cuvant.length()>2 ) {
                                if (!dictionarGlobal.containsKey(cuvant)) {
                                    dictionarGlobal.put(cuvant, idCurent);
                                    idCurent++;
                                }

                                int wordId = dictionarGlobal.get(cuvant);


                                words.put(wordId, words.getOrDefault(wordId, 0) + 1);
                                myWriter.write(cuvant + " ");
                            }



                        }

                    }
                    documentswords.put(i,words );

                    myWriter.write("\n");

                    myWriter.write("Dictionar Global\n");
                    for (Map.Entry<String, Integer> pereche : dictionarGlobal.entrySet()) {
                        myWriter.write(pereche.getKey() + " : " + pereche.getValue() + "\n");
                    }

                    myWriter.write("\nFrecventa in acest text\n");
                    for (Map.Entry<Integer, Integer> pereche : words.entrySet()) {
                        myWriter.write(pereche.getKey() + " : " + pereche.getValue() + "\n");
                    }
                }
            } catch (Exception e) {
                System.out.println(" eroare la fișierul: " + xmlfile.getName());
                e.printStackTrace();
            }
        }
        for (int i = 2917; i <= 5697; i++) {

            String path = "src/Training/" + i + "NEWS.XML";
            File xmlfile = new File(path);


            if (!xmlfile.exists()) {
                continue;
            }
            HashMap<Integer, Integer> words = new HashMap<>();
            try {
                Document doc = builder.parse(xmlfile);
                totalDocsCount++;
                String clasaDocument = "necunoscut";
                NodeList codesList = doc.getElementsByTagName("codes");

                for (int c = 0; c < codesList.getLength(); c++) {
                    Node codesNode = codesList.item(c);

                    if (codesNode.getNodeType() == Node.ELEMENT_NODE) {
                        org.w3c.dom.Element codesElement = (org.w3c.dom.Element) codesNode;

                        if (codesElement.getAttribute("class").equals("bip:topics:1.0")) {
                            NodeList codeTags = codesElement.getElementsByTagName("code");

                            if (codeTags.getLength() > 0) {
                                org.w3c.dom.Element firstCode = (org.w3c.dom.Element) codeTags.item(0);
                                clasaDocument = firstCode.getAttribute("code");
                                break;
                            }
                        }
                    }
                }

                docClasses.put(i, clasaDocument);
                globalClassCounts.put(clasaDocument, globalClassCounts.getOrDefault(clasaDocument, 0) + 1);

                try (FileWriter myWriter = new FileWriter(i+".txt")) {

                    NodeList titlu = doc.getElementsByTagName("title");
                    for (int r = 0; r < titlu.getLength(); r++) {
                        Node node = titlu.item(r);
                        String continutTitlu = node.getTextContent().toLowerCase().replaceAll("\\p{Punct}+", " ").replaceAll("\\p{javaDigit}+", " ");
                        String[] cuvinte = continutTitlu.split("\\s+");
                        for (String cuvant : cuvinte) {

                            if (!cuvant.isEmpty() && !stopwords.contains(cuvant) && cuvant.length()>2 ) {
                                if (!dictionarGlobal.containsKey(cuvant)) {
                                    dictionarGlobal.put(cuvant, idCurent);
                                    idCurent++;
                                }

                                int wordId = dictionarGlobal.get(cuvant);


                                words.put(wordId, words.getOrDefault(wordId, 0) + 1);
                                myWriter.write(cuvant + " ");
                            }



                        }


                    }
                    myWriter.write("\n");


                    NodeList text = doc.getElementsByTagName("text");
                    for (int t = 0; t < text.getLength(); t++) {
                        Node node = text.item(t);
                        String continutText = node.getTextContent().toLowerCase().replaceAll("\\p{Punct}+"," ").replaceAll("\\p{javaDigit}+"," " );
                        String[] cuvinte = continutText.split("\\s+");
                        for (String cuvant : cuvinte) {

                            if (!cuvant.isEmpty() && !stopwords.contains(cuvant) && cuvant.length()>2 ) {
                                if (!dictionarGlobal.containsKey(cuvant)) {
                                    dictionarGlobal.put(cuvant, idCurent);
                                    idCurent++;
                                }

                                int wordId = dictionarGlobal.get(cuvant);


                                words.put(wordId, words.getOrDefault(wordId, 0) + 1);
                                myWriter.write(cuvant + " ");
                            }



                        }

                    }
                    documentswords.put(i,words );

                    myWriter.write("\n");

                    myWriter.write("Dictionar Global\n");
                    for (Map.Entry<String, Integer> pereche : dictionarGlobal.entrySet()) {
                        myWriter.write(pereche.getKey() + " : " + pereche.getValue() + "\n");
                    }

                    myWriter.write("\nFrecventa in acest text\n");
                    for (Map.Entry<Integer, Integer> pereche : words.entrySet()) {
                        myWriter.write(pereche.getKey() + " : " + pereche.getValue() + "\n");
                    }
                }
            } catch (Exception e) {
                System.out.println(" eroare la fișierul: " + xmlfile.getName());
                e.printStackTrace();
            }
        }
        double entropieS = calculEntropie(globalClassCounts, totalDocsCount);
        Map<Integer, Double> informationGains = new HashMap<>();
        for (Map.Entry<String, Integer> entry : dictionarGlobal.entrySet()) {
            int wordId = entry.getValue();

            int docsCuCuvant = 0;
            int docsFaraCuvant = 0;
            Map<String, Integer> clasaCuCuvant = new HashMap<>();
            Map<String, Integer> clasaFaraCuvant = new HashMap<>();
            for (Map.Entry<Integer, Map<Integer, Integer>> docEntry : documentswords.entrySet()) {
                int docId = docEntry.getKey();
                String clasa = docClasses.get(docId);

                if (docEntry.getValue().containsKey(wordId)) {
                    docsCuCuvant++;
                    clasaCuCuvant.put(clasa, clasaCuCuvant.getOrDefault(clasa, 0) + 1);
                } else {
                    docsFaraCuvant++;
                    clasaFaraCuvant.put(clasa, clasaFaraCuvant.getOrDefault(clasa, 0) + 1);
                }
            }
            double entropieCu = calculEntropie(clasaCuCuvant, docsCuCuvant);
            double entropieFara = calculEntropie(clasaFaraCuvant, docsFaraCuvant);
            double ig = entropieS - ((double) docsCuCuvant / totalDocsCount) * entropieCu - ((double) docsFaraCuvant / totalDocsCount) * entropieFara;

            informationGains.put(wordId, ig);
        }
        double PRAG_IG = 0.5;
        Map<Integer, Integer> mappingNoiId = new HashMap<>();
        List<Map.Entry < String , Integer >> atributeSelectate = new ArrayList<>();

        int idNou = 0;
        for (Map.Entry<String, Integer> entry : dictionarGlobal.entrySet()) {
            int vechiulId = entry.getValue();
            if (informationGains.get(vechiulId) >= PRAG_IG) {
                mappingNoiId.put(vechiulId, idNou);
                atributeSelectate.add(entry);
                idNou++;
            }
        }
        try (FileWriter trainWriter = new FileWriter("rezultat_train.txt");
             FileWriter testWriter = new FileWriter("rezultat_test.txt")) {


            for (Map.Entry<String, Integer> atribut : atributeSelectate) {
                String linieAtribut = "@attribute " + atribut.getKey() + " " + informationGains.get(atribut.getValue()) + "\n";
                trainWriter.write(linieAtribut);
                testWriter.write(linieAtribut);
            }

            trainWriter.write("\n@data\n");
            testWriter.write("\n@data\n");

            for (Map.Entry<Integer, Map<Integer, Integer>> docEntry : documentswords.entrySet()) {
                int docId = docEntry.getKey();
                Map<Integer, Integer> wordFrequencies = docEntry.getValue();

                TreeMap<Integer, Integer> vectorNou = new TreeMap<>();

                for (Map.Entry<Integer, Integer> cuvant : wordFrequencies.entrySet()) {
                    int idVechi = cuvant.getKey();
                    if (mappingNoiId.containsKey(idVechi)) {
                        vectorNou.put(mappingNoiId.get(idVechi), cuvant.getValue());
                    }
                }


                if (!vectorNou.isEmpty()) {
                    StringBuilder linie = new StringBuilder();
                    for (Map.Entry<Integer, Integer> pereche : vectorNou.entrySet()) {
                        linie.append(pereche.getKey()).append(":").append(pereche.getValue()).append(" ");
                    }
                    linie.append("#").append(docClasses.get(docId)).append("\n");


                    if (docId <= 2848) {
                        testWriter.write(linie.toString());
                    } else {
                        trainWriter.write(linie.toString());
                    }
                }
            }

            System.out.println("Fișierele Train și Test au fost generate cu succes! Au rămas " + mappingNoiId.size() + " atribute din " + dictionarGlobal.size());
        }

        try (FileWriter myWriter = new FileWriter("documents words.txt")){
            for(Integer doc: documentswords.keySet()){
                myWriter.write(doc + "=" + documentswords.get(doc) + "\n");
            }
        }
    }



    private static double calculEntropie(Map<String, Integer> classCounts, int totalElements) {
        if (totalElements == 0) return 0.0;

        double entropie = 0.0;
        for (int count : classCounts.values()) {
            if (count > 0) {
                double probabilitate = (double) count / totalElements;
                entropie -= probabilitate * (Math.log(probabilitate) / Math.log(2.0));
            }
        }
        return entropie;
    }
}
