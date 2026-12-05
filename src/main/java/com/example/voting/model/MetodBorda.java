package com.example.voting.model;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MetodBorda implements Metod {

    @Override
    public String getImya() {
        return "Metod Borda";
    }

    @Override
    public Protokol podschit(Okrug okrug) {
        int chisloKandidatov = okrug.getKandidaty().size();
        Map<Kandidat, Integer> ochki = new LinkedHashMap<>();
        for (Kandidat kandidat : okrug.getKandidaty()) {
            ochki.put(kandidat, 0);
        }

        for (Bulleten bulleten : okrug.getBulleteny()) {
            List<Kandidat> predpochteniya = bulleten.getPredpochteniya();
            for (int rang = 0; rang < predpochteniya.size(); rang++) {
                int ochkiRango = chisloKandidatov - 1 - rang;
                ochki.merge(predpochteniya.get(rang), ochkiRango, Integer::sum);
            }
        }

        int maks = ochki.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        Kandidat pobeditel = ochki.entrySet().stream()
                .filter(entry -> entry.getValue() == maks)
                .map(Map.Entry::getKey)
                .sorted(Comparator.comparing(Kandidat::getImya))
                .findFirst()
                .orElseThrow();

        String opisanie = "Ochki po rangam: luchshiy rezul'tat u " + pobeditel.getImya()
                + " (" + maks + " ochkov)";

        Set<Kandidat> prodolzhayushie = new LinkedHashSet<>(okrug.getKandidaty());
        TurResult tur = new TurResult(1, ochki, Set.of(), prodolzhayushie, pobeditel, opisanie);
        return new Protokol(getImya(), List.of(tur), pobeditel);
    }
}
