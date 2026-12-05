package com.example.voting.model;

import org.junit.jupiter.api.Test;

import static com.example.voting.model.PervyeShagi.bulleten;
import static com.example.voting.model.PervyeShagi.izberatel;
import static org.junit.jupiter.api.Assertions.assertEquals;

class IzberatelTest {

    @Test
    void izberatelSoderzhitBulleten() {
        Izberatel izberatel = izberatel(1, bulleten("A", "B"));
        assertEquals("Izberatel' 1", izberatel.getImya());
        assertEquals(bulleten("A", "B"), izberatel.getBulleten());
    }
}
