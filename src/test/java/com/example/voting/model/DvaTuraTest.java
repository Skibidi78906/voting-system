package com.example.voting.model;

import org.junit.jupiter.api.Test;

import static com.example.voting.model.PervyeShagi.bulleten;
import static com.example.voting.model.PervyeShagi.kandidat;
import static com.example.voting.model.PervyeShagi.okrug;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DvaTuraTest {

    private final DvaTura metod = new DvaTura();

    @Test
    void bolshinstvoVPervomTurPobeditelSrazu() {
        Protokol protokol = metod.podschit(okrug("Okrug",
                bulleten("A", "B"), bulleten("A", "B"), bulleten("A", "B"),
                bulleten("A", "B"), bulleten("A", "B"), bulleten("A", "B"),
                bulleten("A", "B"), bulleten("A", "B"),
                bulleten("B", "A"), bulleten("B", "A"), bulleten("B", "A"),
                bulleten("C", "A")));

        assertEquals(kandidat("A"), protokol.getPobeditel());
        assertEquals(1, protokol.getTury().size());
    }

    @Test
    void reshayushchiyTur() {
        // 12 bulletenov, bol'shinstvo — 7. Pervyy tur: A=5, C=4, B=3 — nikto ne nabral.
        Protokol protokol = metod.podschit(okrug("Okrug",
                bulleten("A", "B", "C"), bulleten("A", "B", "C"), bulleten("A", "B", "C"),
                bulleten("A", "B", "C"), bulleten("A", "B", "C"),
                bulleten("C", "A", "B"), bulleten("C", "A", "B"),
                bulleten("C", "A", "B"), bulleten("C", "A", "B"),
                bulleten("B", "C", "A"), bulleten("B", "C", "A"), bulleten("B", "C", "A")));

        assertEquals(2, protokol.getTury().size());
        assertEquals(kandidat("C"), protokol.getPobeditel());
        assertEquals(7, protokol.getTury().get(1).getOchki().get(kandidat("C")));
    }

    @Test
    void nichiyaVPoslednemTur() {
        // 8 bulletenov, bol'shinstvo — 5. Pervyy tur: A=4, B=4, reshayushchiy tur tozhe 4:4.
        Protokol protokol = metod.podschit(okrug("Okrug",
                bulleten("A", "B"), bulleten("A", "B"), bulleten("A", "B"), bulleten("A", "B"),
                bulleten("B", "A"), bulleten("B", "A"), bulleten("B", "A"), bulleten("B", "A")));

        assertEquals(2, protokol.getTury().size());
        assertEquals(kandidat("A"), protokol.getPobeditel());
        assertTrue(protokol.getTury().get(1).getOpisanie().contains("Reshayushchiy tur"));
    }
}
