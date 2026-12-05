package com.example.voting.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static com.example.voting.model.PervyeShagi.bulleten;
import static com.example.voting.model.PervyeShagi.kandidat;
import static com.example.voting.model.PervyeShagi.okrug;
import static com.example.voting.model.PervyeShagi.izberatel;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OkrugTest {

    @Test
    void okrugHranitDannye() {
        Okrug okrug = okrug("Okrug 1", bulleten("A", "B"), bulleten("B", "A"));
        assertEquals("Okrug 1", okrug.getImya());
        assertEquals(List.of(kandidat("A"), kandidat("B")), okrug.getKandidaty());
        assertEquals(2, okrug.getChisloBulletenov());
        assertEquals(bulleten("B", "A"), okrug.getBulleteny().get(1));
    }

    @Test
    void pustyjOkrugBoryotsya() {
        assertThrows(IllegalArgumentException.class,
                () -> new Okrug("Okrug", List.of(), List.of()));
    }

    @Test
    void neznakomyjKandidatVBulleteneBoryotsya() {
        assertThrows(IllegalArgumentException.class,
                () -> new Okrug("Okrug",
                        List.of(kandidat("A")),
                        List.of(izberatel(1, bulleten("A", "X")))));
    }
}
