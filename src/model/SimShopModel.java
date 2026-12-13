package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class SimShopModel {
    private static final Map<String, Integer> PRICES = Map.of(
            "Старт", 300, "Оптимум", 500, "Безлим", 900, "Премиум", 1500);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.uuuu");

    private record Passport(String series, String number) {}

    private final List<SimSale> sales = new ArrayList<>();
    private final Clock clock;

    //учебная дата 03.12.2026
    public SimShopModel() {
        this(Clock.fixed(Instant.parse("2026-12-03T12:00:00Z"), ZoneOffset.UTC));
    }

    public SimShopModel(Clock clock) {
        this.clock = Objects.requireNonNull(clock);
        seed();
    }

    /** Возвращает независимую выборку. Пустой фильтр отключает соответствующее условие. */
    public List<SimSale> filtered(String tariff, String nameQuery) {
        boolean anyTariff = tariff == null || tariff.isBlank()
                || "Все".equalsIgnoreCase(tariff) || "Все тарифы".equalsIgnoreCase(tariff);
        String query = nameQuery == null ? "" : nameQuery.strip().toLowerCase(Locale.ROOT);
        return sales.stream()
                .filter(s -> anyTariff || s.tariff().equals(tariff))
                .filter(s -> s.fullName().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    /** При успехе возвращает null, при первой ошибке — сообщение с названием поля без изменения журнала. */
    public String tryAdd(String fullName, String series, String number, String code,
                         String phone, String dateText, String tariff) {
        if (!Validators.isValidFullName(fullName)) return "Поле «ФИО клиента»: минимум два слова, только буквы";
        if (!Validators.isValidPassportSeries(series)) return "Поле «Серия паспорта»: ровно 4 цифры";
        if (!Validators.isValidPassportNumber(number)) return "Поле «Номер паспорта»: ровно 6 цифр";
        if (!Validators.isValidDepartmentCode(code)) return "Поле «Код подразделения»: формат 123-456";
        if (!Validators.isValidPhone(phone)) return "Поле «Номер телефона»: формат +7 и 10 цифр";
        if (!Validators.isValidDate(dateText)) return "Поле «Дата оформления»: неверный формат или дата не существует";
        if (tariff == null || !PRICES.containsKey(tariff)) return "Поле «Тариф»: выберите из списка";

        if (sales.stream().anyMatch(s -> s.phone().equals(phone))) {
            return "Поле «Номер телефона»: этот номер уже зарегистрирован";
        }

        sales.add(new SimSale(LocalDate.parse(dateText, DATE), fullName, series, number, code, phone, tariff, PRICES.get(tariff)));
        return null;
    }

    public int revenue(List<SimSale> list) {
        if (list == null) return 0;
        return list.stream().mapToInt(SimSale::price).sum();
    }

    public String average(List<SimSale> list) {
        if (list == null || list.isEmpty()) return "—";
        return String.format(Locale.ROOT, "%.2f", revenue(list) / (double) list.size());
    }

    public int revenueByTariff(List<SimSale> list, String tariff) {
        if (list == null || tariff == null || tariff.isBlank()) return 0;
        String selectedTariff = tariff.trim();

        return list.stream()
                .filter(sale -> "Все".equalsIgnoreCase(selectedTariff) || selectedTariff.equals(sale.tariff()))
                .mapToInt(SimSale::price).sum();
    }

    public int uniqueClients(List<SimSale> list) {
        if (list == null) return 0;
        return (int) list.stream()
                .map(s -> new Passport(s.passportSeries(), s.passportNumber()))
                .distinct().count();
    }

    /** Текущий календарный период до сегодняшнего дня включительно. */
    public int countPeriod(List<SimSale> list, String period) {
        if (list == null || list.isEmpty() || period == null || period.isBlank()) return 0;
        LocalDate today = LocalDate.now(clock);
        LocalDate start = switch (period.strip().toLowerCase(Locale.ROOT)) {
            case "сегодня", "день" -> today;
            case "неделя" -> today.minusDays(6);
            case "месяц" -> today.withDayOfMonth(1);
            case "год" -> today.withDayOfYear(1);
            default -> null;
        };
        if (start == null) return 0;
        int count = 0;
        for (SimSale sale : list) {
            if (!sale.date().isBefore(start) && !sale.date().isAfter(today)) count++;
        }
        return count;
    }
    private void seed() {
        sales.add(new SimSale(LocalDate.of(2026, 12, 3), "Анна Смирнова", "4512", "123456", "450-001", "+79121234567", "Безлим", 900));
        sales.add(new SimSale(LocalDate.of(2026, 12, 3), "Иван Петров", "4512", "234567", "450-002", "+79121234568", "Старт", 300));
        sales.add(new SimSale(LocalDate.of(2026, 12, 3), "Ольга Иванова", "4513", "345678", "450-003", "+79031112233", "Оптимум", 500));
        sales.add(new SimSale(LocalDate.of(2026, 12, 1), "Пётр Соколов", "4513", "456789", "450-004", "+79031112234", "Премиум", 1500));
        sales.add(new SimSale(LocalDate.of(2026, 11, 28), "Мария Лебедева", "4514", "567890", "450-005", "+79129998877", "Безлим", 900));
        sales.add(new SimSale(LocalDate.of(2026, 11, 27), "Дмитрий Ким", "4514", "678901", "450-006", "+79035556677", "Старт", 300));
        sales.add(new SimSale(LocalDate.of(2026, 11, 20), "Сергей Волков", "4515", "789012", "450-007", "+79261112233", "Оптимум", 500));
        sales.add(new SimSale(LocalDate.of(2026, 10, 15), "Елена Морозова", "4515", "890123", "450-008", "+79261112234", "Безлим", 900));
        sales.add(new SimSale(LocalDate.of(2026, 3, 5), "Анна Смирнова", "4512", "123456", "450-001", "+79121234569", "Премиум", 1500));
        sales.add(new SimSale(LocalDate.of(2025, 12, 12), "Иван Петров", "4512", "234567", "450-002", "+79121234570", "Старт", 300));
        sales.add(new SimSale(LocalDate.of(2026, 12, 2), "Артём Новиков", "4516", "901234", "450-009", "+79811112233", "Оптимум", 500));
        sales.add(new SimSale(LocalDate.of(2026, 12, 3), "Артём Новиков", "4516", "901234", "450-009", "+79811112234", "Безлим", 900));
    }

    /** До трёх названий тарифов по убыванию числа продаж, при равенстве по алфавиту. */
    public List<String> top3(List<SimSale> list) {
        if (list == null || list.isEmpty()) return List.of();
        Map<String, Integer> counts = new HashMap<>();
        for (SimSale sale : list) {
            counts.merge(sale.tariff(), 1, Integer::sum);
        }
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(3)
                .map(e -> e.getKey() + " — " + e.getValue()) // <--- ВОТ ЭТА СТРОКА ДОБАВЛЯЕТ ЦИФРЫ
                .toList();
    }
}
