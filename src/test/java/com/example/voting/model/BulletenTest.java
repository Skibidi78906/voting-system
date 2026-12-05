package com.example.voting.model;

import org.junit.jupiter.api.Test;

import static com.example.voting.model.PervyeShagi.bulleten;
import static com.example.voting.model.PervyeShagi.kandidat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BulletenTest {

    @Test
    void pustyjBulletenBoryotsya() {
        assertThrows(IllegalArgumentException.class, () -> bulleten());
    }

    @Test
    void duhliKandidatovBoryatsya() {
        assertThrows(IllegalArgumentException.class, () -> bulleten("A", "B", "A"));
    }

    @Test
    void rangIPredpochaet() {
        Bulleten bulleten = bulleten("A", "B", "C");
        assertEquals(0, bulleten.rang(kandidat("A")));
        assertEquals(2, bulleten.rang(kandidat("C")));
        assertEquals(-1, bulleten.rang(kandidat("X")));
        assertTrue(bulleten.predpochaet(kandidat("A"), kandidat("B")));
        assertFalse(bulleten.predpochaet(kandidat("C"), kandidat("A")));
    }
}
