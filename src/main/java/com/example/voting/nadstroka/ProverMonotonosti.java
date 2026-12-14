package com.example.voting.nadstroka;

import com.example.voting.model.Bulleten;
import com.example.voting.model.Dvigatel;
import com.example.voting.model.Izberatel;
import com.example.voting.model.Kandidat;
import com.example.voting.model.Metod;
import com.example.voting.model.Okrug;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class ProverMonotonosti {

    private final Dvigatel dvigatel;

    public ProverMonotonosti() {
        this(new Dvigatel());
    }

    public ProverMonotonosti(Dvigatel dvigatel) {
        this.dvigatel = dvigatel;
    }

    public Map<String, Integer> proveriti(int chisloIspytanij, long semya) {
        Random random = new Random(semya);
        Map<String, Integer> narusheniya = new LinkedHashMap<>();
        for (Metod metod : dvigatel.getMetody()) {
            int chisloNarusheniy = 0;
            for (int i = 0; i < chisloIspytanij; i++) {
                Okrug okrug = sluchainyjOkrug(random);
                Kandidat pobeditel = metod.podschit(okrug).getPobeditel();
                if (pobeditel == null) {
                    continue;
                }
                Okrug podnyatyj = podniatPobeditel(okrug, pobeditel, random);
                if (podnyatyj == null) {
                    continue;
                }
                if (!pobeditel.equals(metod.podschit(podnyatyj).getPobeditel())) {
                    chisloNarusheniy++;
                }
            }
            narusheniya.put(metod.getImya(), chisloNarusheniy);
        }
        return narusheniya;
    }

    private Okrug sluchainyjOkrug(Random random) {
        int chisloKandidatov = 3 + random.nextInt(3);
        int chisloIzbirateley = 10 + random.nextInt(11);
        List<Kandidat> kandidaty = new ArrayList<>();
        for (int i = 0; i < chisloKandidatov; i++) {
            kandidaty.add(new Kandidat(String.valueOf((char) ('A' + i))));
        }
        List<Izberatel> izberateli = new ArrayList<>();
        for (int i = 1; i <= chisloIzbirateley; i++) {
            List<Kandidat> predpochteniya = new ArrayList<>(kandidaty);
            Collections.shuffle(predpochteniya, random);
            izberateli.add(new Izberatel("Избиратель " + i, new Bulleten(predpochteniya)));
        }
        return new Okrug("Монотонность", kandidaty, izberateli);
    }

    private Okrug podniatPobeditel(Okrug okrug, Kandidat pobeditel, Random random) {
        List<Integer> podgotovlennyje = new ArrayList<>();
        List<Izberatel> izberateli = okrug.getIzberateli();
        for (int i = 0; i < izberateli.size(); i++) {
            if (izhimanie(izberateli.get(i).getBulleten(), pobeditel)) {
                podgotovlennyje.add(i);
            }
        }
        if (podgotovlennyje.isEmpty()) {
            return null;
        }
        int nomer = podgotovlennyje.get(random.nextInt(podgotovlennyje.size()));
        List<Izberatel> novyje = new ArrayList<>(izberateli);
        Bulleten staryj = izberateli.get(nomer).getBulleten();
        List<Kandidat> predpochteniya = new ArrayList<>(staryj.getPredpochteniya());
        int rang = predpochteniya.indexOf(pobeditel);
        Collections.swap(predpochteniya, rang, rang - 1);
        novyje.set(nomer, new Izberatel(izberateli.get(nomer).getImya(), new Bulleten(predpochteniya)));
        return new Okrug(okrug.getImya(), okrug.getKandidaty(), novyje);
    }

    private static boolean izhimanie(Bulleten bulleten, Kandidat pobeditel) {
        return bulleten.rang(pobeditel) > 0;
    }
}
