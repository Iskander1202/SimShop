package view;

import model.SimSale;
import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SimSaleTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {
            "№", "Дата", "ФИО", "Телефон", "Тариф", "Цена ₽", "Паспорт"
    };
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private List<SimSale> rows = new ArrayList<>();

    public void setRows(List<SimSale> rows) {
        this.rows = rows == null ? new ArrayList<>() : new ArrayList<>(rows);
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() { return rows.size(); }

    @Override
    public int getColumnCount() { return COLUMNS.length; }

    @Override
    public String getColumnName(int c) { return COLUMNS[c]; }

    @Override
    public Class<?> getColumnClass(int c) {
        return c == 5 ? Integer.class : Object.class;
    }

    @Override
    public boolean isCellEditable(int r, int c) { return false; }

    @Override
    public Object getValueAt(int r, int c) {
        SimSale s = rows.get(r);
        return switch (c) {
            case 0 -> r + 1;
            case 1 -> s.date() == null ? "" : s.date().format(DATE_FMT);
            case 2 -> s.fullName();
            case 3 -> s.phone();
            case 4 -> s.tariff();
            case 5 -> s.price();
            case 6 -> s.passportSeries() + " " + s.passportNumber();
            default -> "";
        };
    }
}