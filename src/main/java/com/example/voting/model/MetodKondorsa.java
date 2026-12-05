package com.example.voting.model;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MetodKondorsa implements Metod {

    @Override
    public String getImya() {
        return "Metod Kondorsa";
    }

    @Override
    public Protokol podschit(Okrug okrug) {
        List<Kandidat> kandidaty = okrug.getKandidaty();
        int vsego = okrug.getChisloBulletenov();
        int chisloKandidatov = kandidaty.size();

        Map<Kandidat, Integer> pobedy = new LinkedHashMap<>();
        Map<Kandidat, Set<Kandidat>> pobezhdaet = new HashMap<>();
        for (Kandidat kandidat : kandidaty) {
            pobedy.put(kandidat, 0);
            pobezhdaet.put(kandidat, new LinkedHashSet<>());
        }

        Map<Kandidat, Map<Kandidat, Integer>> paraVpar = new LinkedHashMap<>();
        for (Kandidat kandidat : kandidaty) {
            Map<Kandidat, Integer> soperniki = new LinkedHashMap<>();
            for (Kandidat sopernik : kandidaty) {
                soperniki.put(sopernik, 0);
            }
            paraVpar.put(kandidat, soperniki);
        }
        for (Bulleten bulleten : okrug.getBulleteny()) {
            for (Kandidat a : kandidaty) {
                for (Kandidat b : kandidaty) {
                    if (a.equals(b)) {
                        continue;
                    }
                    int rangA = bulleten.rang(a);
                    int rangB = bulleten.rang(b);
                    if (rangA >= 0 && (rangB < 0 || rangA < rangB)) {
                        paraVpar.get(a).merge(b, 1, Integer::sum);
                    }
                }
            }
        }

        for (Kandidat a : kandidaty) {
            for (Kandidat b : kandidaty) {
                if (a.equals(b)) {
                    continue;
                }
                if (paraVpar.get(a).get(b) > vsego / 2) {
                    pobedy.merge(a, 1, Integer::sum);
                    pobezhdaet.get(a).add(b);
                }
            }
        }

        Kandidat pobeditel = null;
        for (Kandidat kandidat : kandidaty) {
            if (pobedy.get(kandidat) == chisloKandidatov - 1) {
                pobeditel = kandidat;
                break;
            }
        }

        String opisanie;
        if (pobeditel != null) {
            opisanie = "Pobeditel' Kondorsa: " + pobeditel.getImya() + " (pobezhdaet vsekh poropno)";
        } else {
            List<Kandidat> tsirkl = nakhoditTsirkl(pobezhdaet, kandidaty);
            opisanie = tsirkl != null
                    ? "Paradoks Kondorsa: tsirkl " + opisTsirkla(tsirkl) + ", pobeditelya net"
                    : "Net pobeditelya Kondorsa: net kandidata, pobezhdayushchego vsekh poropno";
        }

        Set<Kandidat> prodolzhayushie = new LinkedHashSet<>(kandidaty);
        TurResult tur = new TurResult(1, pobedy, Set.of(), prodolzhayushie, pobeditel, opisanie);
        return new Protokol(getImya(), List.of(tur), pobeditel);
    }

    private static List<Kandidat> nakhoditTsirkl(Map<Kandidat, Set<Kandidat>> pobezhdaet,
                                                List<Kandidat> kandidaty) {
        Set<Kandidat> poseshchennye = new HashSet<>();
        Set<Kandidat> naPuti = new HashSet<>();
        Deque<Kandidat> put = new ArrayDeque<>();
        for (Kandidat nachalo : kandidaty) {
            if (obkhod(nachalo, pobezhdaet, poseshchennye, naPuti, put)) {
                return List.copyOf(put);
            }
        }
        return null;
    }

    private static boolean obkhod(Kandidat tekushchiy,
                                  Map<Kandidat, Set<Kandidat>> pobezhdaet,
                                  Set<Kandidat> poseshchennye,
                                  Set<Kandidat> naPuti,
                                  Deque<Kandidat> put) {
        if (naPuti.contains(tekushchiy)) {
            put.addLast(tekushchiy);
            return true;
        }
        if (!poseshchennye.add(tekushchiy)) {
            return false;
        }
        put.addLast(tekushchiy);
        naPuti.add(tekushchiy);
        for (Kandidat dalshe : pobezhdaet.get(tekushchiy)) {
            if (obkhod(dalshe, pobezhdaet, poseshchennye, naPuti, put)) {
                return true;
            }
        }
        put.removeLast();
        naPuti.remove(tekushchiy);
        return false;
    }

    private static String opisTsirkla(List<Kandidat> tsirkl) {
        StringBuilder tekst = new StringBuilder();
        for (int i = 0; i < tsirkl.size(); i++) {
            if (i > 0) {
                tekst.append(" > ");
            }
            tekst.append(tsirkl.get(i).getImya());
        }
        return tekst.toString();
    }
}
