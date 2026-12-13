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
        Map<String, Integer> dictionarGlobal = new HashMap<>(); // vector dens
        Map<Integer, Map<Integer, Integer>> documentswords = new HashMap<>(); // matrice rară
        Map<Integer, List<String>> docClasses = new HashMap<>(); // vector etichete
        Map<String, Integer> globalClassCounts = new HashMap<>();

        PorterStemmer stemmer = new PorterStemmer();
        int idCurent = 0;

        try {
            Path stop = Path.of("src/stopwords.txt");
            List<String> lines = Files.readAllLines(stop);
            for (String line : lines) {
                stopwords.add(line.trim().toLowerCase());
            }
        } catch (IOException e) {
            System.out.println("Eroare la citirea stopwords.");
        }

        // --- PROCESARE TESTING (2504 - 2848) ---
        for (int i = 2504; i <= 2848; i++) {
            String path = "src/Testing/" + i + "NEWS.XML";
            File xmlfile = new File(path);

            if (!xmlfile.exists()) {
                continue;
            }
            HashMap<Integer, Integer> words = new HashMap<>();
            try {
                Document doc = builder.parse(xmlfile);
                List<String> claseDocument = extrageClasa(doc);

                docClasses.put(i, claseDocument);
                for (String clasa : claseDocument) {
                    globalClassCounts.put(clasa, globalClassCounts.getOrDefault(clasa, 0) + 1);
                }

                try (FileWriter myWriter = new FileWriter(i + ".txt")) {
                    proceseazaTag(doc, "title", stopwords, stemmer, dictionarGlobal, words, myWriter, idCurent);
                    idCurent = dictionarGlobal.size();
                    myWriter.write("\n");

                    proceseazaTag(doc, "text", stopwords, stemmer, dictionarGlobal, words, myWriter, idCurent);
                    idCurent = dictionarGlobal.size();
                    documentswords.put(i, words);

                    myWriter.write("\nDictionar Global\n");
                    for (Map.Entry<String, Integer> pereche : dictionarGlobal.entrySet()) {
                        myWriter.write(pereche.getKey() + " : " + pereche.getValue() + "\n");
                    }

                    myWriter.write("\nFrecventa in acest text\n");
                    for (Map.Entry<Integer, Integer> pereche : words.entrySet()) {
                        myWriter.write(pereche.getKey() + " : " + pereche.getValue() + "\n");
                    }
                }
            } catch (Exception e) {
                System.out.println("Eroare la fișierul: " + xmlfile.getName());
                e.printStackTrace();
            }
        }

        // --- PROCESARE TRAINING (2917 - 5697) ---
        for (int i = 2917; i <= 5697; i++) {
            String path = "src/Training/" + i + "NEWS.XML";
            File xmlfile = new File(path);

            if (!xmlfile.exists()) {
                continue;
            }
            HashMap<Integer, Integer> words = new HashMap<>();
            try {
                Document doc = builder.parse(xmlfile);
                // MODIFICAT 1: List<String> și for-each pentru clase, la fel ca la Testing
                List<String> claseDocument = extrageClasa(doc);

                docClasses.put(i, claseDocument);
                for (String clasa : claseDocument) {
                    globalClassCounts.put(clasa, globalClassCounts.getOrDefault(clasa, 0) + 1);
                }

                try (FileWriter myWriter = new FileWriter(i + ".txt")) {
                    proceseazaTag(doc, "title", stopwords, stemmer, dictionarGlobal, words, myWriter, idCurent);
                    idCurent = dictionarGlobal.size();
                    myWriter.write("\n");

                    proceseazaTag(doc, "text", stopwords, stemmer, dictionarGlobal, words, myWriter, idCurent);
                    idCurent = dictionarGlobal.size();
                    documentswords.put(i, words);

                    myWriter.write("\nDictionar Global\n");
                    for (Map.Entry<String, Integer> pereche : dictionarGlobal.entrySet()) {
                        myWriter.write(pereche.getKey() + " : " + pereche.getValue() + "\n");
                    }

                    myWriter.write("\nFrecventa in acest text\n");
                    for (Map.Entry<Integer, Integer> pereche : words.entrySet()) {
                        myWriter.write(pereche.getKey() + " : " + pereche.getValue() + "\n");
                    }
                }
            } catch (Exception e) {
                System.out.println("Eroare la fișierul: " + xmlfile.getName());
                e.printStackTrace();
            }
        }

        int totalEticheteGlobal = 0;
        for (int count : globalClassCounts.values()) {
            totalEticheteGlobal += count;
        }

        double entropieS = calculEntropie(globalClassCounts, totalEticheteGlobal);
        Map<Integer, Double> informationGains = new HashMap<>();

        for (Map.Entry<String, Integer> entry : dictionarGlobal.entrySet()) {
            int wordId = entry.getValue();

            int eticheteCuCuvant = 0;
            int eticheteFaraCuvant = 0;
            Map<String, Integer> clasaCuCuvant = new HashMap<>();
            Map<String, Integer> clasaFaraCuvant = new HashMap<>();

            for (Map.Entry<Integer, Map<Integer, Integer>> docEntry : documentswords.entrySet()) {
                int docId = docEntry.getKey();
                List<String> claseDoc = docClasses.get(docId);

                if (docEntry.getValue().containsKey(wordId)) {
                    for (String clasa : claseDoc) {
                        eticheteCuCuvant++;
                        clasaCuCuvant.put(clasa, clasaCuCuvant.getOrDefault(clasa, 0) + 1);
                    }
                } else {
                    for (String clasa : claseDoc) {
                        eticheteFaraCuvant++;
                        clasaFaraCuvant.put(clasa, clasaFaraCuvant.getOrDefault(clasa, 0) + 1);
                    }
                }
            }

            double entropieCu = calculEntropie(clasaCuCuvant, eticheteCuCuvant);
            double entropieFara = calculEntropie(clasaFaraCuvant, eticheteFaraCuvant);
            double ig = entropieS - ((double) eticheteCuCuvant / totalEticheteGlobal) * entropieCu
                    - ((double) eticheteFaraCuvant / totalEticheteGlobal) * entropieFara;

            informationGains.put(wordId, ig);
        }

        double PRAG_IG = 0.34;
        Map<Integer, Integer> mappingNoiId = new HashMap<>();
        List<Map.Entry<String,Integer>> atributeSelectate = new ArrayList<>();

        int idNou = 0;
        for (Map.Entry<String, Integer> entry : dictionarGlobal.entrySet()) {
            int vechiulId = entry.getValue();
            if (informationGains.get(vechiulId) >= PRAG_IG ) {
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
                    linie.append("#").append(String.join(",", docClasses.get(docId))).append("\n");

                    if (docId <= 2848) {
                        testWriter.write(linie.toString());
                    } else {
                        trainWriter.write(linie.toString());
                    }
                }
            }

            System.out.println("Fișierele Train și Test au fost generate cu succes! Au rămas " + mappingNoiId.size() + " atribute din " + dictionarGlobal.size());
        }

        try (FileWriter myWriter = new FileWriter("documents words.txt")) {
            for (Integer doc : documentswords.keySet()) {
                myWriter.write(doc + "=" + documentswords.get(doc) + "\n");
            }
        }
        System.out.println("Entropie S: " + entropieS);
    }

    private static void proceseazaTag(Document doc, String tagName, Set<String> stopwords, PorterStemmer stemmer, Map<String, Integer> dictionarGlobal, HashMap<Integer, Integer> words, FileWriter myWriter, int idStart) throws IOException {
        int idCurent = idStart;
        NodeList nodes = doc.getElementsByTagName(tagName);
        for (int r = 0; r < nodes.getLength(); r++) {
            Node node = nodes.item(r);
            String continut = node.getTextContent().toLowerCase().replaceAll("\\p{Punct}+", " ").replaceAll("\\p{javaDigit}+", " ");
            String[] cuvinte = continut.split("\\s+");
            for (String cuvant : cuvinte) {
                if (!cuvant.isEmpty() && !stopwords.contains(cuvant) && cuvant.length() > 2) {
                    String cuvantStem = stemmer.stemWord(cuvant);

                    if (cuvantStem.length() > 2) {
                        if (!dictionarGlobal.containsKey(cuvantStem)) {
                            dictionarGlobal.put(cuvantStem, idCurent);
                            idCurent++;
                        }
                        int wordId = dictionarGlobal.get(cuvantStem);
                        words.put(wordId, words.getOrDefault(wordId, 0) + 1);
                        myWriter.write(cuvantStem + " ");
                    }
                }
            }
        }
    }

    private static List<String> extrageClasa(Document doc) {
        List<String> clase = new ArrayList<>();
        NodeList codesList = doc.getElementsByTagName("codes");
        for (int c = 0; c < codesList.getLength(); c++) {
            Node codesNode = codesList.item(c);
            if (codesNode.getNodeType() == Node.ELEMENT_NODE) {
                org.w3c.dom.Element codesElement = (org.w3c.dom.Element) codesNode;
                if (codesElement.getAttribute("class").equals("bip:topics:1.0")) {
                    NodeList codeTags = codesElement.getElementsByTagName("code");
                    for (int j = 0; j < codeTags.getLength(); j++) {
                        org.w3c.dom.Element codeElement = (org.w3c.dom.Element) codeTags.item(j);
                        clase.add(codeElement.getAttribute("code"));
                    }
                    break;
                }
            }
        }
        if (clase.isEmpty()) {
            clase.add("necunoscut");
        }
        return clase;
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