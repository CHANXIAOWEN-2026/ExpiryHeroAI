package expiryhero.settings;
import java.util.*;
public final class LanguageManager {
    private final AppSettings settings;
    public LanguageManager(AppSettings settings){this.settings=settings;}
    public String text(String key){return ResourceBundle.getBundle("expiryhero.lang.messages",Locale.forLanguageTag(settings.getLanguage()),ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES)).getString(key);}
}
