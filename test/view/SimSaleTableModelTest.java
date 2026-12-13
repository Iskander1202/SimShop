
package view;

import model.SimSale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimSaleTableModelTest {

    private SimSaleTableModel tableModel;
    private SimSale sale;

    @BeforeEach
    void setUp() {
        tableModel = new SimSaleTableModel();

        sale = new SimSale(
                LocalDate.of(2026, 12, 3),
                "Анна Смирнова",
                "4512",
                "123456",
                "450-001",
                "+79121234567",
                "Безлим",
                900
        );

        tableModel.setRows(List.of(sale));
    }

    // Проверка количества строк
    @Test
    void getRowCountIsCorrect() {
        assertEquals(1, tableModel.getRowCount());
    }

    // Проверка количества столбцов
    @Test
    void getColumnCountIsCorrect() {
        assertEquals(7, tableModel.getColumnCount());
    }

    // Проверка названий столбцов
    @Test
    void getColumnNamesAreCorrect() {
        assertEquals("№", tableModel.getColumnName(0));
        assertEquals("Дата", tableModel.getColumnName(1));
        assertEquals("ФИО", tableModel.getColumnName(2));
        assertEquals("Телефон", tableModel.getColumnName(3));
        assertEquals("Тариф", tableModel.getColumnName(4));
        assertEquals("Цена ₽", tableModel.getColumnName(5));
        assertEquals("Паспорт", tableModel.getColumnName(6));
    }

    // Проверка отображения данных
    @Test
    void getValueAtReturnsCorrectValues() {
        assertEquals(1, tableModel.getValueAt(0, 0));
        assertEquals("03.12.2026", tableModel.getValueAt(0, 1));
        assertEquals("Анна Смирнова", tableModel.getValueAt(0, 2));
        assertEquals("+79121234567", tableModel.getValueAt(0, 3));
        assertEquals("Безлим", tableModel.getValueAt(0, 4));
        assertEquals(900, tableModel.getValueAt(0, 5));
        assertEquals("4512 123456", tableModel.getValueAt(0, 6));
    }

    // Проверка запрета редактирования
    @Test
    void cellsAreNotEditable() {
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            for (int column = 0;
                 column < tableModel.getColumnCount();
                 column++) {

                assertFalse(tableModel.isCellEditable(row, column));
            }
        }
    }

    // Проверка пустого списка
    @Test
    void emptyListHasNoRows() {
        tableModel.setRows(List.of());

        assertEquals(0, tableModel.getRowCount());
        assertEquals(7, tableModel.getColumnCount());
    }

    // Проверка передачи null
    @Test
    void nullListIsHandled() {
        tableModel.setRows(null);

        assertEquals(0, tableModel.getRowCount());
    }

    // Проверка нумерации нескольких записей
    @Test
    void rowsAreNumberedStartingFromOne() {
        SimSale secondSale = new SimSale(
                LocalDate.of(2026, 12, 2),
                "Иван Петров",
                "4512",
                "234567",
                "450-002",
                "+79121234568",
                "Старт",
                300
        );

        tableModel.setRows(List.of(sale, secondSale));

        assertEquals(1, tableModel.getValueAt(0, 0));
        assertEquals(2, tableModel.getValueAt(1, 0));
    }

    // Проверка защиты исходного списка
    @Test
    void changingOriginalListDoesNotChangeTable() {
        List<SimSale> original = new ArrayList<>();
        original.add(sale);

        tableModel.setRows(original);

        original.clear();

        assertEquals(1, tableModel.getRowCount());
    }

    // Проверка пустой даты
    @Test
    void nullDateIsDisplayedAsEmptyString() {
        SimSale saleWithoutDate = new SimSale(
                null,
                "Иван Петров",
                "4512",
                "234567",
                "450-002",
                "+79121234568",
                "Старт",
                300
        );

        tableModel.setRows(List.of(saleWithoutDate));

        assertEquals("", tableModel.getValueAt(0, 1));
    }
}
