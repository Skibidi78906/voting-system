package com.example.voting.model;

import java.util.List;
import java.util.Objects;

public class Protokol {

    private final String imyaMetoda;
    private final List<TurResult> tury;
    private final Kandidat pobeditel;

    public Protokol(String imyaMetoda, List<TurResult> tury, Kandidat pobeditel) {
        this.imyaMetoda = imyaMetoda;
        this.tury = List.copyOf(tury);
        this.pobeditel = pobeditel;
    }

    public String getImyaMetoda() {
        return imyaMetoda;
    }

    public List<TurResult> getTury() {
        return tury;
    }

    public Kandidat getPobeditel() {
        return pobeditel;
    }

    public boolean imyetPobeditelya() {
        return pobeditel != null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Protokol other)) {
            return false;
        }
        return imyaMetoda.equals(other.imyaMetoda)
                && tury.equals(other.tury)
                && Objects.equals(pobeditel, other.pobeditel);
    }

    @Override
    public int hashCode() {
        return Objects.hash(imyaMetoda, tury, pobeditel);
    }

    @Override
    public String toString() {
        return imyaMetoda + ": pobeditel " + (pobeditel != null ? pobeditel.getImya() : "ne opredelen")
                + ", turov " + tury.size();
    }
}
