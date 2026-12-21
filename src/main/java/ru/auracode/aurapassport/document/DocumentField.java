package ru.auracode.aurapassport.document;

import java.util.List;

public class DocumentField {
    private final String icon;
    private final String title;
    private final String value;
    private final List<String> lore;

    public DocumentField(String icon, String title, String value, List<String> lore) {
        this.icon = icon;
        this.title = title;
        this.value = value;
        this.lore = lore;
    }

    public String getIcon() {
        return this.icon;
    }

    public String getTitle() {
        return this.title;
    }

    public String getValue() {
        return this.value;
    }

    public List<String> getLore() {
        return this.lore;
    }
}
