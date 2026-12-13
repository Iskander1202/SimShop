package model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorsTest {

    // Проверка ФИО
    @ParameterizedTest
    @CsvSource({
            "'Анна Смирнова', true",
            "'Иван Петров', true",
            "'Анна-Мария Смирнова', true",
            "'Анна1 Смирнова', false",
            "'Анна', false",
            "'123456', false",
            "'Анна Смирнова!', false"
    })
    void isValidFullName(String name, boolean expected) {
        assertEquals(expected, Validators.isValidFullName(name));
    }

    // Проверка серии паспорта
    @ParameterizedTest
    @CsvSource({
            "4512, true",
            "0001, true",
            "451, false",
            "45123, false",
            "45a2, false",
            "'', false"
    })
    void isValidPassportSeries(String series, boolean expected) {
        assertEquals(expected, Validators.isValidPassportSeries(series));
    }

    // Проверка номера паспорта
    @ParameterizedTest
    @CsvSource({
            "123456, true",
            "000001, true",
            "12345, false",
            "1234567, false",
            "12a456, false",
            "'', false"
    })
    void isValidPassportNumber(String number, boolean expected) {
        assertEquals(expected, Validators.isValidPassportNumber(number));
    }

    // Проверка кода подразделения
    @ParameterizedTest
    @CsvSource({
            "'450-001', true",
            "'000-000', true",
            "'450001', false",
            "'45-0001', false",
            "'450-01a', false",
            "'', false"
    })
    void isValidDepartmentCode(String code, boolean expected) {
        assertEquals(expected, Validators.isValidDepartmentCode(code));
    }

    // Проверка телефона
    @ParameterizedTest
    @CsvSource({
            "'+79121234567', true",
            "'+79812223344', true",
            "'89121234567', false",
            "'79121234567', false",
            "'+7912123456', false",
            "'+791212345678', false",
            "'+7912123456a', false",
            "'', false"
    })
    void isValidPhone(String phone, boolean expected) {
        assertEquals(expected, Validators.isValidPhone(phone));
    }

    // Проверка даты
    @ParameterizedTest
    @CsvSource({
            "'03.12.2026', true",
            "'01.01.2026', true",
            "'29.02.2024', true",
            "'29.02.2025', false",
            "'32.12.2026', false",
            "'31.04.2026', false",
            "'2026-12-03', false",
            "'3.12.2026', false",
            "'', false"
    })
    void isValidDate(String date, boolean expected) {
        assertEquals(expected, Validators.isValidDate(date));
    }

    // Проверка передачи null
    @Test
    void isNullInvalid() {
        assertFalse(Validators.isValidFullName(null));
        assertFalse(Validators.isValidPassportSeries(null));
        assertFalse(Validators.isValidPassportNumber(null));
        assertFalse(Validators.isValidDepartmentCode(null));
        assertFalse(Validators.isValidPhone(null));
        assertFalse(Validators.isValidDate(null));
    }
}
