package view;

import model.SimSale;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;

public class SwingSimShopView extends JFrame implements SimShopView {

    private static final String ALL = "Все";
    private static final String[] TARIFFS = {"Старт", "Оптимум", "Безлим", "Премиум"};
    private static final String[] PERIODS = {"День", "Неделя", "Месяц", "Год"};

    // ----- форма -----
    private final JTextField fullNameField = new JTextField();
    private final JTextField seriesField = new JTextField();
    private final JTextField numberField = new JTextField();
    private final JTextField codeField = new JTextField();
    private final JTextField phoneField = new JTextField(20);
    private final JTextField dateField = new JTextField();
    private final JComboBox<String> formTariffCombo = new JComboBox<>(TARIFFS);

    // ----- фильтр -----
    private final JComboBox<String> filterTariffCombo = new JComboBox<>();
    private final JTextField filterNameField = new JTextField(20);

    // ----- статистика -----
    private final JComboBox<String> statPeriodCombo = new JComboBox<>(PERIODS);
    private final JComboBox<String> statTariffCombo = new JComboBox<>();
    private final JLabel periodCountValue = new JLabel("0");
    private final JLabel tariffRevenueValue = new JLabel("0");
    private final JPanel top3Panel = new JPanel();

    // ----- таблица -----
    private final SimSaleTableModel tableModel = new SimSaleTableModel();
    private final JTable table = new JTable(tableModel);

    // ----- строка статуса и сообщения -----
    private final JLabel errorLabel = new JLabel(" ");
    private final JLabel statusLabel = new JLabel(" ");
    private final JLabel uniqueLabel = new JLabel(" ");
    private final JLabel filterCountLabel = new JLabel("Показано 0 из 0 записей");

    private SimShopListener listener;

    public SwingSimShopView() {
        super("Салон связи - оформление SIM-карт");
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

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBorder(BorderFactory.createTitledBorder("Журнал оформлений (только чтение)"));
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);
        center.add(tableCard, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(0, 6));
        south.add(buildStatsPanel(), BorderLayout.CENTER);
        south.add(buildStatusPanel(), BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);

        return root;
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Новое оформление"));

        JPanel top = new JPanel(new GridLayout(1, 4, 8, 0));
        top.add(labelledRow("ФИО клиента", fullNameField), BorderLayout.NORTH);
        top.add(labelledRow("Серия паспорта", seriesField));
        top.add(labelledRow("Номер паспорта", numberField));
        top.add(labelledRow("Код подразделения", codeField));
        panel.add(top, BorderLayout.NORTH);

        JPanel bottom = new JPanel(new GridLayout(1, 3, 8, 0));
        bottom.add(labelledRow("Номер телефона", phoneField));
        bottom.add(labelledRow("Дата оформления", dateField));
        bottom.add(labelledRow("Тариф", formTariffCombo), BorderLayout.WEST);

        JButton addButton = new JButton("Оформить");
        addButton.addActionListener(e -> listener.onAdd());
        bottom.add(addButton, BorderLayout.CENTER);

        bottom.add(errorLabel, BorderLayout.EAST);
        errorLabel.setForeground(Color.RED);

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
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.setBorder(BorderFactory.createTitledBorder(""));

        panel.add(new JLabel("Тариф:"));
        panel.add(filterTariffCombo);

        panel.add(new JLabel("ФИО содержит:"));
        filterNameField.setPreferredSize(new Dimension(150, 25));
        panel.add(filterNameField);

        JLabel autoLabel = new JLabel("Пересчёт автоматический");
        autoLabel.setForeground(Color.GRAY);
        panel.add(autoLabel);

        filterCountLabel.setBorder(BorderFactory.createEmptyBorder(0, 120, 0, 0));
        filterCountLabel.setFont(filterCountLabel.getFont().deriveFont(Font.BOLD));
        panel.add(filterCountLabel);

        filterCountLabel.setFont(filterCountLabel.getFont().deriveFont(Font.BOLD)); // жирный шрифт
        panel.add(filterCountLabel);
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
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createTitledBorder("Оформлено за период"));

        // Сверху: текст и комбо
        JPanel top = new JPanel(new GridLayout(2, 1));
        JLabel lbl = new JLabel("Период");
        lbl.setForeground(Color.GRAY);
        top.add(lbl);
        top.add(statPeriodCombo);
        card.add(top, BorderLayout.NORTH);

        // По центру: цифра
        periodCountValue.setFont(new Font("Arial", Font.BOLD, 24));
        periodCountValue.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(periodCountValue, BorderLayout.CENTER);

        // Снизу: серый текст
        JLabel bottom = new JLabel("номеров за выбранный период", SwingConstants.CENTER);
        bottom.setForeground(Color.GRAY);
        card.add(bottom, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildTariffCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createTitledBorder("Выручка по тарифу"));

        JPanel top = new JPanel(new GridLayout(2, 1));
        JLabel lbl = new JLabel("Тариф");
        lbl.setForeground(Color.GRAY);
        top.add(lbl);
        top.add(statTariffCombo);
        card.add(top, BorderLayout.NORTH);

        tariffRevenueValue.setFont(new Font("Arial", Font.BOLD, 24));
        tariffRevenueValue.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(tariffRevenueValue, BorderLayout.CENTER);

        JLabel bottom = new JLabel("выручка по выбранному тарифу", SwingConstants.CENTER);
        bottom.setForeground(Color.GRAY);
        card.add(bottom, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildTop3Card() {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBorder(BorderFactory.createTitledBorder("ТОП-3 тарифа"));
        top3Panel.setLayout(new BoxLayout(top3Panel, BoxLayout.Y_AXIS));
        top3Panel.setBackground(Color.WHITE);
        card.add(top3Panel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEtchedBorder());

        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        uniqueLabel.setForeground(Color.GRAY);
        uniqueLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        panel.add(statusLabel, BorderLayout.WEST);
        panel.add(uniqueLabel, BorderLayout.EAST);

        return panel;
    }

    private static void fillCombo(JComboBox<String> combo) {
        combo.addItem(ALL);
        for (String t : TARIFFS) combo.addItem(t);
    }

    private void wireListeners() {
        filterTariffCombo.addActionListener(e -> listener.onFilterChanged());

        filterNameField.getDocument().addDocumentListener(
                onAnyChange(() -> listener.onFilterChanged())
        );

        statPeriodCombo.addActionListener(e -> listener.onPeriodChanged());
        statTariffCombo.addActionListener(e -> listener.onStatTariffChanged());
    }

    private static DocumentListener onAnyChange(Runnable r) {
        return new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                r.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                r.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                r.run();
            }
        };
    }

    // ==================== SimShopView ====================

    @Override
    public String[] formValues() {
        return new String[]{
                fullNameField.getText().trim(),
                seriesField.getText().trim(),
                numberField.getText().trim(),
                codeField.getText().trim(),
                phoneField.getText().trim(),
                dateField.getText().trim()
        };
    }

    @Override
    public String formTariff() {
        Object t = formTariffCombo.getSelectedItem();
        return t == null ? "" : t.toString();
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
                "Записей: %d   |   Выручка: %d ₽   |   Средний чек: %s ₽",
                shown, revenue, average));

        filterCountLabel.setText("Показано " + shown + " из " + total + " записей");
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
        top3Panel.removeAll();
        if (lines != null) {
            for (String line : lines) {
                String[] parts = line.split(" — ");
                String tariff = parts[0];
                String count = parts.length > 1 ? parts[1] : "";

                JPanel row = new JPanel(new BorderLayout());
                row.setBackground(Color.WHITE);
                row.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

                JLabel nameLabel = new JLabel(tariff);
                JLabel countLabel = new JLabel(count);
                countLabel.setFont(countLabel.getFont().deriveFont(Font.BOLD));

                row.add(nameLabel, BorderLayout.WEST);
                row.add(countLabel, BorderLayout.EAST);
                top3Panel.add(row);
            }
        }
        top3Panel.revalidate();
        top3Panel.repaint();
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
}

