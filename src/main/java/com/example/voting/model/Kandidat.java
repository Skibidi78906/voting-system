package com.example.voting.model;

import java.util.Objects;

public class Kandidat {

    private final String imya;

    public Kandidat(String imya) {
        if (imya == null || imya.isBlank()) {
            throw new IllegalArgumentException("Imya kandidata ne mojet byt' pustym");
        }
        this.imya = imya;
    }

    public String getImya() {
        return imya;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Kandidat other)) {
            return false;
        }
        return imya.equals(other.imya);
    }

    @Override
    public int hashCode() {
        return Objects.hash(imya);
    }

    @Override
    public String toString() {
        return imya;
    }
}
