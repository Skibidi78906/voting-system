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
import com.example.voting.nadstroka.GeneratorRaspredeleniya;
import com.example.voting.nadstroka.ParallelnoIshesh;
import com.example.voting.nadstroka.Persistence;
import com.example.voting.nadstroka.ProverMonotonosti;
import com.example.voting.nadstroka.Sobesedaniye;
import com.example.voting.nadstroka.Turnir;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    private final Dvigatel dvigatel = new Dvigatel();
    private final Persistence persistentsiya = new Persistence();
    private final Scanner scanner = new Scanner(System.in);

    private Okrug tekushchij;

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        System.out.println("Системы голосования на одних бюллетенях (2 этап: механика, 3 этап: надстройка)");

        while (true) {
            printMenu();
            String vybor = readLine("Выбор: ").trim();
            switch (vybor) {
                case "1" -> createDistrictManually();
                case "2" -> generateRandomDistrict();
                case "3" -> runAllMethods();
                case "4" -> showComparison();
                case "5" -> showCondorcetParadox();
                case "6" -> generateWithDistribution();
                case "7" -> saveToFile();
                case "8" -> loadFromFile();
                case "9" -> runTournament();
                case "10" -> runParallelSearch();
                case "11" -> runMonotonicityCheck();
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
        System.out.println("6 - сгенерировать округ с распределением предпочтений");
        System.out.println("7 - сохранить округ и протоколы в файл JSON");
        System.out.println("8 - загрузить состояние из файла JSON и повторить");
        System.out.println("9 - провести турнир методов");
        System.out.println("10 - параллельный поиск набора с максимальным расхождением");
        System.out.println("11 - проверка методов на монотонность");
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
            System.out.println("Сначала создайте округ (пункт 1, 2 или 6).");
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
            System.out.println("Сначала создайте округ (пункт 1, 2 или 6).");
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

    private void generateWithDistribution() {
        try {
            System.out.println("Тип распределения: 1 - равномерный, 2 - сгущённый, 3 - обрезанный");
            int tip = readInt("Тип: ");
            GeneratorRaspredeleniya.TipRaspredeleniya tipRaspredeleniya;
            switch (tip) {
                case 1 -> tipRaspredeleniya = GeneratorRaspredeleniya.TipRaspredeleniya.RAVNOMERNYJ;
                case 2 -> tipRaspredeleniya = GeneratorRaspredeleniya.TipRaspredeleniya.SGUSHONNYJ;
                case 3 -> tipRaspredeleniya = GeneratorRaspredeleniya.TipRaspredeleniya.OBREZHNYJ;
                default -> {
                    System.out.println("Неизвестный тип.");
                    return;
                }
            }
            long semya = readLong("Посев случайности: ");
            int chisloKandidatov = readInt("Число кандидатов (1-26): ");
            int chisloIzbirateley = readInt("Число избирателей: ");

            GeneratorRaspredeleniya generator = new GeneratorRaspredeleniya(semya, tipRaspredeleniya);
            tekushchij = generator.generit("Округ с распределением", chisloKandidatov, chisloIzbirateley);
            System.out.println("Округ создан из посева " + semya + ": " + tekushchij);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка ввода: " + e.getMessage());
        }
    }

    private void saveToFile() {
        if (tekushchij == null) {
            System.out.println("Сначала создайте округ (пункт 1, 2 или 6).");
            return;
        }
        try {
            String imyaFajla = readLine("Имя файла для сохранения (state.json): ");
            if (imyaFajla.isBlank()) {
                imyaFajla = "state.json";
            }
            Map<String, Protokol> rezultaty = dvigatel.provestiVse(tekushchij);
            persistentsiya.sohranit(tekushchij, new ArrayList<>(rezultaty.values()),
                    Paths.get(imyaFajla));
            System.out.println("Состояние сохранено в файл " + imyaFajla);
        } catch (IOException e) {
            System.out.println("Ошибка файла: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        try {
            String imyaFajla = readLine("Имя файла для загрузки: ");
            Sobesedaniye sobesedaniye = persistentsiya.zagruzit(Paths.get(imyaFajla));
            tekushchij = sobesedaniye.getOkrug();
            System.out.println("Загружено: " + tekushchij);
            Map<String, Protokol> rezultaty = dvigatel.provestiVse(tekushchij);
            for (Protokol protokol : rezultaty.values()) {
                printProtocol(protokol);
            }
            boolean tozhaPozitsiya = true;
            List<Protokol> staryje = sobesedaniye.getProtokoly();
            List<Protokol> novyje = new ArrayList<>(rezultaty.values());
            for (int i = 0; i < staryje.size(); i++) {
                if (!staryje.get(i).equals(novyje.get(i))) {
                    tozhaPozitsiya = false;
                    break;
                }
            }
            System.out.println("Повтор партии из журнала даёт ту же позицию: " + tozhaPozitsiya);
        } catch (IOException e) {
            System.out.println("Ошибка файла: " + e.getMessage());
        }
    }

    private void runTournament() {
        try {
            int chisloOkrugov = readInt("Число округов в турнире: ");
            long semya = readLong("Начальный посев: ");
            int chisloKandidatov = readInt("Число кандидатов (1-26): ");
            int chisloIzbirateley = readInt("Число избирателей: ");

            Map<String, Map<String, Integer>> rezultaty = new Turnir(dvigatel)
                    .provesti(chisloOkrugov, semya, chisloKandidatov, chisloIzbirateley);
            System.out.println();
            System.out.println("Результаты турнира (число побед кандидата по методам):");
            for (Map.Entry<String, Map<String, Integer>> entry : rezultaty.entrySet()) {
                System.out.print(entry.getKey() + ": ");
                entry.getValue().forEach((kandidat, schet) ->
                        System.out.print(kandidat + "=" + schet + " "));
                System.out.println();
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка ввода: " + e.getMessage());
        }
    }

    private void runParallelSearch() {
        try {
            int chisloKandidatov = readInt("Число кандидатов (1-26): ");
            int chisloIzbirateley = readInt("Число избирателей: ");
            long semya = readLong("Начальный посев: ");
            int chisloPereborov = readInt("Число переборов: ");
            int chisloPotokov = readInt("Число потоков: ");

            Okrug luchshij = new ParallelnoIshesh(dvigatel).naidetNabor(
                    chisloKandidatov, chisloIzbirateley, semya, chisloPereborov, chisloPotokov);
            int razlichie = (int) dvigatel.provestiVse(luchshij).values().stream()
                    .map(Protokol::getPobeditel)
                    .distinct()
                    .count();
            System.out.println();
            System.out.println("Лучший набор бюллетеней найден, расхождение методов: " + razlichie);
            System.out.println(luchshij);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка ввода: " + e.getMessage());
        }
    }

    private void runMonotonicityCheck() {
        try {
            int chisloIspytanij = readInt("Число испытаний: ");
            long semya = readLong("Посев случайности: ");

            Map<String, Integer> narusheniya = new ProverMonotonosti(dvigatel).proveriti(chisloIspytanij, semya);
            System.out.println();
            System.out.println("Нарушения монотонности по методам:");
            narusheniya.forEach((metod, schet) ->
                    System.out.println(metod + ": " + schet));
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка ввода: " + e.getMessage());
        }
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
                int result = scanner.nextInt();
                scanner.nextLine();
                return result;
            }
            System.out.println("Ожидается число.");
            scanner.nextLine();
        }
    }

    private long readLong(String prityazhenie) {
        while (true) {
            System.out.print(prityazhenie);
            if (scanner.hasNextLong()) {
                long result = scanner.nextLong();
                scanner.nextLine();
                return result;
            }
            System.out.println("Ожидается число.");
            scanner.nextLine();
        }
    }
}
