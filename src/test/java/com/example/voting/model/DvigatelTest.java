package com.example.voting.model;

import org.junit.jupiter.api.Test;

import static com.example.voting.model.PervyeShagi.bulleten;
import static com.example.voting.model.PervyeShagi.kandidat;
import static com.example.voting.model.PervyeShagi.okrug;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DvigatelTest {

    private final Dvigatel dvigatel = new Dvigatel();

    @Test
    void odniBulletenyRaznyePobediteli() {
        // Glavnyy rezul'tat: odin nabor bulletenov, raznye pobediteli.
        Okrug okrug = okrug("Okrug",
                bulleten("A", "B", "C"), bulleten("A", "B", "C"),
                bulleten("A", "B", "C"), bulleten("A", "B", "C"),
                bulleten("C", "B", "A"), bulleten("C", "B", "A"),
                bulleten("C", "B", "A"), bulleten("C", "B", "A"),
                bulleten("B", "C", "A"), bulleten("B", "C", "A"), bulleten("B", "C", "A"));

        SravnitelnayaTablica tablica = dvigatel.provestiVse(okrug);

        assertEquals(kandidat("A"), tablica.getProtokol("Otnositel'noe bol'shinstvo").getPobeditel());
        assertEquals(kandidat("C"), tablica.getProtokol("Dva tura").getPobeditel());
        assertEquals(kandidat("B"), tablica.getProtokol("Metod Borda").getPobeditel());
        assertEquals(kandidat("B"), tablica.getProtokol("Metod Kondorsa").getPobeditel());
        assertEquals(kandidat("C"), tablica.getProtokol("Peredavaemyj golos").getPobeditel());
        assertEquals(3, tablica.chisloRazlichnyhPobediteley());
    }

    @Test
    void provestiVseSoderzhitVseMetody() {
        SravnitelnayaTablica tablica = dvigatel.provestiVse(
                okrug("Okrug", bulleten("A", "B"), bulleten("B", "A")));

        assertEquals(5, tablica.getRezultaty().size());
        assertTrue(tablica.getRezultaty().containsKey("Otnositel'noe bol'shinstvo"));
        assertTrue(tablica.getRezultaty().containsKey("Peredavaemyj golos"));
    }

    @Test
    void odnaSemyaDaetOdiniProtokoly() {
        GeneratorOkruga pervyj = new GeneratorOkruga(42L);
        GeneratorOkruga vtoroj = new GeneratorOkruga(42L);
        Okrug okrug1 = pervyj.generit("Okrug", 5, 30);
        Okrug okrug2 = vtoroj.generit("Okrug", 5, 30);

        SravnitelnayaTablica tablica1 = dvigatel.provestiVse(okrug1);
        SravnitelnayaTablica tablica2 = dvigatel.provestiVse(okrug2);

        assertEquals(okrug1, okrug2);
        assertEquals(tablica1.getRezultaty(), tablica2.getRezultaty());
    }

    @Test
    void polnayaPartiyaIZZafixirannojSemi() {
        GeneratorOkruga generator = new GeneratorOkruga(12345L);
        Okrug okrug = generator.generit("Sem'a 12345", 6, 40);

        SravnitelnayaTablica tablica = dvigatel.provestiVse(okrug);

        for (Protokol protokol : tablica.getRezultaty().values()) {
            assertFalse(protokol.getTury().isEmpty());
            for (int i = 0; i < protokol.getTury().size(); i++) {
                TurResult tur = protokol.getTury().get(i);
                assertEquals(i + 1, tur.getNumerTura());
                for (Kandidat kandidat : okrug.getKandidaty()) {
                    assertTrue(tur.getOchki().containsKey(kandidat));
                }
            }
        }
        assertNotNull(tablica.getProtokol("Otnositel'noe bol'shinstvo").getPobeditel());
        assertNotNull(tablica.getProtokol("Metod Borda").getPobeditel());
        assertNotNull(tablica.getProtokol("Peredavaemyj golos").getPobeditel());
    }
}
