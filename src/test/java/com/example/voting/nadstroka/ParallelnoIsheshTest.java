package com.example.voting.nadstroka;

import com.example.voting.model.Dvigatel;
import com.example.voting.model.Okrug;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ParallelnoIsheshTest {

    private final ParallelnoIshesh ishesh = new ParallelnoIshesh(new Dvigatel());

    @Test
    void naidetNaborNaiboleeRazlichnyj() {
        Okrug luchshij = ishesh.naidetNabor(3, 10, 1000, 40, 2);
        assertNotNull(luchshij);
        assertEquals(3, luchshij.getKandidaty().size());
        assertEquals(10, luchshij.getIzberateli().size());
    }

    @Test
    void parallelnyiIPostochnyiDavaatOdnoReshenie() {
        Okrug potochnyi = ishesh.naidetNabor(3, 8, 500, 20, 4);
        Okrug ocherednyi = ishesh.naidetNabor(3, 8, 500, 20, 1);
        assertEquals(ocherednyi.getIzberateli(), potochnyi.getIzberateli());
    }
}
