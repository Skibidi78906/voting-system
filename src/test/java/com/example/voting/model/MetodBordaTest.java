package com.example.voting.model;

import org.junit.jupiter.api.Test;

import static com.example.voting.model.PervyeShagi.bulleten;
import static com.example.voting.model.PervyeShagi.kandidat;
import static com.example.voting.model.PervyeShagi.okrug;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MetodBordaTest {

    private final MetodBorda metod = new MetodBorda();

    @Test
    void obichnyjPodschet() {
        // 3 кандидата: 1-е место — 2 очка, 2-е — 1, 3-е — 0.
        Protokol protokol = metod.podschit(okrug("Okrug",
                bulleten("A", "B", "C"), bulleten("A", "B", "C"), bulleten("A", "B", "C"),
                bulleten("C", "B", "A")));

        assertEquals(kandidat("A"), protokol.getPobeditel());
        assertEquals(6, protokol.getTury().get(0).getOchki().get(kandidat("A")));
        assertEquals(4, protokol.getTury().get(0).getOchki().get(kandidat("B")));
        assertEquals(2, protokol.getTury().get(0).getOchki().get(kandidat("C")));
    }

    @Test
    void nichiyaRazreshaetsyaPoAlfavitu() {
        Protokol protokol = metod.podschit(okrug("Okrug",
                bulleten("A", "B", "C"), bulleten("A", "B", "C"),
                bulleten("B", "C", "A")));

        assertEquals(kandidat("A"), protokol.getPobeditel());
    }

    @Test
    void chastnyjBulletenDopuskaetsya() {
        // Бюллетени не обязаны содержать всех кандидатов округа.
        Protokol protokol = metod.podschit(okrug("Okrug",
                bulleten("A", "B"),
                bulleten("C", "B")));

        // A=2, B=2, C=2 — тройная ничья, победитель по алфавиту.
        assertEquals(kandidat("A"), protokol.getPobeditel());
    }
}
