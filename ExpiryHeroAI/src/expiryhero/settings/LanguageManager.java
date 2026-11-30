package expiryhero.settings;
public final class LanguageManager {
 private final AppSettings settings;
 public LanguageManager(AppSettings settings){this.settings=settings;}
 private static final String[] KEYS={"title","subtitle","general","language","note","about","version"};
 private static final String[][] VALUES={
 {"Settings","Manage your application preferences.","General Preferences","Display Language","Language applies to Settings for now.","About ExpiryHero AI","ExpiryHero AI v1.0"},
 {"Tetapan","Urus keutamaan aplikasi anda.","Keutamaan Umum","Bahasa Paparan","Bahasa digunakan pada Tetapan buat masa ini.","Tentang ExpiryHero AI","ExpiryHero AI v1.0"},
 {"设置","管理应用程序偏好。","常规偏好","显示语言","目前语言设置仅适用于设置页面。","关于 ExpiryHero AI","ExpiryHero AI v1.0"},
 {"அமைப்புகள்","பயன்பாட்டு விருப்பங்களை நிர்வகிக்கவும்.","பொதுவான விருப்பங்கள்","காட்சி மொழி","தற்போது மொழி அமைப்புகள் பக்கத்திற்கு மட்டுமே பொருந்தும்.","ExpiryHero AI பற்றி","ExpiryHero AI v1.0"}
 };
 public String text(String key){int lang=0;switch(settings.getLanguage()){case "ms":lang=1;break;case "zh":lang=2;break;case "ta":lang=3;break;}for(int i=0;i<KEYS.length;i++)if(KEYS[i].equals(key))return VALUES[lang][i];throw new java.util.MissingResourceException("Unknown translation",LanguageManager.class.getName(),key);}
}
