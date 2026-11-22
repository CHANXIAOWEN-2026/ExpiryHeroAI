package expiryhero;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Module owner: Erica. Keep the calendar logic in one place. */
public class DateHelper {
    private DateHelper() {
    }

    /** Count whole calendar days from today to the printed date. */
    public static int daysLeft(String printedDate) {
        if (printedDate == null || printedDate.length() != 10) {
            throw new InvalidInputException("Enter the printed date in YYYY-MM-DD format.");
        }
        try {
            LocalDate expiry = LocalDate.parse(printedDate);
            if (expiry.getYear() < 1) {
                throw new InvalidInputException("The printed year must be positive.");
            }
            return (int) (expiry.toEpochDay() - LocalDate.now().toEpochDay());
        } catch (DateTimeParseException error) {
            throw new InvalidInputException("Enter a real calendar date in YYYY-MM-DD format.");
        }
    }

    /** Store the local action date in the same format as the printed date. */
    public static String today() {
        return LocalDate.now().toString();
    }
}
