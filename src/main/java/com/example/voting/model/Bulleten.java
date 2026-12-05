package com.example.voting.model;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Bulleten {

    private final List<Kandidat> predpochteniya;

    public Bulleten(List<Kandidat> predpochteniya) {
        if (predpochteniya == null || predpochteniya.isEmpty()) {
            throw new IllegalArgumentException("Bulleten ne mojet byt' pustym");
        }
        Set<Kandidat> edinstvennye = new HashSet<>(predpochteniya);
        if (edinstvennye.size() != predpochteniya.size()) {
            throw new IllegalArgumentException("V bulletene net dubliruyushchikh kandidatov");
        }
        this.predpochteniya = List.copyOf(predpochteniya);
    }

    public List<Kandidat> getPredpochteniya() {
        return predpochteniya;
    }

    public int rang(Kandidat kandidat) {
        return predpochteniya.indexOf(kandidat);
    }

    public boolean predpochaet(Kandidat a, Kandidat b) {
        return rang(a) < rang(b);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Bulleten other)) {
            return false;
        }
        return predpochteniya.equals(other.predpochteniya);
    }

    @Override
    public int hashCode() {
        return Objects.hash(predpochteniya);
    }

    @Override
    public String toString() {
        return String.join(" > ", predpochteniya.stream().map(Kandidat::getImya).toList());
    }
}
