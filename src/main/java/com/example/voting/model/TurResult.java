package com.example.voting.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class TurResult {

    private final int numerTura;
    private final Map<Kandidat, Integer> ochki;
    private final Set<Kandidat> isklyuchyony;
    private final Set<Kandidat> prodolzhayushie;
    private final Kandidat pobeditel;
    private final String opisanie;

    public TurResult(int numerTura,
                     Map<Kandidat, Integer> ochki,
                     Set<Kandidat> isklyuchyony,
                     Set<Kandidat> prodolzhayushie,
                     Kandidat pobeditel,
                     String opisanie) {
        Map<Kandidat, Integer> kopiyaOchkov = new LinkedHashMap<>();
        for (Map.Entry<Kandidat, Integer> entry : ochki.entrySet()) {
            kopiyaOchkov.put(entry.getKey(), entry.getValue());
        }
        this.numerTura = numerTura;
        this.ochki = Collections.unmodifiableMap(kopiyaOchkov);
        this.isklyuchyony = Set.copyOf(isklyuchyony);
        this.prodolzhayushie = Set.copyOf(prodolzhayushie);
        this.pobeditel = pobeditel;
        this.opisanie = opisanie;
    }

    public int getNumerTura() {
        return numerTura;
    }

    public Map<Kandidat, Integer> getOchki() {
        return ochki;
    }

    public Set<Kandidat> getIsklyuchyony() {
        return isklyuchyony;
    }

    public Set<Kandidat> getProdolzhayushie() {
        return prodolzhayushie;
    }

    public Kandidat getPobeditel() {
        return pobeditel;
    }

    public String getOpisanie() {
        return opisanie;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TurResult other)) {
            return false;
        }
        return numerTura == other.numerTura
                && ochki.equals(other.ochki)
                && isklyuchyony.equals(other.isklyuchyony)
                && prodolzhayushie.equals(other.prodolzhayushie)
                && Objects.equals(pobeditel, other.pobeditel)
                && opisanie.equals(other.opisanie);
    }

    @Override
    public int hashCode() {
        return Objects.hash(numerTura, ochki, isklyuchyony, prodolzhayushie, pobeditel, opisanie);
    }

    @Override
    public String toString() {
        return "Tur " + numerTura + ": " + opisanie;
    }
}
