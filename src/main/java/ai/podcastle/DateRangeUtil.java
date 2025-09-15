package ai.podcastle;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class DateRangeUtil {
    private static final DateTimeFormatter HUMAN_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter AMPLITUDE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd'T'HH");

    public static String bringToFormat(String dateAsString) {
        LocalDate date = LocalDate.parse(dateAsString, HUMAN_FORMAT);
        return date.atStartOfDay().format(AMPLITUDE_FORMAT);
    }

    public static Map<String, String> getStartAndEndDates(int days) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startDay = now.minusDays(days).withHour(0);
        LocalDateTime endDay = startDay.plusDays(days - 1).withHour(23);

        return Map.of("startDate", startDay.format(AMPLITUDE_FORMAT),
                "endDate", endDay.format(AMPLITUDE_FORMAT));
    }

    public static String getStartDate(Map<String, String> startAndEndDates) {
        return startAndEndDates.get("startDate");
    }

    public static String getEndDate(Map<String, String> startAndEndDates) {
        return startAndEndDates.get("endDate");
    }
}



