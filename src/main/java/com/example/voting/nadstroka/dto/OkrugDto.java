package com.example.voting.nadstroka.dto;

import com.example.voting.model.Bulleten;
import com.example.voting.model.Izberatel;
import com.example.voting.model.Kandidat;
import com.example.voting.model.Okrug;

import java.util.ArrayList;
import java.util.List;

public class OkrugDto {

    public String imya;
    public List<String> kandidaty = new ArrayList<>();
    public List<VoterDto> izberateli = new ArrayList<>();

    public static OkrugDto izOkruga(Okrug okrug) {
        OkrugDto dto = new OkrugDto();
        dto.imya = okrug.getImya();
        for (Kandidat kandidat : okrug.getKandidaty()) {
            dto.kandidaty.add(kandidat.getImya());
        }
        for (Izberatel izberatel : okrug.getIzberateli()) {
            VoterDto dtoVoz = new VoterDto();
            dtoVoz.imya = izberatel.getImya();
            for (Kandidat kandidat : izberatel.getBulleten().getPredpochteniya()) {
                dtoVoz.predpochteniya.add(kandidat.getImya());
            }
            dto.izberateli.add(dtoVoz);
        }
        return dto;
    }

    public Okrug vOkrug() {
        List<Kandidat> kandidatyObraz = new ArrayList<>();
        for (String imyaKandidata : kandidaty) {
            kandidatyObraz.add(new Kandidat(imyaKandidata));
        }
        List<Izberatel> izberateliObraz = new ArrayList<>();
        for (VoterDto dtoVoz : izberateli) {
            List<Kandidat> predpochteniya = new ArrayList<>();
            for (String imyaKandidata : dtoVoz.predpochteniya) {
                predpochteniya.add(new Kandidat(imyaKandidata));
            }
            izberateliObraz.add(new Izberatel(dtoVoz.imya, new Bulleten(predpochteniya)));
        }
        return new Okrug(imya, kandidatyObraz, izberateliObraz);
    }
}
