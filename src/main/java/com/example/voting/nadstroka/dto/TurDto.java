package com.example.voting.nadstroka.dto;

import com.example.voting.model.Kandidat;
import com.example.voting.model.TurResult;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TurDto {

    public int numerTura;
    public Map<String, Integer> ochki = new LinkedHashMap<>();
    public List<String> isklyuchyony = new ArrayList<>();
    public List<String> prodolzhayushie = new ArrayList<>();
    public String pobeditel;
    public String opisanie;

    public static TurDto izTura(TurResult tur) {
        TurDto dto = new TurDto();
        dto.numerTura = tur.getNumerTura();
        for (Map.Entry<Kandidat, Integer> entry : tur.getOchki().entrySet()) {
            dto.ochki.put(entry.getKey().getImya(), entry.getValue());
        }
        for (Kandidat kandidat : tur.getIsklyuchyony()) {
            dto.isklyuchyony.add(kandidat.getImya());
        }
        for (Kandidat kandidat : tur.getProdolzhayushie()) {
            dto.prodolzhayushie.add(kandidat.getImya());
        }
        if (tur.getPobeditel() != null) {
            dto.pobeditel = tur.getPobeditel().getImya();
        }
        dto.opisanie = tur.getOpisanie();
        return dto;
    }

    public TurResult vTur() {
        Map<Kandidat, Integer> ochkiObraz = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : ochki.entrySet()) {
            ochkiObraz.put(new Kandidat(entry.getKey()), entry.getValue());
        }
        Set<Kandidat> isklyuchyonyObraz = new LinkedHashSet<>();
        for (String imya : isklyuchyony) {
            isklyuchyonyObraz.add(new Kandidat(imya));
        }
        Set<Kandidat> prodolzhayushieObraz = new LinkedHashSet<>();
        for (String imya : prodolzhayushie) {
            prodolzhayushieObraz.add(new Kandidat(imya));
        }
        Kandidat pobeditelObraz = pobeditel != null ? new Kandidat(pobeditel) : null;
        return new TurResult(numerTura, ochkiObraz, isklyuchyonyObraz,
                prodolzhayushieObraz, pobeditelObraz, opisanie);
    }
}
