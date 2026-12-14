package com.example.voting.nadstroka;

import com.example.voting.model.Dvigatel;
import com.example.voting.model.GeneratorOkruga;
import com.example.voting.model.Metod;
import com.example.voting.model.Okrug;
import com.example.voting.model.Protokol;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersistenceTest {

    private final Persistence persistentsiya = new Persistence();
    private final Dvigatel dvigatel = new Dvigatel();

    private Okrug okrug() {
        return new GeneratorOkruga(42).generit("Первый", 3, 12);
    }

    private Protokol protokol(String imyaMetoda, Okrug okrug) {
        for (Metod metod : dvigatel.getMetody()) {
            if (metod.getImya().equals(imyaMetoda)) {
                return metod.podschit(okrug);
            }
        }
        throw new IllegalArgumentException("Неизвестный метод");
    }

    @Test
    void sohranitZagruzitSobesedaniye() throws Exception {
        Okrug original = okrug();
        Map<String, Protokol> rezultaty = dvigatel.provestiVse(original);
        Path vremennaja = Files.createTempFile("sobesedaniye", ".json");
        try {
            persistentsiya.sohranit(original, new ArrayList<>(rezultaty.values()), vremennaja);
            Sobesedaniye zagruzhennoe = persistentsiya.zagruzit(vremennaja);
            assertEquals(original, zagruzhennoe.getOkrug());
            assertEquals(rezultaty.size(), zagruzhennoe.getProtokoly().size());
            for (Protokol protokoll : zagruzhennoe.getProtokoly()) {
                Protokol otvet = protokol(protokoll.getImyaMetoda(), zagruzhennoe.getOkrug());
                assertEquals(protokoll, otvet);
            }
        } finally {
            Files.deleteIfExists(vremennaja);
        }
    }

    @Test
    void zapisOkrugaChtenieOkruga() {
        Okrug original = okrug();
        String json = persistentsiya.zapisOkruga(original);
        assertTrue(json.contains("Избиратель"));
        Okrug vosstanovlennoe = persistentsiya.chtenieOkruga(json);
        assertEquals(original, vosstanovlennoe);
        assertNotSame(original, vosstanovlennoe);
    }
}
