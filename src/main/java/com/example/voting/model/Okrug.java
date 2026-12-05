package com.example.voting.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Okrug {

    private final String imya;
    private final List<Kandidat> kandidaty;
    private final List<Izberatel> izberateli;

    public Okrug(String imya, List<Kandidat> kandidaty, List<Izberatel> izberateli) {
        if (kandidaty == null || kandidaty.isEmpty()) {
            throw new IllegalArgumentException("V okruge dolzen byt' hozhe odin kandidat");
        }
        Set<Kandidat> edinstvennyeKandidaty = new HashSet<>(kandidaty);
        if (edinstvennyeKandidaty.size() != kandidaty.size()) {
            throw new IllegalArgumentException("V okruge net dubliruyushchikh kandidatov");
        }
        for (Izberatel izberatel : izberateli) {
            for (Kandidat kandidat : izberatel.getBulleten().getPredpochteniya()) {
                if (!edinstvennyeKandidaty.contains(kandidat)) {
                    throw new IllegalArgumentException(
                            "Bulleten izbiratelya " + izberatel.getImya()
                                    + " soderzhit kandidata " + kandidat.getImya()
                                    + ", ne vkhodyashchego v okrug");
                }
            }
        }
        this.imya = imya;
        this.kandidaty = List.copyOf(kandidaty);
        this.izberateli = List.copyOf(izberateli);
    }

    public String getImya() {
        return imya;
    }

    public List<Kandidat> getKandidaty() {
        return kandidaty;
    }

    public List<Izberatel> getIzberateli() {
        return izberateli;
    }

    public List<Bulleten> getBulleteny() {
        List<Bulleten> bulleteny = new ArrayList<>(izberateli.size());
        for (Izberatel izberatel : izberateli) {
            bulleteny.add(izberatel.getBulleten());
        }
        return List.copyOf(bulleteny);
    }

    public int getChisloBulletenov() {
        return izberateli.size();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Okrug other)) {
            return false;
        }
        return imya.equals(other.imya) && kandidaty.equals(other.kandidaty) && izberateli.equals(other.izberateli);
    }

    @Override
    public int hashCode() {
        return Objects.hash(imya, kandidaty, izberateli);
    }

    @Override
    public String toString() {
        return "Okrug " + imya + ": kandidatov " + kandidaty.size() + ", izbirateley " + izberateli.size();
    }
}
