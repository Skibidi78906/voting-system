package com.example.voting.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GeneratorOkrugaTest {

    @Test
    void odnaSemyaDaetOdiniOkrug() {
        GeneratorOkruga pervyj = new GeneratorOkruga(7L);
        GeneratorOkruga vtoroj = new GeneratorOkruga(7L);

        Okrug okrug1 = pervyj.generit("Okrug", 4, 20);
        Okrug okrug2 = vtoroj.generit("Okrug", 4, 20);

        assertEquals(okrug1, okrug2);
    }

    @Test
    void neValidnoeChisloKandidatovBoryotsya() {
        GeneratorOkruga generator = new GeneratorOkruga(1L);
        assertThrows(IllegalArgumentException.class, () -> generator.generit("Okrug", 0, 10));
        assertThrows(IllegalArgumentException.class, () -> generator.generit("Okrug", 27, 10));
    }
}
