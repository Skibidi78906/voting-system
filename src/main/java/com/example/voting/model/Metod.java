package com.example.voting.model;

import java.util.LinkedHashMap;
import java.util.Map;

public interface Metod {

    String getImya();

    Protokol podschit(Okrug okrug);

    static Map<Kandidat, Integer> podschitPervyhPredpochteniy(Okrug okrug) {
        Map<Kandidat, Integer> ochki = new LinkedHashMap<>();
        for (Kandidat kandidat : okrug.getKandidaty()) {
            ochki.put(kandidat, 0);
        }
        okrug.getBulleteny().stream()
                .map(bulleten -> bulleten.getPredpochteniya().get(0))
                .forEach(pervyj -> ochki.merge(pervyj, 1, Integer::sum));
        return ochki;
    }
}
