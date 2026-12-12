package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * ВРЕМЕННАЯ заглушка под роль B.
 * In-memory список + сид-данные, чтобы окно сразу показывало строки и реагировало.
 * Сигнатуры — строго из контракта. Роль B заменит реализацию, не трогая окно.
 */
public class SimShopModel {

    private static final Map<String, Integer> PRICES = Map.of(
            "Безлим",  1200,
            "Смарт",    750,
            "Мини",     450,
            "Максимум", 2000
    );

    private final List<SimSale> sales = new ArrayList<>();

    public SimShopModel() {
        seed();
    }

    // ==================== контракт ====================

    public List<SimSale> filtered(String tariff, String nameQuery) {
        String t = tariff == null ? "" : tariff.trim();
        String q = nameQuery == null ? "" : nameQuery.trim().toLowerCase(Locale.ROOT);
        List<SimSale> out = new ArrayList<>();
        for (SimSale s : sales) {
            if (!t.isEmpty() && !t.equals(s.tariff())) continue;
            if (!q.isEmpty() && (s.fullName() == null
                    || !s.fullName().toLowerCase(Locale.ROOT).contains(q))) continue;
            out.add(s);
        }
        out.sort(Comparator
                .comparing(SimSale::date, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(s -> s.fullName() == null ? "" : s.fullName()));
        return out;
    }

    public String tryAdd(String fullName,
                         String series,
                         String number,
                         String code,
                         String phone,
                         String dateText,
                         String tariff) {
        if (fullName == null || fullName.isBlank()) return "Поле «ФИО»: обязательное";
        if (series   == null || series.isBlank())   return "Поле «Серия»: обязательное";
        if (number   == null || number.isBlank())   return "Поле «Номер»: обязательное";
        if (code     == null || code.isBlank())     return "Поле «Код»: обязательное";
        if (phone    == null || phone.isBlank())    return "Поле «Телефон»: обязательное";
        if (tariff   == null || tariff.isBlank())   return "Поле «Тариф»: обязательное";

        LocalDate date;
        try {
            date = LocalDate.parse(dateText);
        } catch (Exception e) {
            return "Поле «Дата»: неверный формат";
        }

        sales.add(new SimSale(
                date,
                fullName.trim(),
                series.trim(),
                number.trim(),
                code.trim(),
                phone.trim(),
                tariff.trim(),
                PRICES.getOrDefault(tariff.trim(), 0)
        ));
        return null;
    }

    public int countPeriod(List<SimSale> list, String period) {
        LocalDate now = LocalDate.now();
        LocalDate cutoff = switch (period == null ? "" : period) {
            case "День"   -> now.minusDays(1);
            case "Неделя" -> now.minusDays(7);
            case "Месяц"  -> now.minusDays(30);
            case "Год"    -> now.minusDays(365);
            default       -> now.minusYears(100);
        };
        int n = 0;
        for (SimSale s : list) if (s.date() != null && !s.date().isBefore(cutoff)) n++;
        return n;
    }

    public int revenue(List<SimSale> list) {
        int sum = 0;
        for (SimSale s : list) sum += s.price();
        return sum;
    }

    public String average(List<SimSale> list) {
        if (list == null || list.isEmpty()) return "—";
        return String.format(Locale.ROOT, "%.2f", (double) revenue(list) / list.size());
    }

    public int revenueByTariff(List<SimSale> list, String tariff) {
        String t = tariff == null ? "" : tariff.trim();
        int sum = 0;
        for (SimSale s : list) {
            if (t.isEmpty() || t.equals(s.tariff())) sum += s.price();
        }
        return sum;
    }

    public List<String> top3(List<SimSale> list) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (SimSale s : list) counts.merge(s.tariff(), 1, Integer::sum);

        List<Map.Entry<String, Integer>> ordered = new ArrayList<>(counts.entrySet());
        ordered.sort(Map.Entry.<String, Integer>comparingByValue().reversed()
                .thenComparing(Map.Entry.comparingByKey()));

        List<String> result = new ArrayList<>();
        for (int i = 0; i < Math.min(3, ordered.size()); i++) {
            Map.Entry<String, Integer> e = ordered.get(i);
            result.add(e.getKey() + " — " + e.getValue());
        }
        return result;
    }

    public int uniqueClients(List<SimSale> list) {
        Set<String> keys = new HashSet<>();
        for (SimSale s : list) {
            keys.add((s.fullName() + "|" + s.passportSeries()
                    + "|" + s.passportNumber() + "|" + s.departmentCode()).toLowerCase(Locale.ROOT));
        }
        return keys.size();
    }

    // ==================== сид-данные ====================

    private void seed() {
        LocalDate today = LocalDate.now();
        sales.add(new SimSale(today,                "Иванов Иван Иванович", "1234", "567890", "123-456", "+7 900 111-22-33", "Безлим",   1200));
        sales.add(new SimSale(today.minusDays(1),   "Принцесса Диана",          "4321", "098765", "654-321", "+7 900 222-33-44", "Смарт",     750));
        sales.add(new SimSale(today.minusDays(3),   "Сидоров Сидор",        "1111", "222333", "777-888", "+7 900 333-44-55", "Мини",      450));
        sales.add(new SimSale(today.minusDays(5),   "Елизавета Вторая", "1234", "567890", "123-456", "+7 900 111-22-33", "Максимум", 2000));
        sales.add(new SimSale(today.minusDays(10),  "Теренс Тао",       "5555", "666777", "111-222", "+7 900 444-55-66", "Смарт",     750));
        sales.add(new SimSale(today.minusDays(40),  "Рамешбабу Праггнанадхаа",         "9999", "888777", "333-444", "+7 900 555-66-77", "Безлим",   1200));
        sales.add(new SimSale(today.minusDays(200), "Дубов Даниил",        "8021", "666666", "555-666", "+7 900 666-77-88", "Смарт",      750));
        sales.add(new SimSale(today.minusDays(300), "Лионель Месси",        "8040", "005506", "555-626", "+7 909 216-37-88", "Безлим",      1200));
        sales.add(new SimSale(today.minusDays(301), "X AE A-Xii",        "8011", "020202", "125-166", "+7 902 316-41-28", "Мини",      450));
    }
}