package com.example.voting.nadstroka.dto;

import com.example.voting.model.Okrug;
import com.example.voting.model.Protokol;

import java.util.ArrayList;
import java.util.List;

public class SobesedaniyeDto {

    public OkrugDto okrug;
    public List<ProtokolDto> protokoly = new ArrayList<>();

    public static SobesedaniyeDto izSobesedaniya(Okrug okrug, List<Protokol> protokoly) {
        SobesedaniyeDto dto = new SobesedaniyeDto();
        dto.okrug = OkrugDto.izOkruga(okrug);
        for (Protokol protokol : protokoly) {
            dto.protokoly.add(ProtokolDto.izProtokola(protokol));
        }
        return dto;
    }
}
