package com.example.voting.model;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static com.example.voting.model.PervyeShagi.bulleten;
import static com.example.voting.model.PervyeShagi.kandidat;
import static com.example.voting.model.PervyeShagi.okrug;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PeredavaemyjGolosTest {

    private final PeredavaemyjGolos metod = new PeredavaemyjGolos();

    @Test
    void perevodGolosoviPobeda() {
        // 12 bulletenov, bol'shinstvo — 7. Pervyy tur: A=5, B=4, C=3, C isklyuchaetsya,
        // ego golosa perechodyat k A — A nabiraet 8 i pobedyvaet.
        Protokol protokol = metod.podschit(okrug("Okrug",
                bulleten("A", "B", "C"), bulleten("A", "B", "C"), bulleten("A", "B", "C"),
                bulleten("A", "B", "C"), bulleten("A", "B", "C"),
                bulleten("B", "C", "A"), bulleten("B", "C", "A"),
                bulleten("B", "C", "A"), bulleten("B", "C", "A"),
                bulleten("C", "A", "B"), bulleten("C", "A", "B"), bulleten("C", "A", "B")));

        assertEquals(2, protokol.getTury().size());
        assertEquals(kandidat("A"), protokol.getPobeditel());
        assertEquals(Set.of(kandidat("C")), protokol.getTury().get(0).getIsklyuchyony());
        assertEquals(8, protokol.getTury().get(1).getOchki().get(kandidat("A")));
    }

    @Test
    void istoshennyjeBulleteny() {
        // 7 bulletenov, bol'shinstvo — 4. Pervyy tur: A=3, C=3, B=1.
        // Bulleten [B] istoshaya, vtoroy tur A=3, C=3, polnaya nich'ya — ostayetsya A.
        Protokol protokol = metod.podschit(okrug("Okrug",
                bulleten("A", "B"), bulleten("A", "B"), bulleten("A", "B"),
                bulleten("C", "A", "B"), bulleten("C", "A", "B"), bulleten("C", "A", "B"),
                bulleten("B")));

        assertEquals(kandidat("A"), protokol.getPobeditel());
        assertEquals(3, protokol.getTury().size());
        assertTrue(protokol.getTury().get(1).getOpisanie().contains("istoshennyh"));
    }

    @Test
    void polnayaNichiyaIsklyucheniy() {
        // Tri bulletena, maksimum 1, bol'shinstvo — 2. A=B=C=1:
        // isklyuchayu B i C, ostayetsya A.
        Protokol protokol = metod.podschit(okrug("Okrug",
                bulleten("A", "B", "C"),
                bulleten("B", "C", "A"),
                bulleten("C", "A", "B")));

        assertEquals(2, protokol.getTury().size());
        assertEquals(Set.of(kandidat("B"), kandidat("C")),
                protokol.getTury().get(0).getIsklyuchyony());
        assertEquals(kandidat("A"), protokol.getPobeditel());
    }

    @Test
    void nulevyeOchkiIsklyuchennyh() {
        // Isklyuchennyi kandidat daet 0 v tablitse ochkov: minimum skachivaetsya
        // zhe sredi aktvynyh, inache turas s pustym nastroeniem zaciklivayutsya.
        Bulleten a = bulleten("A", "B", "C", "D", "E");
        Bulleten b = bulleten("B", "A", "C", "D", "E");
        Bulleten c = bulleten("C", "D", "E", "A", "B");
        Bulleten d = bulleten("D", "E", "A", "B", "C");
        Bulleten e = bulleten("E", "A", "B", "C", "D");
        Protokol protokol = metod.podschit(okrug("Okrug",
                a, a, a, a, a, a, a, a, a, a,
                b, b, b, b, b, b, b, b,
                c, c, c, c, c, c,
                d, d, d, d,
                e, e));

        assertEquals(3, protokol.getTury().size());
        assertEquals(Set.of(kandidat("E")), protokol.getTury().get(0).getIsklyuchyony());
        assertEquals(Set.of(kandidat("D")), protokol.getTury().get(1).getIsklyuchyony());
        assertEquals(kandidat("A"), protokol.getPobeditel());
        assertEquals(16, protokol.getTury().get(2).getOchki().get(kandidat("A")));
    }
}
