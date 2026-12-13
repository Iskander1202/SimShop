package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.regex.Pattern;


public final class Validators {
    private static final String NAME_PART = "[А-Яа-яЁё]+(?:-[А-Яа-яЁё]+)*+";
    private static final Pattern FULL_NAME =
            Pattern.compile("^" + NAME_PART + "(?: " + NAME_PART + ")++$");
    private static final Pattern PASSPORT_SERIES = Pattern.compile("^[0-9]{4}$");
    private static final Pattern PASSPORT_NUMBER = Pattern.compile("^[0-9]{6}$");
    private static final Pattern DEPARTMENT_CODE = Pattern.compile("^[0-9]{3}-[0-9]{3}$");
    private static final Pattern PHONE = Pattern.compile("^\\+7[0-9]{10}$");
    private static final Pattern DATE = Pattern.compile("^[0-9]{2}\\.[0-9]{2}\\.[0-9]{4}$");
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Validators() { }


    public static boolean isValidFullName(String s) {
        return s != null && !s.isEmpty() && FULL_NAME.matcher(s).matches();
    }

    public static boolean isValidPassportSeries(String s) {
        return s != null && !s.isEmpty() && PASSPORT_SERIES.matcher(s).matches();
    }

    public static boolean isValidPassportNumber(String s) {
        return s != null && !s.isEmpty() && PASSPORT_NUMBER.matcher(s).matches();
    }

    public static boolean isValidDepartmentCode(String s) {
        return s != null && !s.isEmpty() && DEPARTMENT_CODE.matcher(s).matches();
    }

    public static boolean isValidPhone(String s) {
        return s != null && !s.isEmpty() && PHONE.matcher(s).matches();
    }

    public static boolean isValidDate(String s) {
        if (s == null || !DATE.matcher(s).matches()) {
            return false;
        }
        try {
            return LocalDate.parse(s, DATE_FORMAT).getYear() > 0;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
