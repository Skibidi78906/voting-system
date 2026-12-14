package com.example.voting.nadstroka;

import com.example.voting.model.Okrug;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneratorRaspredeleniyaTest {

    @Test
    void generitRavnomernoeRazpredelenie() {
        GeneratorRaspredeleniya generator = new GeneratorRaspredeleniya(
                1, GeneratorRaspredeleniya.TipRaspredeleniya.RAVNOMERNYJ);
        Okrug okrug = generator.generit("Тест", 3, 8);
        assertEquals(3, okrug.getKandidaty().size());
        assertEquals(8, okrug.getIzberateli().size());
        for (var izberatel : okrug.getIzberateli()) {
            assertEquals(3, izberatel.getBulleten().getPredpochteniya().size());
        }
    }

    @Test
    void generitObrezannoeRazpredelenie() {
        GeneratorRaspredeleniya generator = new GeneratorRaspredeleniya(
                3, GeneratorRaspredeleniya.TipRaspredeleniya.OBREZHNYJ);
        Okrug okrug = generator.generit("Тест", 5, 30);
        int maksimalnaiaDlina = 0;
        for (var izberatel : okrug.getIzberateli()) {
            maksimalnaiaDlina = Math.max(maksimalnaiaDlina,
                    izberatel.getBulleten().getPredpochteniya().size());
        }
        assertTrue(maksimalnaiaDlina <= 5);
    }

    @Test
    void oshibkiVvoda() {
        GeneratorRaspredeleniya generator = new GeneratorRaspredeleniya(
                1, GeneratorRaspredeleniya.TipRaspredeleniya.RAVNOMERNYJ);
        assertThrows(IllegalArgumentException.class, () -> generator.generit("Тест", 0, 5));
        assertThrows(IllegalArgumentException.class, () -> generator.generit("Тест", 3, -1));
    }
}
