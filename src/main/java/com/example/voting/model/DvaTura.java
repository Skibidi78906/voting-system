package com.example.voting.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DvaTura implements Metod {

    @Override
    public String getImya() {
        return "Dva tura";
    }

    @Override
    public Protokol podschit(Okrug okrug) {
        Map<Kandidat, Integer> ochkiPervogoTura = Metod.podschitPervyhPredpochteniy(okrug);
        int vsego = okrug.getChisloBulletenov();
        int bolshinstvo = vsego / 2 + 1;

        List<Map.Entry<Kandidat, Integer>> raspredelienie = ochkiPervogoTura.entrySet().stream()
                .sorted(Comparator.<Map.Entry<Kandidat, Integer>>comparingInt(Map.Entry::getValue)
                        .reversed()
                        .thenComparing(entry -> entry.getKey().getImya()))
                .toList();

        Kandidat pervyjLider = raspredelienie.get(0).getKey();
        if (raspredelienie.size() == 1) {
            String opisanie = "Pervyy tur: edinstvennyi kandidat "
                    + pervyjLider.getImya() + " nabral " + ochkiPervogoTura.get(pervyjLider) + " golosov";
            TurResult tur = new TurResult(1, ochkiPervogoTura, Set.of(),
                    new LinkedHashSet<>(okrug.getKandidaty()), pervyjLider, opisanie);
            return new Protokol(getImya(), List.of(tur), pervyjLider);
        }
        Kandidat vtorojLider = raspredelienie.get(1).getKey();

        List<TurResult> tury = new ArrayList<>();
        Set<Kandidat> prodolzhayushie = new LinkedHashSet<>(okrug.getKandidaty());

        if (ochkiPervogoTura.get(pervyjLider) >= bolshinstvo) {
            String opisanie = "Pervyy tur:strogoe bol'shinstvo u "
                    + pervyjLider.getImya() + " (" + ochkiPervogoTura.get(pervyjLider) + " iz " + vsego + " golosov)";
            tury.add(new TurResult(1, ochkiPervogoTura, Set.of(), prodolzhayushie, pervyjLider, opisanie));
            return new Protokol(getImya(), tury, pervyjLider);
        }

        String opisaniePervogo = "Pervyy tur: luchshiy rezul'tat u " + pervyjLider.getImya()
                + " (" + ochkiPervogoTura.get(pervyjLider) + " golosov), strogoe bol'shinstvo ne nabrano."
                + " V reshayushchiy tur vyshli " + pervyjLider.getImya() + " i " + vtorojLider.getImya();
        tury.add(new TurResult(1, ochkiPervogoTura, Set.of(), prodolzhayushie, null, opisaniePervogo));

        Map<Kandidat, Integer> ochkiVtorogoTura = nulevyeOchki(okrug);
        for (Bulleten bulleten : okrug.getBulleteny()) {
            Kandidat vybor = vysheRangirovannyj(bulleten, pervyjLider, vtorojLider);
            ochkiVtorogoTura.merge(vybor, 1, Integer::sum);
        }

        int maks = ochkiVtorogoTura.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        Kandidat pobeditel = ochkiVtorogoTura.entrySet().stream()
                .filter(entry -> entry.getValue() == maks)
                .map(Map.Entry::getKey)
                .sorted(Comparator.comparing(Kandidat::getImya))
                .findFirst()
                .orElseThrow();

        Set<Kandidat> prodolzhayushieFinal = new LinkedHashSet<>();
        prodolzhayushieFinal.add(pervyjLider);
        prodolzhayushieFinal.add(vtorojLider);

        Set<Kandidat> isklyuchyony = new LinkedHashSet<>(okrug.getKandidaty());
        isklyuchyony.remove(pervyjLider);
        isklyuchyony.remove(vtorojLider);

        String opisanieFinal = "Reshayushchiy tur: " + pervyjLider.getImya() + " — "
                + ochkiVtorogoTura.get(pervyjLider) + ", " + vtorojLider.getImya() + " — "
                + ochkiVtorogoTura.get(vtorojLider);
        tury.add(new TurResult(2, ochkiVtorogoTura, isklyuchyony, prodolzhayushieFinal, pobeditel, opisanieFinal));
        return new Protokol(getImya(), tury, pobeditel);
    }

    private static Map<Kandidat, Integer> nulevyeOchki(Okrug okrug) {
        Map<Kandidat, Integer> ochki = new LinkedHashMap<>();
        for (Kandidat kandidat : okrug.getKandidaty()) {
            ochki.put(kandidat, 0);
        }
        return ochki;
    }

    private static Kandidat vysheRangirovannyj(Bulleten bulleten, Kandidat a, Kandidat b) {
        int rangA = bulleten.rang(a);
        int rangB = bulleten.rang(b);
        if (rangA < 0) {
            return b;
        }
        if (rangB < 0) {
            return a;
        }
        return rangA <= rangB ? a : b;
    }
}
