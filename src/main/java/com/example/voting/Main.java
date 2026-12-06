package com.example.voting;

import com.example.voting.model.Bulleten;
import com.example.voting.model.Dvigatel;
import com.example.voting.model.GeneratorOkruga;
import com.example.voting.model.Izberatel;
import com.example.voting.model.Kandidat;
import com.example.voting.model.MetodKondorsa;
import com.example.voting.model.Okrug;
import com.example.voting.model.Protokol;
import com.example.voting.model.TurResult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    private final Dvigatel dvigatel = new Dvigatel();
    private final Scanner scanner = new Scanner(System.in);

    private Okrug tekushchij;

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        System.out.println("Системы голосования на одних бюллетенях (механика, 2 этап)");
    
        while (true) {
            printMenu();
            String vybor = readLine("Выбор: ").trim();
            switch (vybor) {
                case "1" -> createDistrictManually();
                case "2" -> generateRandomDistrict();
                case "3" -> runAllMethods();
                case "4" -> showComparison();
                case "5" -> showCondorcetParadox();
                case "0" -> {
                    System.out.println("Выход.");
                    return;
                }
                default -> System.out.println("Неизвестный пункт, попробуйте снова.");
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1 - создать округ вручную");
        System.out.println("2 - сгенерировать округ случайно (с посевом)");
        System.out.println("3 - провести голосование по всем методам");
        System.out.println("4 - показать сравнительные результаты победителей");
        System.out.println("5 - демонстрация парадокса Кондорсе");
        System.out.println("0 - выход");
    }

    private void createDistrictManually() {
        try {
            String strokKandidatov = readLine("Кандидаты через запятую (A,B,C): ");
            List<Kandidat> kandidaty = Arrays.stream(strokKandidatov.split(","))
                    .map(String::trim)
                    .filter(chast -> !chast.isEmpty())
                    .map(Kandidat::new)
                    .toList();

            int chisloIzbirateley = readInt("Число избирателей: ");
            if (chisloIzbirateley < 0) {
                System.out.println("Число избирателей не может быть отрицательным.");
                return;
            }

            List<Izberatel> izberateli = new ArrayList<>();
            for (int i = 1; i <= chisloIzbirateley; i++) {
                String strokRanga = readLine("Ранговое предпочтение избирателя " + i
                        + " (A>B>C): ");
                List<Kandidat> predpochteniya = Arrays.stream(strokRanga.split("[>,]"))
                        .map(String::trim)
                        .filter(chast -> !chast.isEmpty())
                        .map(Kandidat::new)
                        .toList();
                izberateli.add(new Izberatel("Избиратель " + i, new Bulleten(predpochteniya)));
            }

            tekushchij = new Okrug("Ручной округ", kandidaty, izberateli);
            System.out.println("Округ создан: " + tekushchij);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка ввода: " + e.getMessage());
        }
    }

    private void generateRandomDistrict() {
        try {
            long semya = readLong("Посев случайности: ");
            int chisloKandidatov = readInt("Число кандидатов (1-26): ");
            int chisloIzbirateley = readInt("Число избирателей: ");

            GeneratorOkruga generator = new GeneratorOkruga(semya);
            tekushchij = generator.generit("Случайный округ", chisloKandidatov, chisloIzbirateley);
            System.out.println("Округ создан из посева " + semya + ": " + tekushchij);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка ввода: " + e.getMessage());
        }
    }

    private void runAllMethods() {
        if (tekushchij == null) {
            System.out.println("Сначала создайте округ (пункт 1 или 2).");
            return;
        }
        System.out.println();
        System.out.println("Округ: " + tekushchij.getImya());
        Map<String, Protokol> rezultaty = dvigatel.provestiVse(tekushchij);
        for (Protokol protokol : rezultaty.values()) {
            printProtocol(protokol);
        }
    }

    private void showComparison() {
        if (tekushchij == null) {
            System.out.println("Сначала создайте округ (пункт 1 или 2).");
            return;
        }
        System.out.println();
        System.out.println("Сравнительные результаты (один набор бюллетеней, разные методы):");
        Map<String, Protokol> rezultaty = dvigatel.provestiVse(tekushchij);
        for (Map.Entry<String, Protokol> entry : rezultaty.entrySet()) {
            Kandidat pobeditel = entry.getValue().getPobeditel();
            System.out.println(entry.getKey() + " - "
                    + (pobeditel != null ? pobeditel.getImya() : "нет победителя")
                    + ", туров " + entry.getValue().getTury().size());
        }
        System.out.println("Различных победителей: "
                + rezultaty.values().stream()
                        .map(Protokol::getPobeditel)
                        .distinct()
                        .count());
    }

    private void showCondorcetParadox() {
        Kandidat a = new Kandidat("A");
        Kandidat b = new Kandidat("B");
        Kandidat c = new Kandidat("C");
        Okrug okrug = new Okrug(
                "Парадокс Кондорсе",
                List.of(a, b, c),
                List.of(
                        new Izberatel("Избиратель 1", new Bulleten(List.of(a, b, c))),
                        new Izberatel("Избиратель 2", new Bulleten(List.of(b, c, a))),
                        new Izberatel("Избиратель 3", new Bulleten(List.of(c, a, b)))));

        System.out.println();
        System.out.println("Демонстрация парадокса Кондорсе:");
        printProtocol(dvigatel.provesti(new MetodKondorsa(), okrug));
    }

    private void printProtocol(Protokol protokol) {
        System.out.println();
        System.out.println("- " + protokol.getImyaMetoda() + " -");
        for (TurResult tur : protokol.getTury()) {
            System.out.println(tur.getOpisanie());
            System.out.print("  очки: ");
            tur.getOchki().forEach((kandidat, ochki) ->
                    System.out.print(kandidat.getImya() + "=" + ochki + " "));
            System.out.println();
            if (!tur.getIsklyuchyony().isEmpty()) {
                System.out.println("  исключены: " + tur.getIsklyuchyony());
            }
            if (tur.getPobeditel() != null) {
                System.out.println("  победитель: " + tur.getPobeditel().getImya());
            }
        }
    }

    private String readLine(String prityazhenie) {
        System.out.print(prityazhenie);
        return scanner.nextLine();
    }

    private int readInt(String prityazhenie) {
        while (true) {
            System.out.print(prityazhenie);
            if (scanner.hasNextInt()) {
                return scanner.nextInt();
            }
            System.out.println("Ожидается число.");
            scanner.nextLine();
        }
    }

    private long readLong(String prityazhenie) {
        while (true) {
            System.out.print(prityazhenie);
            if (scanner.hasNextLong()) {
                return scanner.nextLong();
            }
            System.out.println("Ожидается число.");
            scanner.nextLine();
        }
    }
}
