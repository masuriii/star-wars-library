package ru.kurs.starwars;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class QueryDictionary {
    private final List<DictionaryEntry> entries = new ArrayList<>();

    public QueryDictionary() throws IOException {
        InputStream input = QueryDictionary.class.getResourceAsStream("/dictionary.csv");
        if (input == null) {
            throw new IOException("Файл dictionary.csv не найден внутри приложения.");
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    addEntry(line);
                }
            }
        }
        if (entries.size() < 15 || entries.size() > 50) {
            throw new IOException("В словаре должно быть от 15 до 50 тем.");
        }
    }

    private void addEntry(String line) throws IOException {
        String[] parts = line.split(";", -1);
        if (parts.length != 3) {
            throw new IOException("Неверная строка словаря: " + line);
        }
        String type = parts[0].trim();
        if ((!type.equals("people") && !type.equals("planets"))
                || parts[2].isBlank()) {
            throw new IOException("Неверные данные словаря: " + line);
        }
        int id = Integer.parseInt(parts[1].trim());
        if (id <= 0) {
            throw new IOException("ID должен быть положительным: " + line);
        }
        String[] aliases = parts[2].split(",");
        entries.add(new DictionaryEntry(type, id, aliases));
    }

    public DictionaryEntry find(String query) {
        String normalizedQuery = normalize(query);
        for (DictionaryEntry entry : entries) {
            for (String alias : entry.getAliases()) {
                if (!alias.isBlank() && normalize(alias).equals(normalizedQuery)) {
                    return entry;
                }
            }
        }
        return null;
    }

    public void printAll() {
        System.out.println("\nДоступные темы и алиасы:");
        for (DictionaryEntry entry : entries) {
            String category = entry.getType().equals("people") ? "Персонаж" : "Планета";
            System.out.println(category + ": " + String.join(", ", entry.getAliases()));
        }
        System.out.println("Всего тем: " + entries.size());
    }

    private String normalize(String text) {
        return text.trim().toLowerCase(Locale.ROOT).replace('ё', 'е').replaceAll("\\s+", " ");
    }
}
