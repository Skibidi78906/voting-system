package com.example.voting.nadstroka;

import com.example.voting.model.Dvigatel;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TurnirTest {

    private final Turnir turnir = new Turnir(new Dvigatel());

    @Test
    void provestiTurnirMezhduMetodami() {
        Map<String, Map<String, Integer>> rezultaty = turnir.provesti(8, 1000, 3, 15);
        assertEquals(5, rezultaty.size());
        for (Map<String, Integer> schet : rezultaty.values()) {
            assertEquals(3, schet.size());
            int summa = schet.values().stream().mapToInt(Integer::intValue).sum();
            assertEquals(8, summa);
        }
    }
}
