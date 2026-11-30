package expiryhero.settings;

/** Session-wide warning threshold. Does not change printed expiry dates. */
public final class ExpiryPreferences {
    private static volatile int alertDays = 3;
    private ExpiryPreferences() {}
    public static int getAlertDays() { return alertDays; }
    public static boolean isSupported(int days) { return days == 1 || days == 3 || days == 5 || days == 7 || days == 14; }
    public static void setAlertDays(int days) {
        if (!isSupported(days))
            throw new IllegalArgumentException("Unsupported alert period");
        alertDays = days;
    }
}
