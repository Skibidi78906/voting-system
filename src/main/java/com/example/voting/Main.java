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
        System.out.println("Sistemy glasovaniya na odnykh bulletenov (mekhanika, 2 etap)");
        System.out.println("================================================");
        while (true) {
            printMenu();
            String vybor = readLine("Vybor: ").trim();
            switch (vybor) {
                case "1" -> createDistrictManually();
                case "2" -> generateRandomDistrict();
                case "3" -> runAllMethods();
                case "4" -> showComparison();
                case "5" -> showCondorcetParadox();
                case "0" -> {
                    System.out.println("Vykhod.");
                    return;
                }
                default -> System.out.println("Neizvestnyi puntik, poprobuyte snova.");
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1 - sostvorit' okrug ruchno");
        System.out.println("2 - sgenerirovat' okrug sluchaino (s sem'ej)");
        System.out.println("3 - provesti glasovanie po vsem metodam");
        System.out.println("4 - pokazat' sravnitel'nye rezul'taty pobediteley");
        System.out.println("5 - demonstratsiya paradoksa Kondorsa");
        System.out.println("0 - vykhod");
    }

    private void createDistrictManually() {
        try {
            String strokKandidatov = readLine("Kandidati cherez zapechatku (A,B,C): ");
            List<Kandidat> kandidaty = Arrays.stream(strokKandidatov.split(","))
                    .map(String::trim)
                    .filter(chast -> !chast.isEmpty())
                    .map(Kandidat::new)
                    .toList();

            int chisloIzbirateley = readInt("Chislo izbirateley: ");
            if (chisloIzbirateley < 0) {
                System.out.println("Chislo izbirateley ne mojet byt' otrisatsel'nym.");
                return;
            }

            List<Izberatel> izberateli = new ArrayList<>();
            for (int i = 1; i <= chisloIzbirateley; i++) {
                String strokRanga = readLine("Rangovo predpochtenie izbiratelya " + i
                        + " (A>B>C): ");
                List<Kandidat> predpochteniya = Arrays.stream(strokRanga.split("[>,]"))
                        .map(String::trim)
                        .filter(chast -> !chast.isEmpty())
                        .map(Kandidat::new)
                        .toList();
                izberateli.add(new Izberatel("Izberatel' " + i, new Bulleten(predpochteniya)));
            }

            tekushchij = new Okrug("Ruchnoy okrug", kandidaty, izberateli);
            System.out.println("Okrug sostvoren: " + tekushchij);
        } catch (IllegalArgumentException e) {
            System.out.println("Oshibka vvoda: " + e.getMessage());
        }
    }

    private void generateRandomDistrict() {
        try {
            long semya = readLong("Sem'a sluchainosti: ");
            int chisloKandidatov = readInt("Chislo kandidatov (1-26): ");
            int chisloIzbirateley = readInt("Chislo izbirateley: ");

            GeneratorOkruga generator = new GeneratorOkruga(semya);
            tekushchij = generator.generit("Sluchainy okrug", chisloKandidatov, chisloIzbirateley);
            System.out.println("Okrug sostvoren iz sem'i " + semya + ": " + tekushchij);
        } catch (IllegalArgumentException e) {
            System.out.println("Oshibka vvoda: " + e.getMessage());
        }
    }

    private void runAllMethods() {
        if (tekushchij == null) {
            System.out.println("Snachala sostvorite okrug (puntik 1 ili 2).");
            return;
        }
        System.out.println();
        System.out.println("Okrug: " + tekushchij.getImya());
        Map<String, Protokol> rezultaty = dvigatel.provestiVse(tekushchij);
        for (Protokol protokol : rezultaty.values()) {
            printProtocol(protokol);
        }
    }

    private void showComparison() {
        if (tekushchij == null) {
            System.out.println("Snachala sostvorite okrug (puntik 1 ili 2).");
            return;
        }
        System.out.println();
        System.out.println("Sravnitel'nye rezul'taty (odin nabor bulletenov, raznye metody):");
        Map<String, Protokol> rezultaty = dvigatel.provestiVse(tekushchij);
        for (Map.Entry<String, Protokol> entry : rezultaty.entrySet()) {
            Kandidat pobeditel = entry.getValue().getPobeditel();
            System.out.println(entry.getKey() + " - "
                    + (pobeditel != null ? pobeditel.getImya() : "net pobeditelya")
                    + ", turov " + entry.getValue().getTury().size());
        }
        System.out.println("Razlichnyh pobediteley: "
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
                "Paradoks Kondorsa",
                List.of(a, b, c),
                List.of(
                        new Izberatel("Izberatel' 1", new Bulleten(List.of(a, b, c))),
                        new Izberatel("Izberatel' 2", new Bulleten(List.of(b, c, a))),
                        new Izberatel("Izberatel' 3", new Bulleten(List.of(c, a, b)))));

        System.out.println();
        System.out.println("Demonstratsiya paradoksa Kondorsa:");
        printProtocol(dvigatel.provesti(new MetodKondorsa(), okrug));
    }

    private void printProtocol(Protokol protokol) {
        System.out.println();
        System.out.println("- " + protokol.getImyaMetoda() + " -");
        for (TurResult tur : protokol.getTury()) {
            System.out.println(tur.getOpisanie());
            System.out.print("  ochki: ");
            tur.getOchki().forEach((kandidat, ochki) ->
                    System.out.print(kandidat.getImya() + "=" + ochki + " "));
            System.out.println();
            if (!tur.getIsklyuchyony().isEmpty()) {
                System.out.println("  isklyuchyony: " + tur.getIsklyuchyony());
            }
            if (tur.getPobeditel() != null) {
                System.out.println("  pobeditel': " + tur.getPobeditel().getImya());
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
            System.out.println("Ozhidayetsya chislo.");
            scanner.nextLine();
        }
    }

    private long readLong(String prityazhenie) {
        while (true) {
            System.out.print(prityazhenie);
            if (scanner.hasNextLong()) {
                return scanner.nextLong();
            }
            System.out.println("Ozhidayetsya chislo.");
            scanner.nextLine();
        }
    }
}
