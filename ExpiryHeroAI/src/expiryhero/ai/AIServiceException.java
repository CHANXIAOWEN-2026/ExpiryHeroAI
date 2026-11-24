package expiryhero.ai;

/** Module owner: Yj. Signals that the menus should use the local alternative. */
public class AIServiceException extends Exception {
    private static final long serialVersionUID = 1L;

    /** Keep a short reason the student can read when the feature switches to offline rules. */
    public AIServiceException(String message) {
        super(message);
    }
}
