package com.example.voting.model;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

final class PervyeShagi {

    private PervyeShagi() {
    }

    static Kandidat kandidat(String imya) {
        return new Kandidat(imya);
    }

    static Bulleten bulleten(String... imena) {
        List<Kandidat> predpochteniya = Arrays.stream(imena).map(PervyeShagi::kandidat).toList();
        return new Bulleten(predpochteniya);
    }

    static Izberatel izberatel(int nomer, Bulleten bulleten) {
        return new Izberatel("Izberatel' " + nomer, bulleten);
    }

    static List<Izberatel> izberateli(Bulleten... bulleteny) {
        return IntStream.range(0, bulleteny.length)
                .mapToObj(i -> izberatel(i + 1, bulleteny[i]))
                .toList();
    }

    static Okrug okrug(String imya, Bulleten... bulleteny) {
        List<Kandidat> kandidaty = Arrays.stream(bulleteny)
                .flatMap(bulleten -> bulleten.getPredpochteniya().stream())
                .distinct()
                .toList();
        return new Okrug(imya, kandidaty, izberateli(bulleteny));
    }
}
