package ru.kurs.starwars;

public class DictionaryEntry {
    private final String type;
    private final int id;
    private final String[] aliases;

    public DictionaryEntry(String type, int id, String[] aliases) {
        this.type = type;
        this.id = id;
        this.aliases = aliases;
    }

    public String getType() {
        return type;
    }

    public int getId() {
        return id;
    }

    public String[] getAliases() {
        return aliases;
    }
}
