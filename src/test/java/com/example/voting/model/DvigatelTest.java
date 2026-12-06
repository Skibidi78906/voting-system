package com.example.voting.model;

import org.junit.jupiter.api.Test;

import java.util.Map;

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

        Map<String, Protokol> rezultaty = dvigatel.provestiVse(okrug);

        assertEquals(kandidat("A"), rezultaty.get("Otnositel'noe bol'shinstvo").getPobeditel());
        assertEquals(kandidat("C"), rezultaty.get("Dva tura").getPobeditel());
        assertEquals(kandidat("B"), rezultaty.get("Metod Borda").getPobeditel());
        assertEquals(kandidat("B"), rezultaty.get("Metod Kondorsa").getPobeditel());
        assertEquals(kandidat("C"), rezultaty.get("Peredavaemyj golos").getPobeditel());
        assertEquals(3, rezultaty.values().stream()
                .map(Protokol::getPobeditel)
                .distinct()
                .count());
    }

    @Test
    void provestiVseSoderzhitVseMetody() {
        Map<String, Protokol> rezultaty = dvigatel.provestiVse(
                okrug("Okrug", bulleten("A", "B"), bulleten("B", "A")));

        assertEquals(5, rezultaty.size());
        assertTrue(rezultaty.containsKey("Otnositel'noe bol'shinstvo"));
        assertTrue(rezultaty.containsKey("Peredavaemyj golos"));
    }

    @Test
    void odnaSemyaDaetOdiniProtokoly() {
        GeneratorOkruga pervyj = new GeneratorOkruga(42L);
        GeneratorOkruga vtoroj = new GeneratorOkruga(42L);
        Okrug okrug1 = pervyj.generit("Okrug", 5, 30);
        Okrug okrug2 = vtoroj.generit("Okrug", 5, 30);

        Map<String, Protokol> rezultaty1 = dvigatel.provestiVse(okrug1);
        Map<String, Protokol> rezultaty2 = dvigatel.provestiVse(okrug2);

        assertEquals(okrug1, okrug2);
        assertEquals(rezultaty1, rezultaty2);
    }

    @Test
    void polnayaPartiyaIZZafixirannojSemi() {
        GeneratorOkruga generator = new GeneratorOkruga(12345L);
        Okrug okrug = generator.generit("Sem'a 12345", 6, 40);

        Map<String, Protokol> rezultaty = dvigatel.provestiVse(okrug);

        for (Protokol protokol : rezultaty.values()) {
            assertFalse(protokol.getTury().isEmpty());
            for (int i = 0; i < protokol.getTury().size(); i++) {
                TurResult tur = protokol.getTury().get(i);
                assertEquals(i + 1, tur.getNumerTura());
                for (Kandidat kandidat : okrug.getKandidaty()) {
                    assertTrue(tur.getOchki().containsKey(kandidat));
                }
            }
        }
        assertNotNull(rezultaty.get("Otnositel'noe bol'shinstvo").getPobeditel());
        assertNotNull(rezultaty.get("Metod Borda").getPobeditel());
        assertNotNull(rezultaty.get("Peredavaemyj golos").getPobeditel());
    }
}
