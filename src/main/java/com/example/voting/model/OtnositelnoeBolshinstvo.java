package com.example.voting.model;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class OtnositelnoeBolshinstvo implements Metod {

    @Override
    public String getImya() {
        return "Otnositel'noe bol'shinstvo";
    }

    @Override
    public Protokol podschit(Okrug okrug) {
        Map<Kandidat, Integer> ochki = Metod.podschitPervyhPredpochteniy(okrug);

        int maks = ochki.values().stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0);

        List<Kandidat> lidery = ochki.entrySet().stream()
                .filter(entry -> entry.getValue() == maks)
                .map(Map.Entry::getKey)
                .sorted(Comparator.comparing(Kandidat::getImya))
                .toList();

        Kandidat pobeditel = lidery.get(0);
        String opisanie = lidery.size() > 1
                ? "Nich'ya mezhdu " + lidery + ", razreshena po alfabetu"
                : "Lider po pervoy podderzhke: " + pobeditel.getImya() + " (" + maks + " golosov)";

        Set<Kandidat> prodolzhayushie = new LinkedHashSet<>(okrug.getKandidaty());
        TurResult tur = new TurResult(1, ochki, Set.of(), prodolzhayushie, pobeditel, opisanie);
        return new Protokol(getImya(), List.of(tur), pobeditel);
    }
}
