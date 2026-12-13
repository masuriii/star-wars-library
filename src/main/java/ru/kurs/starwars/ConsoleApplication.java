package ru.kurs.starwars;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.kurs.starwars.dto.FilmDto;
import ru.kurs.starwars.dto.PersonDto;
import ru.kurs.starwars.dto.PlanetDto;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

public class ConsoleApplication {
    private static final Logger logger = LogManager.getLogger(ConsoleApplication.class);
    private final QueryDictionary dictionary;
    private final SwapiClient client;

    public ConsoleApplication(QueryDictionary dictionary, SwapiClient client) {
        this.dictionary = dictionary;
        this.client = client;
    }

    public void run() {
        System.out.println("Справочник по Звёздным Войнам");
        printHelp();
        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            while (true) {
                System.out.print("\nВведите запрос: ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String input = scanner.nextLine().trim();
                if (input.equalsIgnoreCase("выход") || input.equalsIgnoreCase("exit")) {
                    break;
                }
                processInput(input);
            }
        }
        System.out.println("Работа завершена.");
    }

    private void printHelp() {
        System.out.println("Введите название персонажа или планеты на русском или английском");
        System.out.println("Например: йода, Dagobah, скайуокер");
        System.out.println("Можно ввести несколько названий через запятую.");
        System.out.println("Команды: словарь (dictionary), помощь (help), выход (exit).");
        System.out.println("Для получения данных нужен интернет. Данные API выводятся на английском.");
    }

    private void processInput(String input) {
        if (input.isBlank()) {
            System.out.println("Запрос пуст. Введите название или команду «словарь».");
        } else if (input.equalsIgnoreCase("словарь") || input.equalsIgnoreCase("dictionary")) {
            dictionary.printAll();
        } else if (input.equalsIgnoreCase("помощь") || input.equalsIgnoreCase("help")) {
            printHelp();
        } else {
            for (String query : input.split(",", -1)) {
                showEntry(query.trim());
            }
        }
    }

    private void showEntry(String query) {
        DictionaryEntry entry = dictionary.find(query);
        if (entry == null) {
            logger.warn("Неизвестный запрос: {}", query);
            System.out.println("В словаре нет запроса «" + query + "». Команда «словарь» покажет названия.");
            return;
        }
        System.out.println("\nЗагрузка: " + query + "...");
        try {
            if (entry.getType().equals("people")) {
                printPerson(client.getPerson(entry.getId()));
            } else {
                printPlanet(client.getPlanet(entry.getId()));
            }
            logger.info("Запрос выполнен: {}", query);
        } catch (IOException e) {
            logger.error("Не удалось получить «{}»: {}", query, e.getMessage());
            System.out.println("Ошибка запроса «" + query + "»: " + e.getMessage());
            System.out.println("Можно повторить запрос или выбрать другую тему.");
        }
    }

    private void printPerson(PersonDto person) throws IOException {
        System.out.println("Персонаж: " + value(person.getName()));
        System.out.println("Рост, см: " + value(person.getHeight()));
        System.out.println("Масса, кг: " + value(person.getMass()));
        System.out.println("Год рождения: " + value(person.getBirthYear()));
        System.out.println("Пол: " + value(person.getGender()));
        printFilms(person.getFilms());
    }

    private void printPlanet(PlanetDto planet) throws IOException {
        System.out.println("Планета: " + value(planet.getName()));
        System.out.println("Диаметр, км: " + value(planet.getDiameter()));
        System.out.println("Климат: " + value(planet.getClimate()));
        System.out.println("Ландшафт: " + value(planet.getTerrain()));
        System.out.println("Население: " + value(planet.getPopulation()));
        System.out.println("Период вращения, часов: " + value(planet.getRotationPeriod()));
        printFilms(planet.getFilms());
    }

    private void printFilms(List<String> filmUrls) throws IOException {
        if (filmUrls == null || filmUrls.isEmpty()) {
            System.out.println("Фильмы: нет данных");
            return;
        }
        System.out.println("Фильмы (" + filmUrls.size() + "):");
        for (String url : filmUrls) {
            FilmDto film = client.getFilm(url);
            System.out.println("  Эпизод " + film.getEpisodeId() + ": " + value(film.getTitle())
                    + ", дата выхода: " + value(film.getReleaseDate())
                    + ", режиссёр: " + value(film.getDirector()));
        }
    }

    private String value(String text) {
        if (text == null || text.isBlank() || text.equalsIgnoreCase("unknown")
                || text.equalsIgnoreCase("n/a")) {
            return "нет данных";
        }
        return text;
    }
}
