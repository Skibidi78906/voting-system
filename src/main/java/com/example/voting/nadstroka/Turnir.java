package com.example.voting.nadstroka;

import com.example.voting.model.Dvigatel;
import com.example.voting.model.Metod;
import com.example.voting.model.Okrug;
import com.example.voting.model.Protokol;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Turnir {

    private final Dvigatel dvigatel;

    public Turnir() {
        this(new Dvigatel());
    }

    public Turnir(Dvigatel dvigatel) {
        this.dvigatel = dvigatel;
    }

    public Map<String, Map<String, Integer>> provesti(int chisloOkrugov, long nachalnajaSemya,
                                                       int chisloKandidatov, int chisloIzbirateley) {
        int potoki = Math.max(1, Math.min(Runtime.getRuntime().availableProcessors(), chisloOkrugov));
        return provesti(chisloOkrugov, nachalnajaSemya, chisloKandidatov, chisloIzbirateley, potoki);
    }

    public Map<String, Map<String, Integer>> provesti(int chisloOkrugov, long nachalnajaSemya,
                                                       int chisloKandidatov, int chisloIzbirateley,
                                                       int chisloPotokov) {
        List<Metod> metodoy = dvigatel.getMetody();
        int poluk = Math.max(1, chisloOkrugov / Math.max(1, chisloPotokov));
        ExecutorService pool = Executors.newFixedThreadPool(Math.max(1, chisloPotokov));
        try {
            List<Future<Map<String, Map<String, Integer>>>> budushchie = new ArrayList<>();
            for (int nachalo = 0; nachalo < chisloOkrugov; nachalo += poluk) {
                int kolichestvo = Math.min(poluk, chisloOkrugov - nachalo);
                long semya = nachalnajaSemya + nachalo;
                budushchie.add(pool.submit(
                        () -> okrugiPoChunku(semya, kolichestvo, chisloKandidatov,
                                chisloIzbirateley, metodoy)));
            }
            Map<String, Map<String, Integer>> vse = new LinkedHashMap<>();
            for (Metod metod : metodoy) {
                Map<String, Integer> schet = new LinkedHashMap<>();
                for (String imya : imenaKandidatov(chisloKandidatov)) {
                    schet.put(imya, 0);
                }
                vse.put(metod.getImya(), schet);
            }
            for (Future<Map<String, Map<String, Integer>>> budushchee : budushchie) {
                sobivat(budushchee.get(), vse);
            }
            return vse;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Турнир был прерван", e);
        } catch (java.util.concurrent.ExecutionException e) {
            throw new IllegalStateException("Ошибка при проведении турнира", e.getCause());
        } finally {
            pool.shutdown();
        }
    }

    private Map<String, Map<String, Integer>> okrugiPoChunku(long semyaNachalo, int kolichestvo,
                                                              int chisloKandidatov, int chisloIzbirateley,
                                                              List<Metod> metodoy) {
        Map<String, Map<String, Integer>> rezultat = new LinkedHashMap<>();
        for (Metod metod : metodoy) {
            Map<String, Integer> schet = new LinkedHashMap<>();
            for (String imya : imenaKandidatov(chisloKandidatov)) {
                schet.put(imya, 0);
            }
            rezultat.put(metod.getImya(), schet);
        }
        for (long semya = semyaNachalo; semya < semyaNachalo + kolichestvo; semya++) {
            Okrug okrug = new GeneratorRaspredeleniya(semya,
                    GeneratorRaspredeleniya.TipRaspredeleniya.RAVNOMERNYJ)
                    .generit("Турнир", chisloKandidatov, chisloIzbirateley);
            Map<String, Protokol> rezultaty = dvigatel.provestiVse(okrug);
            for (Map.Entry<String, Protokol> entry : rezultaty.entrySet()) {
                Protokol protokol = entry.getValue();
                if (protokol.getPobeditel() == null) {
                    continue;
                }
                String imyaMetoda = entry.getKey();
                String imyaPobeditel = protokol.getPobeditel().getImya();
                rezultat.get(imyaMetoda).merge(imyaPobeditel, 1, Integer::sum);
            }
        }
        return rezultat;
    }

    private static void sobivat(Map<String, Map<String, Integer>> chast,
                                Map<String, Map<String, Integer>> vse) {
        for (Map.Entry<String, Map<String, Integer>> entry : chast.entrySet()) {
            Map<String, Integer> schetVsego = vse.get(entry.getKey());
            for (Map.Entry<String, Integer> schit : entry.getValue().entrySet()) {
                schetVsego.merge(schit.getKey(), schit.getValue(), Integer::sum);
            }
        }
    }

    private static List<String> imenaKandidatov(int chisloKandidatov) {
        List<String> imena = new ArrayList<>();
        for (int i = 0; i < chisloKandidatov; i++) {
            imena.add(String.valueOf((char) ('A' + i)));
        }
        return imena;
    }
}
