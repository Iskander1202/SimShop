package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.uuuu");

        sales.add(new SimSale(LocalDate.parse("03.12.2026", fmt), "Анна Смирнова", "4512", "123456", "450-001", "+79121234567", "Безлим", 900));
        sales.add(new SimSale(LocalDate.parse("03.12.2026", fmt), "Иван Петров", "4512", "234567", "450-002", "+79121234568", "Старт", 300));
        sales.add(new SimSale(LocalDate.parse("03.12.2026", fmt), "Ольга Иванова", "4513", "345678", "450-003", "+79031112233", "Оптимум", 500));
        sales.add(new SimSale(LocalDate.parse("01.12.2026", fmt), "Пётр Соколов", "4513", "456789", "450-004", "+79031112234", "Премиум", 1500));
        sales.add(new SimSale(LocalDate.parse("28.11.2026", fmt), "Мария Лебедева", "4514", "567890", "450-005", "+79129998877", "Безлим", 900));
        sales.add(new SimSale(LocalDate.parse("27.11.2026", fmt), "Дмитрий Ким", "4514", "678901", "450-006", "+79035556677", "Старт", 300));
        sales.add(new SimSale(LocalDate.parse("20.11.2026", fmt), "Сергей Волков", "4515", "789012", "450-007", "+79261112233", "Оптимум", 500));
        sales.add(new SimSale(LocalDate.parse("15.10.2026", fmt), "Елена Морозова", "4515", "890123", "450-008", "+79261112234", "Безлим", 900));
        sales.add(new SimSale(LocalDate.parse("05.03.2026", fmt), "Анна Смирнова", "4512", "123456", "450-001", "+79121234569", "Премиум", 1500));
        sales.add(new SimSale(LocalDate.parse("12.12.2025", fmt), "Иван Петров", "4512", "234567", "450-002", "+79121234570", "Старт", 300));
        sales.add(new SimSale(LocalDate.parse("02.12.2026", fmt), "Артём Новиков", "4516", "901234", "450-009", "+79811112233", "Оптимум", 500));
        sales.add(new SimSale(LocalDate.parse("03.12.2026", fmt), "Артём Новиков", "4516", "901234", "450-009", "+79811112234", "Безлим", 900));
    }
}