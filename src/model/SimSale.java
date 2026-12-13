package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public record SimSale(LocalDate date,
                      String fullName,
                      String passportSeries,
                      String passportNumber,
                      String departmentCode,
                      String phone,
                      String tariff,
                      int price) {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.uuuu");

    public String toLine() {
        return String.join("; ", date.format(DATE), fullName, passportSeries,
                passportNumber, departmentCode, phone, tariff);
    }
}

