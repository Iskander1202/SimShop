package presenter;

import model.SimSale;
import model.SimShopModel;
import view.SimShopListener;
import view.SimShopView;

import java.time.LocalDate;
import java.util.List;

public class SimShopPresenter implements SimShopListener {

    private final SimShopModel model;
    private final SimShopView view;

    public SimShopPresenter(SimShopModel model, SimShopView view) {
        this.model = model;
        this.view = view;
    }

    /** Первичная загрузка (из Main после setListener). */
    public void start() { refresh(); }

    // ==================== SimShopListener (одна строка) ====================

    @Override public void onAdd()               { add(); }
    @Override public void onFilterChanged()     { refresh(); }
    @Override public void onPeriodChanged()     { updateStats(filtered()); }
    @Override public void onStatTariffChanged() { updateStats(filtered()); }

    // ==================== внутренняя кухня ====================

    private void add() {
        view.clearError();
        String[] v = view.formValues();
        String error = model.tryAdd(
                v[0], v[1], v[2], v[3], v[4],
                LocalDate.now().toString(),
                v[5]);
        if (error != null) { view.showError(error); return; }
        refresh();
    }

    private void refresh() {
        List<SimSale> shown = filtered();
        List<SimSale> all   = model.filtered("", "");
        view.showTable(shown);
        view.showStatus(shown.size(), all.size(), model.revenue(shown), model.average(shown));
        updateStats(shown);
    }

    private void updateStats(List<SimSale> shown) {
        view.showPeriodCount(model.countPeriod(shown, view.statPeriod()));
        view.showTariffRevenue(model.revenueByTariff(shown, view.statTariff()));
        view.showTop3(model.top3(shown));
        view.showUnique(model.uniqueClients(shown));
    }

    private List<SimSale> filtered() {
        return model.filtered(view.filterTariff(), view.filterName());
    }
}