package com.example.voting.model;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static com.example.voting.model.PervyeShagi.bulleten;
import static com.example.voting.model.PervyeShagi.kandidat;
import static com.example.voting.model.PervyeShagi.okrug;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PeredavaemyjGolosTest {

    private final PeredavaemyjGolos metod = new PeredavaemyjGolos();

    @Test
    void perevodGolosoviPobeda() {
        // 12 бюллетеней, большинство — 7. Первый тур: A=5, B=4, C=3, C исключается,
        // его голоса переходят к A — A набирает 8 и побеждает.
        Protokol protokol = metod.podschit(okrug("Okrug",
                bulleten("A", "B", "C"), bulleten("A", "B", "C"), bulleten("A", "B", "C"),
                bulleten("A", "B", "C"), bulleten("A", "B", "C"),
                bulleten("B", "C", "A"), bulleten("B", "C", "A"),
                bulleten("B", "C", "A"), bulleten("B", "C", "A"),
                bulleten("C", "A", "B"), bulleten("C", "A", "B"), bulleten("C", "A", "B")));

        assertEquals(2, protokol.getTury().size());
        assertEquals(kandidat("A"), protokol.getPobeditel());
        assertEquals(Set.of(kandidat("C")), protokol.getTury().get(0).getIsklyuchyony());
        assertEquals(8, protokol.getTury().get(1).getOchki().get(kandidat("A")));
    }

    @Test
    void istoshennyjeBulleteny() {
        // 7 бюллетеней, большинство — 4. Первый тур: A=3, C=3, B=1.
        // Бюллетень [B] истощается, второй тур A=3, C=3, полная ничья — остается A.
        Protokol protokol = metod.podschit(okrug("Okrug",
                bulleten("A", "B"), bulleten("A", "B"), bulleten("A", "B"),
                bulleten("C", "A", "B"), bulleten("C", "A", "B"), bulleten("C", "A", "B"),
                bulleten("B")));

        assertEquals(kandidat("A"), protokol.getPobeditel());
        assertEquals(3, protokol.getTury().size());
        assertTrue(protokol.getTury().get(1).getOpisanie().contains("истощённых"));
    }

    @Test
    void polnayaNichiyaIsklyucheniy() {
        // Три бюллетеня, максимум 1, большинство — 2. A=B=C=1:
        // исключаются B и C, остается A.
        Protokol protokol = metod.podschit(okrug("Okrug",
                bulleten("A", "B", "C"),
                bulleten("B", "C", "A"),
                bulleten("C", "A", "B")));

        assertEquals(2, protokol.getTury().size());
        assertEquals(Set.of(kandidat("B"), kandidat("C")),
                protokol.getTury().get(0).getIsklyuchyony());
        assertEquals(kandidat("A"), protokol.getPobeditel());
    }

    @Test
    void nulevyeOchkiIsklyuchennyh() {
        // Исключенный кандидат дает 0 в таблице очков: минимум считается
        // уже среди активных, иначе туры с пустым набором зацикливаются.
        Bulleten a = bulleten("A", "B", "C", "D", "E");
        Bulleten b = bulleten("B", "A", "C", "D", "E");
        Bulleten c = bulleten("C", "D", "E", "A", "B");
        Bulleten d = bulleten("D", "E", "A", "B", "C");
        Bulleten e = bulleten("E", "A", "B", "C", "D");
        Protokol protokol = metod.podschit(okrug("Okrug",
                a, a, a, a, a, a, a, a, a, a,
                b, b, b, b, b, b, b, b,
                c, c, c, c, c, c,
                d, d, d, d,
                e, e));

        assertEquals(3, protokol.getTury().size());
        assertEquals(Set.of(kandidat("E")), protokol.getTury().get(0).getIsklyuchyony());
        assertEquals(Set.of(kandidat("D")), protokol.getTury().get(1).getIsklyuchyony());
        assertEquals(kandidat("A"), protokol.getPobeditel());
        assertEquals(16, protokol.getTury().get(2).getOchki().get(kandidat("A")));
    }
}
