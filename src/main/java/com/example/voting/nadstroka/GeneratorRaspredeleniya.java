package com.example.voting.nadstroka;

import com.example.voting.model.Bulleten;
import com.example.voting.model.Izberatel;
import com.example.voting.model.Kandidat;
import com.example.voting.model.Okrug;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GeneratorRaspredeleniya {

    public enum TipRaspredeleniya {
        RAVNOMERNYJ,
        SGUSHONNYJ,
        OBREZHNYJ
    }

    private final long semya;
    private final TipRaspredeleniya tip;

    public GeneratorRaspredeleniya(long semya, TipRaspredeleniya tip) {
        this.semya = semya;
        this.tip = tip;
    }

    public Okrug generit(String imya, int chisloKandidatov, int chisloIzbirateley) {
        if (chisloKandidatov < 1 || chisloKandidatov > 26) {
            throw new IllegalArgumentException("Число кандидатов должно быть от 1 до 26");
        }
        if (chisloIzbirateley < 0) {
            throw new IllegalArgumentException("Число избирателей не может быть отрицательным");
        }

        List<Kandidat> kandidaty = new ArrayList<>(chisloKandidatov);
        for (int i = 0; i < chisloKandidatov; i++) {
            kandidaty.add(new Kandidat(String.valueOf((char) ('A' + i))));
        }

        Random random = new Random(semya);
        List<Izberatel> izberateli = new ArrayList<>(chisloIzbirateley);
        for (int i = 1; i <= chisloIzbirateley; i++) {
            izberateli.add(new Izberatel("Избиратель " + i,
                    new Bulleten(rashipovalRanking(kandidaty, random))));
        }
        return new Okrug(imya, kandidaty, izberateli);
    }

    private List<Kandidat> rashipovalRanking(List<Kandidat> kandidaty, Random random) {
        List<Kandidat> predpochteniya = new ArrayList<>(kandidaty);
        Collections.shuffle(predpochteniya, random);
        switch (tip) {
            case SGUSHONNYJ -> {
                Kandidat pervyj = kandidaty.get(0);
                Kandidat vtoroj = kandidaty.get(1);
                List<Kandidat> zadachi = new ArrayList<>();
                zadachi.add(pervyj);
                zadachi.add(vtoroj);
                Collections.shuffle(zadachi, random);
                predpochteniya.remove(pervyj);
                predpochteniya.remove(vtoroj);
                List<Kandidat> vopros = new ArrayList<>(zadachi);
                vopros.addAll(predpochteniya);
                return vopros;
            }
            case OBREZHNYJ -> {
                int dlina = 1 + random.nextInt(predpochteniya.size());
                return new ArrayList<>(predpochteniya.subList(0, dlina));
            }
            default -> {
                return predpochteniya;
            }
        }
    }
}
