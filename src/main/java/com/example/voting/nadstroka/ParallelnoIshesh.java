package com.example.voting.nadstroka;

import com.example.voting.model.Dvigatel;
import com.example.voting.model.GeneratorOkruga;
import com.example.voting.model.Okrug;
import com.example.voting.model.Protokol;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ParallelnoIshesh {

    private final Dvigatel dvigatel;

    public ParallelnoIshesh() {
        this(new Dvigatel());
    }

    public ParallelnoIshesh(Dvigatel dvigatel) {
        this.dvigatel = dvigatel;
    }

    public Okrug provestiPotochno(int chisloKandidatov, int chisloIzbirateley,
                                  long nachalnajaSemya, int chisloPereborov) {
        Okrug luchshij = null;
        int razlichieLuchshego = -1;
        long luchshijSemya = Long.MAX_VALUE;
        for (long semya = nachalnajaSemya; semya < nachalnajaSemya + chisloPereborov; semya++) {
            Okrug okrug = new GeneratorOkruga(semya).generit("Поиск", chisloKandidatov, chisloIzbirateley);
            int razlichie = razlichiePobediteley(okrug);
            if (razlichie > razlichieLuchshego
                    || (razlichie == razlichieLuchshego && semya < luchshijSemya)) {
                razlichieLuchshego = razlichie;
                luchshijSemya = semya;
                luchshij = okrug;
            }
        }
        return luchshij;
    }

    public Okrug naidetNabor(int chisloKandidatov, int chisloIzbirateley,
                             long nachalnajaSemya, int chisloPereborov, int chisloPotokov) {
        int poluk = Math.max(1, chisloPereborov / Math.max(1, chisloPotokov));
        ExecutorService pool = Executors.newFixedThreadPool(Math.max(1, chisloPotokov));
        try {
            List<Future<RezultatChunka>> budushchie = new ArrayList<>();
            for (long semya = nachalnajaSemya; semya < nachalnajaSemya + chisloPereborov; semya += poluk) {
                long semyaNachalo = semya;
                int kolichestvo = (int) Math.min(poluk, nachalnajaSemya + chisloPereborov - semya);
                budushchie.add(pool.submit(
                        () -> perebirChunak(semyaNachalo, kolichestvo, chisloKandidatov, chisloIzbirateley)));
            }
            RezultatChunka luchshij = null;
            for (Future<RezultatChunka> budushchee : budushchie) {
                RezultatChunka rezultat = budushchee.get();
                if (luchshij == null || poryadok(rezultat, luchshij) < 0) {
                    luchshij = rezultat;
                }
            }
            return luchshij.okrug;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Поиск был прерван", e);
        } catch (java.util.concurrent.ExecutionException e) {
            throw new IllegalStateException("Ошибка при параллельном поиске", e.getCause());
        } finally {
            pool.shutdown();
        }
    }

    private RezultatChunka perebirChunak(long semyaNachalo, int kolichestvo,
                                         int chisloKandidatov, int chisloIzbirateley) {
        Okrug luchshij = null;
        int razlichieLuchshego = -1;
        long luchshijSemya = Long.MAX_VALUE;
        for (long semya = semyaNachalo; semya < semyaNachalo + kolichestvo; semya++) {
            Okrug okrug = new GeneratorOkruga(semya).generit("Поиск", chisloKandidatov, chisloIzbirateley);
            int razlichie = razlichiePobediteley(okrug);
            if (razlichie > razlichieLuchshego
                    || (razlichie == razlichieLuchshego && semya < luchshijSemya)) {
                razlichieLuchshego = razlichie;
                luchshijSemya = semya;
                luchshij = okrug;
            }
        }
        return new RezultatChunka(razlichieLuchshego, luchshijSemya, luchshij);
    }

    private int razlichiePobediteley(Okrug okrug) {
        return (int) dvigatel.provestiVse(okrug).values().stream()
                .map(Protokol::getPobeditel)
                .distinct()
                .count();
    }

    private static int poryadok(RezultatChunka a, RezultatChunka b) {
        if (a.razlichie != b.razlichie) {
            return Integer.compare(b.razlichie, a.razlichie);
        }
        return Long.compare(a.semya, b.semya);
    }

    private static final class RezultatChunka {
        private final int razlichie;
        private final long semya;
        private final Okrug okrug;

        private RezultatChunka(int razlichie, long semya, Okrug okrug) {
            this.razlichie = razlichie;
            this.semya = semya;
            this.okrug = okrug;
        }
    }
}
