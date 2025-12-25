package com.fastscan.qrcode.language;
import java.util.List;
import java.util.ArrayList;

public class LanguageManager {
    private static List<Language> languages;

    static {
        languages = new ArrayList<>();
        languages.add(new Language("en", "English", "English"));
        languages.add(new Language("vi", "Tiếng Việt", "Vietnamese"));
        languages.add(new Language("ja", "日本語", "Japanese"));
        // Thêm các ngôn ngữ khác ở đây
    }

    public static List<Language> getLanguages() {
        return languages;
    }

    public static Language getLanguageByCode(String code) {
        return languages.stream()
                .filter(lang -> lang.getCode().equals(code))
                .findFirst()
                .orElse(languages.get(0)); // Mặc định trả về ngôn ngữ đầu tiên
    }
}