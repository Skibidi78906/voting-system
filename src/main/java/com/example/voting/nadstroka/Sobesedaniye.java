package com.example.voting.nadstroka;

import com.example.voting.model.Okrug;
import com.example.voting.model.Protokol;

import java.util.List;

public class Sobesedaniye {

    private final Okrug okrug;
    private final List<Protokol> protokoly;

    public Sobesedaniye(Okrug okrug, List<Protokol> protokoly) {
        this.okrug = okrug;
        this.protokoly = List.copyOf(protokoly);
    }

    public Okrug getOkrug() {
        return okrug;
    }

    public List<Protokol> getProtokoly() {
        return protokoly;
    }
}
