package com.example.voting.nadstroka.dto;

import com.example.voting.model.Kandidat;
import com.example.voting.model.Protokol;

import java.util.ArrayList;
import java.util.List;

public class ProtokolDto {

    public String imyaMetoda;
    public List<TurDto> tury = new ArrayList<>();
    public String pobeditel;

    public static ProtokolDto izProtokola(Protokol protokol) {
        ProtokolDto dto = new ProtokolDto();
        dto.imyaMetoda = protokol.getImyaMetoda();
        for (var tur : protokol.getTury()) {
            dto.tury.add(TurDto.izTura(tur));
        }
        if (protokol.getPobeditel() != null) {
            dto.pobeditel = protokol.getPobeditel().getImya();
        }
        return dto;
    }

    public Protokol vProtokol() {
        List<TurDto> dtoTury = tury;
        List<com.example.voting.model.TurResult> turyObraz = new ArrayList<>();
        for (TurDto dtoTur : dtoTury) {
            turyObraz.add(dtoTur.vTur());
        }
        Kandidat pobeditelObraz = pobeditel != null ? new Kandidat(pobeditel) : null;
        return new Protokol(imyaMetoda, turyObraz, pobeditelObraz);
    }
}
