package expiryhero;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.Locale;

/** Module owner: Erica. Keep the calendar logic in one place. */
public class DateHelper {
    private DateHelper() {
    }

    /** Check each character of YYYY-MM-DD before asking the calendar to validate the date. */
    private static boolean hasDateFormat(String text) {
        if (text == null || text.length() != 10 || text.startsWith("0000")) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            if (i == 4 || i == 7) {
                if (character != '-') {
                    return false;
                }
            } else if (character < '0' || character > '9') {
                return false;
            }
        }
        return true;
    }

    /** The sole method that calculates with LocalDate. It rejects impossible printed dates. */
    public static int daysLeft(String printedDate) {
        if (!hasDateFormat(printedDate)) {
            throw new InvalidInputException("Enter a printed date in YYYY-MM-DD format.");
        }
        try {
            LocalDate expiry = LocalDate.parse(printedDate);
            LocalDate today = LocalDate.now();
            // Subtract whole calendar days. Today gives zero and yesterday gives minus one.
            return (int) (expiry.toEpochDay() - today.toEpochDay());
        }
        catch (DateTimeParseException ex) {
            throw new InvalidInputException("Enter a real calendar date in YYYY-MM-DD format.");
        }
    }

    /** Store the local action date in the same format as the printed date. */
    public static String today() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
        return format.format(new Date());
    }
}
