package com.example.voting.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SravnitelnayaTablica {

    private final Map<String, Protokol> rezultaty;

    public SravnitelnayaTablica(Map<String, Protokol> rezultaty) {
        this.rezultaty = Collections.unmodifiableMap(new LinkedHashMap<>(rezultaty));
    }

    public Map<String, Protokol> getRezultaty() {
        return rezultaty;
    }

    public Protokol getProtokol(String imyaMetoda) {
        return rezultaty.get(imyaMetoda);
    }

    public long chisloRazlichnyhPobediteley() {
        return rezultaty.values().stream()
                .map(Protokol::getPobeditel)
                .distinct()
                .count();
    }

    public List<String> opis() {
        return rezultaty.entrySet().stream()
                .map(entry -> entry.getKey() + " | "
                        + (entry.getValue().getPobeditel() != null
                                ? entry.getValue().getPobeditel().getImya()
                                : "—")
                        + " | turov: " + entry.getValue().getTury().size())
                .toList();
    }

    @Override
    public String toString() {
        return String.join("\n", opis());
    }
}
