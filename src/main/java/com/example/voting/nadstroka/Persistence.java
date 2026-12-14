package com.example.voting.nadstroka;

import com.example.voting.model.Okrug;
import com.example.voting.model.Protokol;
import com.example.voting.nadstroka.dto.OkrugDto;
import com.example.voting.nadstroka.dto.ProtokolDto;
import com.example.voting.nadstroka.dto.SobesedaniyeDto;
import com.google.gson.Gson;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Persistence {

    private final Gson gson = new Gson();

    public String zapisOkruga(Okrug okrug) {
        return gson.toJson(OkrugDto.izOkruga(okrug));
    }

    public Okrug chtenieOkruga(String json) {
        OkrugDto dto = gson.fromJson(json, OkrugDto.class);
        return dto.vOkrug();
    }

    public String zapisProtokola(Protokol protokol) {
        return gson.toJson(ProtokolDto.izProtokola(protokol));
    }

    public Protokol chtenieProtokola(String json) {
        ProtokolDto dto = gson.fromJson(json, ProtokolDto.class);
        return dto.vProtokol();
    }

    public String zapisSobesedaniya(Okrug okrug, List<Protokol> protokoly) {
        return gson.toJson(SobesedaniyeDto.izSobesedaniya(okrug, protokoly));
    }

    public Sobesedaniye chtenieSobesedaniya(String json) {
        SobesedaniyeDto dto = gson.fromJson(json, SobesedaniyeDto.class);
        if (dto.okrug == null) {
            throw new IllegalArgumentException("Формат JSON не соответствует состоянию голосования");
        }
        List<Protokol> protokoly = new ArrayList<>();
        for (ProtokolDto dtoProtokol : dto.protokoly) {
            protokoly.add(dtoProtokol.vProtokol());
        }
        return new Sobesedaniye(dto.okrug.vOkrug(), protokoly);
    }

    public void sohranit(Okrug okrug, List<Protokol> protokoly, Path path) throws IOException {
        Files.writeString(path, zapisSobesedaniya(okrug, protokoly), StandardCharsets.UTF_8);
    }

    public Sobesedaniye zagruzit(Path path) throws IOException {
        String json = Files.readString(path, StandardCharsets.UTF_8);
        return chtenieSobesedaniya(json);
    }
}
