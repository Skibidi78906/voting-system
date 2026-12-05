package com.example.voting.model;

import org.junit.jupiter.api.Test;

import static com.example.voting.model.PervyeShagi.bulleten;
import static com.example.voting.model.PervyeShagi.kandidat;
import static com.example.voting.model.PervyeShagi.okrug;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OtnositelnoeBolshinstvoTest {

    private final OtnositelnoeBolshinstvo metod = new OtnositelnoeBolshinstvo();

    @Test
    void prostoeBolshinstvoPobedy() {
        Protokol protokol = metod.podschit(okrug("Okrug",
                bulleten("A", "B", "C"), bulleten("A", "B", "C"),
                bulleten("A", "B", "C"), bulleten("A", "B", "C"), bulleten("A", "B", "C"),
                bulleten("B", "C", "A"), bulleten("B", "C", "A"), bulleten("B", "C", "A"),
                bulleten("C", "A", "B"), bulleten("C", "A", "B")));

        assertEquals(kandidat("A"), protokol.getPobeditel());
        assertEquals(5, protokol.getTury().get(0).getOchki().get(kandidat("A")));
        assertEquals(1, protokol.getTury().size());
    }

    @Test
    void nichiyaRazreshaetsyaPoAlfavitu() {
        Protokol protokol = metod.podschit(okrug("Okrug",
                bulleten("A", "B"), bulleten("A", "B"), bulleten("A", "B"),
                bulleten("B", "A"), bulleten("B", "A"), bulleten("B", "A"),
                bulleten("C", "A")));

        assertEquals(kandidat("A"), protokol.getPobeditel());
        assertTrue(protokol.getTury().get(0).getOpisanie().contains("Nich'ya"));
    }

    @Test
    void odinKandidatPobeditel() {
        Protokol protokol = metod.podschit(okrug("Okrug", bulleten("A"), bulleten("A")));

        assertEquals(kandidat("A"), protokol.getPobeditel());
        assertEquals(2, protokol.getTury().get(0).getOchki().get(kandidat("A")));
    }
}
