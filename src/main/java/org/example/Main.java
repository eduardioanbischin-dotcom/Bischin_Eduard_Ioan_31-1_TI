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

        int totalDocumente = documentswords.size(); // |D|

        //  |D_a|
        Map<Integer, Integer> docFreq = new HashMap<>();
        for (Map<Integer, Integer> cuvinteDoc : documentswords.values()) {
            for (int wordId : cuvinteDoc.keySet()) {
                docFreq.put(wordId, docFreq.getOrDefault(wordId, 0) + 1);
            }
        }

        //   IDF(a) = log10(|D| / |D_a|)
        Map<Integer, Double> idfMap = new HashMap<>();
        for (Map.Entry<Integer, Integer> entry : docFreq.entrySet()) {
            int wordId = entry.getKey();
            int da = entry.getValue();
            double idf = Math.log10((double) totalDocumente / da);
            idfMap.put(wordId, idf);
        }

        //  TF_nominal(d, a) * IDF(a)
        Map<Integer, Map<Integer, Double>> tfidfDocuments = new HashMap<>();

        for (Map.Entry<Integer, Map<Integer, Integer>> docEntry : documentswords.entrySet()) {
            int docId = docEntry.getKey();
            Map<Integer, Integer> cuvinteDoc = docEntry.getValue();

            int maxFreq = 0;
            for (int freq : cuvinteDoc.values()) {
                if (freq > maxFreq) {
                    maxFreq = freq;
                }
            }

            Map<Integer, Double> vectorNormalizat = new HashMap<>();
            if (maxFreq > 0) {
                for (Map.Entry<Integer, Integer> cuv : cuvinteDoc.entrySet()) {
                    int wordId = cuv.getKey();
                    int freq = cuv.getValue();

                    double tfNominal = (double) freq / maxFreq;
                    double tfidf = tfNominal * idfMap.getOrDefault(wordId, 0.0);
                    vectorNormalizat.put(wordId, tfidf);
                }
            }
            tfidfDocuments.put(docId, vectorNormalizat);
        }

        Path caleInterogari = Path.of("src/Interogari de test pentru setul cu 7083 documente.txt");
        if (!Files.exists(caleInterogari)) {
            caleInterogari = Path.of("Interogari de test pentru setul cu 7083 documente.txt");
        }

        if (Files.exists(caleInterogari)) {
            List<String> interogari = Files.readAllLines(caleInterogari);

            try (FileWriter rezultatInterogariWriter = new FileWriter("rezultate_interogari.txt")) {
                int nrInterogare = 1;

                for (String interogare : interogari) {
                    if (interogare.trim().isEmpty()) {
                        continue;
                    }


                    Map<Integer, Integer> queryRawFreq = preproceseazaInterogare(interogare, stopwords, stemmer, dictionarGlobal);
                    Map<Integer, Double> queryVector = new HashMap<>();

                    int maxFreq = 0;
                    for (int freq : queryRawFreq.values()) {
                        if (freq > maxFreq) {
                            maxFreq = freq;
                        }
                    }

                    if (maxFreq > 0) {
                        for (Map.Entry<Integer, Integer> cuv : queryRawFreq.entrySet()) {
                            int wordId = cuv.getKey();
                            int freq = cuv.getValue();
                            double tfNominal = (double) freq / maxFreq;
                            double tfidf = tfNominal * idfMap.getOrDefault(wordId, 0.0);
                            queryVector.put(wordId, tfidf);
                        }
                    }


                    List<Map.Entry<Integer,Double>> rezultate = new ArrayList<>();
                    for (Map.Entry<Integer, Map<Integer, Double>> docEntry : tfidfDocuments.entrySet()) {
                        int docId = docEntry.getKey();
                        double distanta = calculDistantaEuclidiana(docEntry.getValue(), queryVector);
                        rezultate.add(new AbstractMap.SimpleEntry<>(docId, distanta));
                    }

                    rezultate.sort(Map.Entry.comparingByValue());

                    String header = "\n=== Interogarea " + nrInterogare + ": \"" + interogare.trim() + "\" ===\n";
                    System.out.print(header);
                    rezultatInterogariWriter.write(header);

                    int limita = Math.min(5, rezultate.size());
                    for (int k = 0; k < limita; k++) {
                        Map.Entry<Integer, Double> rez = rezultate.get(k);
                        String linieRez = String.format("  %d. %dNEWS.XML -> Distanță Euclidiană: %.4f (Clase: %s)%n",
                                (k + 1), rez.getKey(), rez.getValue(), docClasses.get(rez.getKey()));
                        System.out.print(linieRez);
                        rezultatInterogariWriter.write(linieRez);
                    }

                    nrInterogare++;
                }
            }
            System.out.println("\nRezultatele interogărilor au fost salvate și în 'rezultate_interogari.txt'.");
        } else {
            System.out.println("Nu s-a găsit fișierul cu interogări la calea: " + caleInterogari.toAbsolutePath());
        }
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

    private static Map<Integer, Integer> preproceseazaInterogare(String text, Set<String> stopwords, PorterStemmer stemmer, Map<String, Integer> dictionarGlobal) {
        Map<Integer, Integer> queryWords = new HashMap<>();
        String continut = text.toLowerCase().replaceAll("\\p{Punct}+", " ").replaceAll("\\p{javaDigit}+", " ");
        String[] cuvinte = continut.split("\\s+");

        for (String cuvant : cuvinte) {
            if (!cuvant.isEmpty() && !stopwords.contains(cuvant) && cuvant.length() > 2) {
                String cuvantStem = stemmer.stemWord(cuvant);
                if (cuvantStem.length() > 2 && dictionarGlobal.containsKey(cuvantStem)) {
                    int wordId = dictionarGlobal.get(cuvantStem);
                    queryWords.put(wordId, queryWords.getOrDefault(wordId, 0) + 1);
                }
            }
        }
        return queryWords;
    }

    private static double calculDistantaEuclidiana(Map<Integer, Double> vecDoc, Map<Integer, Double> vecQuery) {
        double sumaPatrate = 0.0;

        for (Map.Entry<Integer, Double> entry : vecDoc.entrySet()) {
            int wordId = entry.getKey();
            double valDoc = entry.getValue();
            double valQuery = vecQuery.getOrDefault(wordId, 0.0);
            sumaPatrate += Math.pow(valDoc - valQuery, 2);
        }

        for (Map.Entry<Integer, Double> entry : vecQuery.entrySet()) {
            int wordId = entry.getKey();
            if (!vecDoc.containsKey(wordId)) {
                double valQuery = entry.getValue();
                sumaPatrate += Math.pow(valQuery, 2);
            }
        }

        return Math.sqrt(sumaPatrate);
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