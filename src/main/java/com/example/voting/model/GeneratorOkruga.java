package com.example.voting.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GeneratorOkruga {

    private static final int MAX_KANDIDATOV = 26;
    private static final char PERVAYA_BUKVA = 'A';

    private final long semya;
    private final Random random;

    public GeneratorOkruga(long semya) {
        this.semya = semya;
        this.random = new Random(semya);
    }

    public long getSemaya() {
        return semya;
    }

    public Okrug generit(String imya, int chisloKandidatov, int chisloIzbirateley) {
        if (chisloKandidatov < 1 || chisloKandidatov > MAX_KANDIDATOV) {
            throw new IllegalArgumentException(
                    "Chislo kandidatov dolzhno byt' ot 1 do " + MAX_KANDIDATOV);
        }
        if (chisloIzbirateley < 0) {
            throw new IllegalArgumentException("Chislo izbirateley ne mojet byt' otrisatsel'nym");
        }

        List<Kandidat> kandidaty = new ArrayList<>(chisloKandidatov);
        for (int i = 0; i < chisloKandidatov; i++) {
            kandidaty.add(new Kandidat(String.valueOf((char) (PERVAYA_BUKVA + i))));
        }

        List<Izberatel> izberateli = new ArrayList<>(chisloIzbirateley);
        for (int i = 1; i <= chisloIzbirateley; i++) {
            List<Kandidat> predpochteniya = new ArrayList<>(kandidaty);
            Collections.shuffle(predpochteniya, random);
            izberateli.add(new Izberatel("Izberatel' " + i, new Bulleten(predpochteniya)));
        }
        return new Okrug(imya, kandidaty, izberateli);
    }
}
