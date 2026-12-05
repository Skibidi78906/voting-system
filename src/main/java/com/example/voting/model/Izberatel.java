package com.example.voting.model;

import java.util.Objects;

public class Izberatel {

    private final String imya;
    private final Bulleten bulleten;

    public Izberatel(String imya, Bulleten bulleten) {
        if (imya == null || imya.isBlank()) {
            throw new IllegalArgumentException("Imya izbiratelya ne mojet byt' pustym");
        }
        this.imya = imya;
        this.bulleten = bulleten;
    }

    public String getImya() {
        return imya;
    }

    public Bulleten getBulleten() {
        return bulleten;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Izberatel other)) {
            return false;
        }
        return imya.equals(other.imya) && bulleten.equals(other.bulleten);
    }

    @Override
    public int hashCode() {
        return Objects.hash(imya, bulleten);
    }

    @Override
    public String toString() {
        return imya + " [" + bulleten + "]";
    }
}
