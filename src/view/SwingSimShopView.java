package view;

import model.SimSale;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SwingSimShopView extends JFrame implements SimShopView {

    private static final String ALL = "Все";
    private static final String[] TARIFFS = {"Безлим", "Смарт", "Мини", "Максимум"};
    private static final String[] PERIODS = {"День", "Неделя", "Месяц", "Год"};

    // ----- форма -----
    private final JTextField fullNameField = new JTextField();
    private final JTextField seriesField   = new JTextField();
    private final JTextField numberField   = new JTextField();
    private final JTextField codeField     = new JTextField();
    private final JTextField phoneField    = new JTextField();
    private final JComboBox<String> formTariffCombo = new JComboBox<>(TARIFFS);

    // ----- фильтр -----
    private final JComboBox<String> filterTariffCombo = new JComboBox<>();
    private final JTextField filterNameField = new JTextField();

    // ----- статистика -----
    private final JComboBox<String> statPeriodCombo = new JComboBox<>(PERIODS);
    private final JComboBox<String> statTariffCombo = new JComboBox<>();
    private final JLabel periodCountValue   = new JLabel("0");
    private final JLabel tariffRevenueValue = new JLabel("0");
    private final DefaultListModel<String> top3Model = new DefaultListModel<>();
    private final JList<String> top3List = new JList<>(top3Model);

    // ----- таблица -----
    private final SimSaleTableModel tableModel = new SimSaleTableModel();
    private final JTable table = new JTable(tableModel);

    // ----- строка статуса и сообщения -----
    private final JLabel errorLabel  = new JLabel(" ");
    private final JLabel statusLabel = new JLabel(" ");
    private final JLabel uniqueLabel = new JLabel(" ");

    private SimShopListener listener;

    public SwingSimShopView() {
        super("SIM-Shop");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        fillCombo(filterTariffCombo);
        fillCombo(statTariffCombo);

        setContentPane(buildRoot());
        wireListeners();

        setMinimumSize(new Dimension(900, 600));
        setSize(1150, 720);
        setLocationRelativeTo(null);
    }

    public void setListener(SimShopListener listener) {
        this.listener = listener;
    }

    // ==================== Раскладка ====================

    private JPanel buildRoot() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        root.add(buildFormPanel(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.add(buildFilterPanel(), BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(0, 6));
        south.add(buildStatsPanel(), BorderLayout.CENTER);
        south.add(buildStatusPanel(), BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);

        return root;
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Оформление"));

        panel.add(labelledRow("ФИО:", fullNameField), BorderLayout.NORTH);

        JPanel middle = new JPanel(new GridLayout(1, 4, 8, 0));
        middle.add(labelledRow("Серия:", seriesField));
        middle.add(labelledRow("Номер:", numberField));
        middle.add(labelledRow("Код:", codeField));
        middle.add(labelledRow("Телефон:", phoneField));
        panel.add(middle, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(8, 0));
        bottom.add(labelledRow("Тариф:", formTariffCombo), BorderLayout.WEST);

        errorLabel.setForeground(Color.RED);
        bottom.add(errorLabel, BorderLayout.CENTER);

        JButton addButton = new JButton("Оформить");
        addButton.addActionListener(e -> fire(SimShopListener::onAdd));
        bottom.add(addButton, BorderLayout.EAST);

        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel labelledRow(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(4, 0));
        p.add(new JLabel(label), BorderLayout.WEST);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Фильтр"));
        panel.add(new JLabel("Тариф:"));
        panel.add(filterTariffCombo);
        panel.add(Box.createHorizontalStrut(16));
        panel.add(new JLabel("ФИО содержит:"));
        panel.add(filterNameField);
        return panel;
    }

    private JPanel buildStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 8, 8));
        panel.add(buildPeriodCard());
        panel.add(buildTariffCard());
        panel.add(buildTop3Card());
        return panel;
    }

    private JPanel buildPeriodCard() {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBorder(BorderFactory.createTitledBorder("Кол-во за период"));
        card.add(statPeriodCombo, BorderLayout.NORTH);
        styleBigNumber(periodCountValue);
        card.add(periodCountValue, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildTariffCard() {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBorder(BorderFactory.createTitledBorder("Выручка по тарифу"));
        card.add(statTariffCombo, BorderLayout.NORTH);
        styleBigNumber(tariffRevenueValue);
        card.add(tariffRevenueValue, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildTop3Card() {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBorder(BorderFactory.createTitledBorder("ТОП-3 тарифа"));
        top3List.setFont(top3List.getFont().deriveFont(14f));
        top3List.setVisibleRowCount(3);
        card.add(top3List, BorderLayout.CENTER);
        return card;
    }

    private static void styleBigNumber(JLabel label) {
        label.setFont(label.getFont().deriveFont(Font.BOLD, 24f));
        label.setHorizontalAlignment(SwingConstants.CENTER);
    }

    private JPanel buildStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setBorder(BorderFactory.createEtchedBorder());
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        uniqueLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        panel.add(statusLabel, BorderLayout.CENTER);
        panel.add(uniqueLabel, BorderLayout.EAST);
        return panel;
    }

    private static void fillCombo(JComboBox<String> combo) {
        combo.addItem(ALL);
        for (String t : TARIFFS) combo.addItem(t);
    }

    private void wireListeners() {
        filterTariffCombo.addActionListener(e -> fire(SimShopListener::onFilterChanged));
        filterNameField.getDocument().addDocumentListener(
                onAnyChange(() -> fire(SimShopListener::onFilterChanged)));
        statPeriodCombo.addActionListener(e -> fire(SimShopListener::onPeriodChanged));
        statTariffCombo.addActionListener(e -> fire(SimShopListener::onStatTariffChanged));
    }

    private void fire(java.util.function.Consumer<SimShopListener> action) {
        if (listener != null) action.accept(listener);
    }

    private static DocumentListener onAnyChange(Runnable r) {
        return new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { r.run(); }
            @Override public void removeUpdate(DocumentEvent e)  { r.run(); }
            @Override public void changedUpdate(DocumentEvent e) { r.run(); }
        };
    }

    // ==================== SimShopView ====================

    @Override
    public String[] formValues() {
        Object t = formTariffCombo.getSelectedItem();
        return new String[] {
                fullNameField.getText().trim(),
                seriesField.getText().trim(),
                numberField.getText().trim(),
                codeField.getText().trim(),
                phoneField.getText().trim(),
                t == null ? "" : t.toString()
        };
    }

    @Override
    public String filterTariff() {
        Object s = filterTariffCombo.getSelectedItem();
        return s == null || ALL.equals(s) ? "" : s.toString();
    }

    @Override
    public String filterName() {
        return filterNameField.getText().trim();
    }

    @Override
    public String statPeriod() {
        Object s = statPeriodCombo.getSelectedItem();
        return s == null ? PERIODS[0] : s.toString();
    }

    @Override
    public String statTariff() {
        Object s = statTariffCombo.getSelectedItem();
        return s == null || ALL.equals(s) ? "" : s.toString();
    }

    @Override
    public void showTable(List<SimSale> list) {
        tableModel.setRows(list);
    }

    @Override
    public void showStatus(int shown, int total, int revenue, String average) {
        statusLabel.setText(String.format(
                "Показано: %d из %d   |   выручка: %d   |   средний чек: %s",
                shown, total, revenue, average));
    }

    @Override
    public void showPeriodCount(int n) {
        periodCountValue.setText(String.valueOf(n));
    }

    @Override
    public void showTariffRevenue(int sum) {
        tariffRevenueValue.setText(String.valueOf(sum));
    }

    @Override
    public void showTop3(List<String> lines) {
        top3Model.clear();
        if (lines != null) for (String line : lines) top3Model.addElement(line);
    }

    @Override
    public void showUnique(int n) {
        uniqueLabel.setText("уникальных клиентов: " + n);
    }

    @Override
    public void showError(String message) {
        errorLabel.setText(message == null ? " " : message);
    }

    @Override
    public void clearError() {
        errorLabel.setText(" ");
    }

    // ==================== read-only AbstractTableModel ====================

    private static final class SimSaleTableModel extends AbstractTableModel {

        private static final String[] COLUMNS =
                {"Дата", "ФИО", "Серия", "Номер", "Код", "Телефон", "Тариф", "Цена"};
        private static final DateTimeFormatter DATE_FMT =
                DateTimeFormatter.ofPattern("dd.MM.yyyy");

        private List<SimSale> rows = new ArrayList<>();

        void setRows(List<SimSale> rows) {
            this.rows = rows == null ? new ArrayList<>() : new ArrayList<>(rows);
            fireTableDataChanged();
        }

        @Override public int getRowCount()    { return rows.size(); }
        @Override public int getColumnCount() { return COLUMNS.length; }
        @Override public String getColumnName(int c) { return COLUMNS[c]; }
        @Override public Class<?> getColumnClass(int c) {
            return c == 7 ? Integer.class : Object.class;
        }
        @Override public boolean isCellEditable(int r, int c) { return false; }

        @Override
        public Object getValueAt(int r, int c) {
            SimSale s = rows.get(r);
            return switch (c) {
                case 0 -> {
                    LocalDate d = s.date();
                    yield d == null ? "" : d.format(DATE_FMT);
                }
                case 1 -> s.fullName();
                case 2 -> s.passportSeries();
                case 3 -> s.passportNumber();
                case 4 -> s.departmentCode();
                case 5 -> s.phone();
                case 6 -> s.tariff();
                case 7 -> s.price();
                default -> "";
            };
        }
    }
}