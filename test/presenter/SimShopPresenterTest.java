
package presenter;

import model.SimShopModel;
import model.SimSale;
import view.SimShopView;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimShopPresenterTest {

    private SimShopModel model;
    private FakeSimShopView view;
    private SimShopPresenter presenter;

    @BeforeEach
    void setUp() {
        model = new SimShopModel();
        view = new FakeSimShopView();
        presenter = new SimShopPresenter(model, view);
    }

    // Первоначальная загрузка
    @Test
    void startLoadsInitialData() {
        presenter.start();

        assertEquals(12, view.shownSales.size());
        assertEquals(12, view.total);
        assertEquals(9000, view.revenue);
        assertEquals("750.00", view.average);
        assertEquals(9, view.unique);
    }

    // Успешное оформление
    @Test
    void onAddSuccessfullyAddsSale() {
        presenter.start();

        view.form = new String[]{
                "Николай Иванов",
                "4517",
                "123456",
                "450-010",
                "+79990000001",
                "03.12.2026"
        };
        view.formTariff = "Безлим";

        presenter.onAdd();

        assertEquals(13, view.shownSales.size());
        assertEquals(13, view.total);
        assertNull(view.error);
        assertEquals(10, view.unique);
    }

    // Ошибка оформления
    @Test
    void onAddShowsErrorForInvalidData() {
        presenter.start();

        view.form = new String[]{
                "Анна",
                "4517",
                "123456",
                "450-010",
                "+79990000002",
                "03.12.2026"
        };

        presenter.onAdd();

        assertNotNull(view.error);
        assertTrue(view.error.contains("ФИО клиента"));
        assertEquals(12, view.shownSales.size());
    }

    // Обновление фильтра
    @Test
    void onFilterChangedUpdatesTable() {
        presenter.start();

        view.filterTariff = "Безлим";

        presenter.onFilterChanged();

        assertEquals(4, view.shownSales.size());
        assertEquals(4, view.shown);
        assertEquals(12, view.total);
        assertEquals(3600, view.revenue);
        assertEquals("900.00", view.average);
    }

    // Изменение периода статистики
    @Test
    void onPeriodChangedUpdatesStatistics() {
        presenter.start();

        view.statPeriod = "День";

        presenter.onPeriodChanged();

        assertEquals(4, view.periodCount);
    }

    // Изменение тарифа в карточке статистики
    @Test
    void onStatTariffChangedUpdatesTariffRevenue() {
        presenter.start();

        view.statTariff = "Безлим";

        presenter.onStatTariffChanged();

        assertEquals(3600, view.tariffRevenue);
    }

    // Тестовая реализация интерфейса окна
    private static class FakeSimShopView implements SimShopView {

        String[] form = {
                "Николай Иванов",
                "4517",
                "123456",
                "450-010",
                "+79990000001",
                "03.12.2026"
        };

        String formTariff = "Безлим";

        String filterTariff = "Все";
        String filterName = "";

        String statPeriod = "День";
        String statTariff = "Все";

        List<SimSale> shownSales = List.of();

        int shown;
        int total;
        int revenue;
        String average;

        int periodCount;
        int tariffRevenue;
        List<String> top3 = List.of();
        int unique;

        String error;

        @Override
        public String[] formValues() {
            return form;
        }

        @Override
        public String formTariff() {
            return formTariff;
        }

        @Override
        public String filterTariff() {
            return filterTariff;
        }

        @Override
        public String filterName() {
            return filterName;
        }

        @Override
        public String statPeriod() {
            return statPeriod;
        }

        @Override
        public String statTariff() {
            return statTariff;
        }

        @Override
        public void showTable(List<SimSale> list) {
            shownSales = list;
        }

        @Override
        public void showStatus(
                int shown,
                int total,
                int revenue,
                String average
        ) {
            this.shown = shown;
            this.total = total;
            this.revenue = revenue;
            this.average = average;
        }

        @Override
        public void showPeriodCount(int n) {
            periodCount = n;
        }

        @Override
        public void showTariffRevenue(int sum) {
            tariffRevenue = sum;
        }

        @Override
        public void showTop3(List<String> lines) {
            top3 = lines;
        }

        @Override
        public void showUnique(int n) {
            unique = n;
        }

        @Override
        public void showError(String message) {
            error = message;
        }

        @Override
        public void clearError() {
            error = null;
        }
    }
}
