package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DateUtil {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static String format(LocalDate date) {
        return date != null ? date.format(formatter) : "";
    }

    public static LocalDate parse(String str) {
        return str != null && !str.isEmpty() ? LocalDate.parse(str, formatter) : null;
    }
}
