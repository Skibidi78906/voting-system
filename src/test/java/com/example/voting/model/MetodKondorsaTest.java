package com.example.voting.model;

import org.junit.jupiter.api.Test;

import static com.example.voting.model.PervyeShagi.bulleten;
import static com.example.voting.model.PervyeShagi.kandidat;
import static com.example.voting.model.PervyeShagi.okrug;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MetodKondorsaTest {

    private final MetodKondorsa metod = new MetodKondorsa();

    @Test
    void pobeditelKondorsa() {
        // 9 bulletenov: A pobezhdaet B (5:4) i C (9:0), B pobezhdaet C (9:0).
        Protokol protokol = metod.podschit(okrug("Okrug",
                bulleten("A", "B", "C"), bulleten("A", "B", "C"),
                bulleten("A", "B", "C"), bulleten("A", "B", "C"), bulleten("A", "B", "C"),
                bulleten("B", "A", "C"), bulleten("B", "A", "C"),
                bulleten("B", "A", "C"), bulleten("B", "A", "C")));

        assertEquals(kandidat("A"), protokol.getPobeditel());
        assertEquals(2, protokol.getTury().get(0).getOchki().get(kandidat("A")));
        assertEquals(1, protokol.getTury().get(0).getOchki().get(kandidat("B")));
    }

    @Test
    void tsirklParadoksKondorsa() {
        // Tri bulletena obrazuyut tsirkl: A > B > C > A.
        Protokol protokol = metod.podschit(okrug("Paradoks",
                bulleten("A", "B", "C"),
                bulleten("B", "C", "A"),
                bulleten("C", "A", "B")));

        assertNull(protokol.getPobeditel());
        String opisanie = protokol.getTury().get(0).getOpisanie();
        assertTrue(opisanie.contains("Paradoks Kondorsa"));
        assertTrue(opisanie.contains("tsirkl"));
    }

    @Test
    void poryadokovayaNichiya() {
        // 1:1 v poryadokovom sravnenii — strogoe bol'shinstvo ne nabrano.
        Protokol protokol = metod.podschit(okrug("Okrug",
                bulleten("A", "B"),
                bulleten("B", "A")));

        assertNull(protokol.getPobeditel());
        assertEquals(0, protokol.getTury().get(0).getOchki().get(kandidat("A")));
    }
}
