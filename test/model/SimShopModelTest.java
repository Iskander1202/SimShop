
package model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimShopModelTest {

    // Получение всех стартовых записей
    private List<SimSale> allSales(SimShopModel model) {
        return model.filtered("Все", "");
    }

    // 1. Проверка оформления SIM-карты

    @Test
    void tryAddValidSale() {
        SimShopModel model = new SimShopModel();

        String result = model.tryAdd(
                "Николай Иванов",
                "4517",
                "123456",
                "450-010",
                "+79990000001",
                "03.12.2026",
                "Безлим"
        );

        assertNull(result);
        assertEquals(13, allSales(model).size());
    }

    @Test
    void tryAddDuplicatePhone() {
        SimShopModel model = new SimShopModel();

        String result = model.tryAdd(
                "Николай Иванов",
                "4517",
                "123456",
                "450-010",
                "+79121234567",
                "03.12.2026",
                "Безлим"
        );

        assertNotNull(result);
        assertTrue(result.contains("Номер телефона"));
        assertEquals(12, allSales(model).size());
    }

    @Test
    void tryAddSamePassportWithDifferentPhone() {
        SimShopModel model = new SimShopModel();

        String result = model.tryAdd(
                "Анна Смирнова",
                "4512",
                "123456",
                "450-001",
                "+79990000002",
                "03.12.2026",
                "Старт"
        );

        assertNull(result);
        assertEquals(13, allSales(model).size());

        // Количество уникальных клиентов не изменилось
        assertEquals(9, model.uniqueClients(allSales(model)));
    }

    @Test
    void tryAddInvalidName() {
        SimShopModel model = new SimShopModel();

        String result = model.tryAdd(
                "Анна",
                "4517",
                "123456",
                "450-010",
                "+79990000003",
                "03.12.2026",
                "Безлим"
        );

        assertNotNull(result);
        assertTrue(result.contains("ФИО клиента"));
        assertEquals(12, allSales(model).size());
    }

    @Test
    void tryAddInvalidDate() {
        SimShopModel model = new SimShopModel();

        String result = model.tryAdd(
                "Николай Иванов",
                "4517",
                "123456",
                "450-010",
                "+79990000004",
                "31.02.2026",
                "Безлим"
        );

        assertNotNull(result);
        assertTrue(result.contains("Дата оформления"));
        assertEquals(12, allSales(model).size());
    }

    @Test
    void tryAddInvalidTariff() {
        SimShopModel model = new SimShopModel();

        String result = model.tryAdd(
                "Николай Иванов",
                "4517",
                "123456",
                "450-010",
                "+79990000005",
                "03.12.2026",
                "Неизвестный"
        );

        assertNotNull(result);
        assertTrue(result.contains("Тариф"));
        assertEquals(12, allSales(model).size());
    }

    // 2. Проверка фильтрации

    @Test
    void filterByTariff() {
        SimShopModel model = new SimShopModel();

        List<SimSale> result = model.filtered("Безлим", "");

        assertEquals(4, result.size());

        assertTrue(result.stream()
                .allMatch(sale -> sale.tariff().equals("Безлим")));
    }

    @Test
    void filterByName() {
        SimShopModel model = new SimShopModel();

        List<SimSale> result = model.filtered("Все", "анна");

        assertEquals(2, result.size());
    }

    @Test
    void filterByTariffAndName() {
        SimShopModel model = new SimShopModel();

        List<SimSale> result = model.filtered("Премиум", "анна");

        assertEquals(1, result.size());
        assertEquals("Анна Смирнова", result.get(0).fullName());
    }

    @Test
    void filterWithEmptyValuesReturnsAllSales() {
        SimShopModel model = new SimShopModel();

        assertEquals(12, model.filtered("", "").size());
    }

    // 3. Проверка статистики

    @Test
    void revenueIsCorrect() {
        SimShopModel model = new SimShopModel();

        assertEquals(9000, model.revenue(allSales(model)));
    }

    @Test
    void averageIsCorrect() {
        SimShopModel model = new SimShopModel();

        assertEquals("750.00", model.average(allSales(model)));
    }

    @Test
    void revenueByTariffIsCorrect() {
        SimShopModel model = new SimShopModel();

        assertEquals(3600,
                model.revenueByTariff(allSales(model), "Безлим"));

        assertEquals(9000,
                model.revenueByTariff(allSales(model), "Все"));
    }

    @ParameterizedTest
    @CsvSource({
            "День, 4",
            "Неделя, 8",
            "Месяц, 6",
            "Год, 11",
            "Неизвестный, 0"
    })
    void countPeriodIsCorrect(String period, int expected) {
        SimShopModel model = new SimShopModel();

        assertEquals(expected,
                model.countPeriod(allSales(model), period));
    }

    @Test
    void topThreeTariffsAreCorrect() {
        SimShopModel model = new SimShopModel();

        List<String> result = model.top3(allSales(model));

        assertEquals(
                List.of(
                        "Безлим — 4",
                        "Оптимум — 3",
                        "Старт — 3"
                ),
                result
        );
    }

    // 4. Проверка уникальных клиентов

    @Test
    void uniqueClientsAreCountedByPassport() {
        SimShopModel model = new SimShopModel();

        assertEquals(9, model.uniqueClients(allSales(model)));
    }

    // 5. Проверка пустых данных

    @Test
    void emptyListStatistics() {
        SimShopModel model = new SimShopModel();

        List<SimSale> empty = List.of();

        assertEquals(0, model.revenue(empty));
        assertEquals("—", model.average(empty));
        assertEquals(0, model.uniqueClients(empty));
        assertEquals(0, model.countPeriod(empty, "День"));
        assertEquals(0, model.revenueByTariff(empty, "Безлим"));
        assertTrue(model.top3(empty).isEmpty());
    }

    @Test
    void nullListStatistics() {
        SimShopModel model = new SimShopModel();

        assertEquals(0, model.revenue(null));
        assertEquals("—", model.average(null));
        assertEquals(0, model.uniqueClients(null));
        assertEquals(0, model.countPeriod(null, "День"));
        assertEquals(0, model.revenueByTariff(null, "Безлим"));
        assertTrue(model.top3(null).isEmpty());
    }

    // 6. Приёмка по контрольным значениям

    @ParameterizedTest
    @CsvSource({
            "'Все', '', 12, 9000, '750.00', 4, 8, 6, 11",
            "'Безлим', '', 4, 3600, '900.00', 2, 3, 2, 4",
            "'Все', 'анна', 2, 2400, '1200.00', 1, 1, 1, 2",
            "'Старт', '', 3, 900, '300.00', 1, 2, 1, 2",
            "'Безлим', 'анна', 1, 900, '900.00', 1, 1, 1, 1",
            "'Все', 'яяяя', 0, 0, '—', 0, 0, 0, 0"
    })
    void acceptanceStatistics(
            String tariff,
            String nameQuery,
            int expectedCount,
            int expectedRevenue,
            String expectedAverage,
            int expectedDay,
            int expectedWeek,
            int expectedMonth,
            int expectedYear
    ) {
        SimShopModel model = new SimShopModel();

        List<SimSale> selection = model.filtered(tariff, nameQuery);

        assertEquals(expectedCount, selection.size());

        assertEquals(expectedRevenue, model.revenue(selection));

        assertEquals(expectedAverage, model.average(selection));

        assertEquals(expectedDay, model.countPeriod(selection, "День"));
        assertEquals(expectedWeek, model.countPeriod(selection, "Неделя"));
        assertEquals(expectedMonth, model.countPeriod(selection, "Месяц"));
        assertEquals(expectedYear, model.countPeriod(selection, "Год"));
    }

    // Проверка выручки по каждому тарифу
    @ParameterizedTest
    @CsvSource({
            "Старт, 900",
            "Оптимум, 1500",
            "Безлим, 3600",
            "Премиум, 3000"
    })
    void acceptanceRevenueByTariff(String tariff, int expectedRevenue) {
        SimShopModel model = new SimShopModel();

        assertEquals(
                expectedRevenue,
                model.revenueByTariff(allSales(model), tariff)
        );
    }

}
