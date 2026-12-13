package ru.kurs.starwars;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class Main {
    private static final Logger logger = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        logger.info("Запуск приложения");
        try {
            QueryDictionary dictionary = new QueryDictionary();
            SwapiClient client = new SwapiClient();
            ConsoleApplication application = new ConsoleApplication(dictionary, client);
            application.run();
            logger.info("Завершение работы");
        } catch (IOException | NumberFormatException e) {
            logger.error("Не удалось загрузить словарь: {}", e.getMessage());
            System.exit(1);
        }
    }
}
