import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.io.File;
import java.util.HashSet;
import java.util.Set;

public class Task0_Parser {
    public static void main(String[] args) {
        try {
            // Створюємо фабрику та SAX парсер без валідації
            SAXParserFactory factory = SAXParserFactory.newInstance();
            factory.setValidating(false); // Без валідації, як у завданні
            SAXParser saxParser = factory.newSAXParser();

            // Наш обробник подій
            TagsHandler handler = new TagsHandler();

            System.out.println("--- Починаємо читання XML ---");
            saxParser.parse(new File("Popular_Baby_Names_NY.xml"), handler);

            // Виводимо знайдені унікальні теги
            System.out.println("\n--- Знайдені унікальні теги ---");
            for (String tag : handler.getUniqueTags()) {
                System.out.println("<" + tag + ">");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Внутрішній клас-обробник для SAX
    private static class TagsHandler extends DefaultHandler {
        private final Set<String> uniqueTags = new HashSet<>();
        private int elementsPrinted = 0;
        private final int MAX_ELEMENTS_TO_PRINT = 10; // Виводимо лише частину для аналізу

        public Set<String> getUniqueTags() {
            return uniqueTags;
        }

        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
            // Додаємо ім'я тегу до множини (Set гарантує унікальність)
            uniqueTags.add(qName);

            // Виводимо частину документу на екран
            if (elementsPrinted < MAX_ELEMENTS_TO_PRINT) {
                System.out.println("Знайдено відкриваючий тег: <" + qName + ">");
                elementsPrinted++;
            }
        }

        @Override
        public void characters(char[] ch, int start, int length) throws SAXException {
            String str = new String(ch, start, length).trim();
            if (!str.isEmpty() && elementsPrinted < MAX_ELEMENTS_TO_PRINT) {
                System.out.println("   Текст: " + str);
            }
        }
    }
}
