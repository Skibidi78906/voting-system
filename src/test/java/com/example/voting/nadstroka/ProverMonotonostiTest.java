package com.example.voting.nadstroka;

import com.example.voting.model.Dvigatel;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProverMonotonostiTest {

    private final ProverMonotonosti prover = new ProverMonotonosti(new Dvigatel());

    @Test
    void proveritiMonotonostPoVsemMetodam() {
        Map<String, Integer> narusheniya = prover.proveriti(20, 99);
        assertEquals(5, narusheniya.size());
        for (Map.Entry<String, Integer> entry : narusheniya.entrySet()) {
            assertTrue(entry.getValue() >= 0, "Число нарушений не может быть отрицательным");
        }
    }
}
