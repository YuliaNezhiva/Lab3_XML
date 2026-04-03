import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.util.*;

// Клас для зберігання інформації про ім'я
class BabyName {
    String name, gender;
    int count, rank;

    public BabyName(String name, String gender, int count, int rank) {
        this.name = name;
        this.gender = gender;
        this.count = count;
        this.rank = rank;
    }

    @Override
    public String toString() {
        return "Name: " + name + ", Rank: " + rank + ", Count: " + count + ", Gender: " + gender;
    }
}

public class Task0_Parser {
    public static void main(String[] args) {
        try {
            // 1. SAX ПАРСЕР: Читання оригінального файлу та фільтрація [cite: 36-41]
            SAXParserFactory factory = SAXParserFactory.newInstance();
            SAXParser saxParser = factory.newSAXParser();

            String targetEthnicity = "HISPANIC";
            BabyHandler handler = new BabyHandler(targetEthnicity);

            System.out.println("--- 1. Починаємо SAX-аналіз оригінального файлу ---");
            saxParser.parse(new File("Popular_Baby_Names_NY.xml"), handler);

            List<BabyName> names = handler.getBabyNames();
            names.sort(Comparator.comparingInt(n -> n.rank)); // Сортування [cite: 41]

            // 2. DOM ПАРСЕР: Збереження відфільтрованих даних у новий файл [cite: 42-43]
            String outputFileName = "filtered_names.xml";
            saveToXML(names, outputFileName);

            // 3. DOM ПАРСЕР: Читання нового файлу та вивід на екран
            System.out.println("\n--- 2. Читання створеного файлу " + outputFileName + " через DOM ---");
            readFromXML(outputFileName);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Метод для збереження даних через DOM [cite: 1224-1231]
    private static void saveToXML(List<BabyName> names, String filename) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document doc = db.newDocument();

        Element root = doc.createElement("PopularNames");
        doc.appendChild(root);

        for (BabyName b : names) {
            Element item = doc.createElement("Baby");
            item.setAttribute("name", b.name);
            item.setAttribute("gender", b.gender);

            Element count = doc.createElement("count");
            count.setTextContent(String.valueOf(b.count));
            item.appendChild(count);

            Element rank = doc.createElement("rank");
            rank.setTextContent(String.valueOf(b.rank));
            item.appendChild(rank);

            root.appendChild(item);
        }

        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer t = tf.newTransformer();
        t.setOutputProperty(OutputKeys.INDENT, "yes");
        t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

        t.transform(new DOMSource(doc), new StreamResult(new File(filename)));
        System.out.println("Результат успішно збережено!");
    }

    // Метод для читання даних через DOM [cite: 900-913]
    private static void readFromXML(String filename) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document doc = db.parse(new File(filename)); // Парсимо файл [cite: 901]

        doc.getDocumentElement().normalize();
        NodeList nodeList = doc.getElementsByTagName("Baby"); // Отримуємо всі вузли "Baby" [cite: 944]

        for (int i = 0; i < nodeList.getLength(); i++) {
            Node node = nodeList.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;
                System.out.println("Знайдено в XML:");
                System.out.println(" - Ім'я: " + element.getAttribute("name"));
                System.out.println(" - Стать: " + element.getAttribute("gender"));
                System.out.println(" - Кількість: " + element.getElementsByTagName("count").item(0).getTextContent());
                System.out.println(" - Рейтинг: " + element.getElementsByTagName("rank").item(0).getTextContent());
                System.out.println("---------------------------");
            }
        }
    }

    // SAX обробник [cite: 683-690]
    private static class BabyHandler extends DefaultHandler {
        private String targetEth;
        private List<BabyName> babyNames = new ArrayList<>();
        private String currentElement = "", tempName, tempGender, tempEth;
        private int tempCount, tempRank;

        public BabyHandler(String targetEth) { this.targetEth = targetEth; }
        public List<BabyName> getBabyNames() { return babyNames; }

        @Override
        public void startElement(String uri, String lName, String qName, Attributes atts) {
            currentElement = qName;
        }

        @Override
        public void characters(char[] ch, int start, int length) {
            String text = new String(ch, start, length).trim();
            if (text.isEmpty()) return;
            switch (currentElement) {
                case "nm": tempName = text; break;
                case "gndr": tempGender = text; break;
                case "ethcty": tempEth = text; break;
                case "cnt": tempCount = Integer.parseInt(text); break;
                case "rnk": tempRank = Integer.parseInt(text); break;
            }
        }

        @Override
        public void endElement(String uri, String lName, String qName) {
            if (qName.equals("row")) {
                if (tempEth != null && tempEth.equalsIgnoreCase(targetEth)) {
                    babyNames.add(new BabyName(tempName, tempGender, tempCount, tempRank));
                }
                tempEth = null;
            }
            currentElement = "";
        }
    }
}