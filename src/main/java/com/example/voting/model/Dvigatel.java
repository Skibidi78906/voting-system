package com.example.voting.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Dvigatel {

    private final List<Metod> metodoy;

    public Dvigatel() {
        this(List.of(
                new OtnositelnoeBolshinstvo(),
                new DvaTura(),
                new MetodBorda(),
                new MetodKondorsa(),
                new PeredavaemyjGolos()));
    }

    public Dvigatel(List<Metod> metodoy) {
        this.metodoy = List.copyOf(metodoy);
    }

    public Protokol provesti(Metod metod, Okrug okrug) {
        return metod.podschit(okrug);
    }

    public SravnitelnayaTablica provestiVse(Okrug okrug) {
        Map<String, Protokol> rezultaty = new LinkedHashMap<>();
        for (Metod metod : metodoy) {
            rezultaty.put(metod.getImya(), metod.podschit(okrug));
        }
        return new SravnitelnayaTablica(rezultaty);
    }

    public List<Metod> getMetody() {
        return metodoy;
    }
}
