package expiryhero;

/** Module owner: Erica. Reports a value the user can correct and enter again. */
public class InvalidInputException extends RuntimeException {
    /** The menu shows this message and lets the student enter the next command. */
    public InvalidInputException(String message) {
        super(message);
    }
}
