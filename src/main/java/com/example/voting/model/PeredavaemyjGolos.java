package com.example.voting.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class PeredavaemyjGolos implements Metod {

    @Override
    public String getImya() {
        return "Передаваемый голос";
    }

    @Override
    public Protokol podschit(Okrug okrug) {
        int vsego = okrug.getChisloBulletenov();
        int bolshinstvo = vsego / 2 + 1;

        Set<Kandidat> aktvynye = new LinkedHashSet<>(okrug.getKandidaty());
        List<TurResult> tury = new ArrayList<>();
        int numerTura = 1;

        while (true) {
            Map<Kandidat, Integer> ochki = nulevyeOchki(okrug);

            Map<Boolean, List<Bulleten>> razbienie = okrug.getBulleteny().stream()
                    .collect(Collectors.partitioningBy(
                            bulleten -> pervoeAktivnoePredpochtenie(bulleten, aktvynye) != null));
            int istoshennyh = razbienie.get(false).size();

            for (Bulleten bulleten : razbienie.get(true)) {
                ochki.merge(pervoeAktivnoePredpochtenie(bulleten, aktvynye), 1, Integer::sum);
            }

            int maks = aktvynye.stream()
                    .mapToInt(kandidat -> ochki.get(kandidat))
                    .max()
                    .orElse(0);
            Kandidat luchshij = aktvynye.stream()
                    .filter(kandidat -> ochki.get(kandidat) == maks)
                    .sorted(Comparator.comparing(Kandidat::getImya))
                    .findFirst()
                    .orElseThrow();

            if (maks >= bolshinstvo) {
                String opisanie = "Тур " + numerTura + ": " + luchshij.getImya()
                        + " набрал " + maks + " из " + vsego + " бюллетеней — строгое большинство";
                if (istoshennyh > 0) {
                    opisanie += ", истощённых бюллетеней: " + istoshennyh;
                }
                tury.add(new TurResult(numerTura, ochki, Set.of(),
                        new LinkedHashSet<>(aktvynye), luchshij, opisanie));
                return new Protokol(getImya(), tury, luchshij);
            }

            if (aktvynye.size() == 1) {
                Kandidat poslednij = aktvynye.iterator().next();
                String opisanie = "Тур " + numerTura + ": остался единственный кандидат " + poslednij.getImya();
                tury.add(new TurResult(numerTura, ochki, Set.of(),
                        new LinkedHashSet<>(aktvynye), poslednij, opisanie));
                return new Protokol(getImya(), tury, poslednij);
            }

            int min = aktvynye.stream()
                    .mapToInt(kandidat -> ochki.get(kandidat))
                    .min()
                    .orElse(0);
            List<Kandidat> minimalnye = aktvynye.stream()
                    .filter(kandidat -> ochki.get(kandidat) == min)
                    .sorted(Comparator.comparing(Kandidat::getImya))
                    .toList();

            Set<Kandidat> isklyuchyony = new LinkedHashSet<>(minimalnye);
            String opisanie;
            if (isklyuchyony.size() == aktvynye.size()) {
                Kandidat uezha = minimalnye.get(0);
                isklyuchyony.remove(uezha);
                opisanie = "Тур " + numerTura + ": полная ничья, исключены все, кроме "
                        + uezha.getImya() + " (алфавитный порядок)";
            } else {
                opisanie = "Тур " + numerTura + ": исключены " + isklyuchyony
                        + " (результат " + min + ")";
            }
            if (istoshennyh > 0) {
                opisanie += ", истощённых бюллетеней: " + istoshennyh;
            }

            tury.add(new TurResult(numerTura, ochki, isklyuchyony,
                    new LinkedHashSet<>(aktvynye), null, opisanie));
            aktvynye.removeAll(isklyuchyony);
            numerTura++;
        }
    }

    private static Map<Kandidat, Integer> nulevyeOchki(Okrug okrug) {
        Map<Kandidat, Integer> ochki = new LinkedHashMap<>();
        for (Kandidat kandidat : okrug.getKandidaty()) {
            ochki.put(kandidat, 0);
        }
        return ochki;
    }

    private static Kandidat pervoeAktivnoePredpochtenie(Bulleten bulleten, Set<Kandidat> aktvynye) {
        for (Kandidat kandidat : bulleten.getPredpochteniya()) {
            if (aktvynye.contains(kandidat)) {
                return kandidat;
            }
        }
        return null;
    }
}
