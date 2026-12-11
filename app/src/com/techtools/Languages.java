package com.techtools;

/** The languages the translator offers, in the order the dropdown shows them. */
final class Languages {

    static final class Language {
        final String code;
        final String label;
        final String speech;

        Language(String code, String label, String speech) {
            this.code = code;
            this.label = label;
            this.speech = speech;
        }
    }

    static final Language[] ALL = new Language[] {
            new Language("af", "Afrikaans", "af"),
            new Language("ar", "Arabic, العربية", "ar"),
            new Language("as", "Assamese, অসমীয়া", "as-IN"),
            new Language("bn", "Bengali, বাংলা", "bn-IN"),
            new Language("bho", "Bhojpuri, भोजपुरी", "hi-IN"),
            new Language("zh-CN", "Chinese, Simplified, 简体中文", "zh-CN"),
            new Language("zh-TW", "Chinese, Traditional, 繁體中文", "zh-TW"),
            new Language("nl", "Dutch, Nederlands", "nl"),
            new Language("en", "English", "en-IN"),
            new Language("fr", "French, Français", "fr"),
            new Language("de", "German, Deutsch", "de"),
            new Language("gu", "Gujarati, ગુજરાતી", "gu-IN"),
            new Language("hi", "Hindi, हिन्दी", "hi-IN"),
            new Language("id", "Indonesian", "id"),
            new Language("it", "Italian, Italiano", "it"),
            new Language("ja", "Japanese, 日本語", "ja"),
            new Language("kn", "Kannada, ಕನ್ನಡ", "kn-IN"),
            new Language("ko", "Korean, 한국어", "ko"),
            new Language("ml", "Malayalam, മലയാളം", "ml-IN"),
            new Language("mr", "Marathi, मराठी", "mr-IN"),
            new Language("ne", "Nepali, नेपाली", "ne-NP"),
            new Language("or", "Odia, ଓଡ଼ିଆ", "or-IN"),
            new Language("fa", "Persian, فارسی", "fa"),
            new Language("pl", "Polish, Polski", "pl"),
            new Language("pt", "Portuguese, Português", "pt"),
            new Language("pa", "Punjabi, ਪੰਜਾਬੀ", "pa-IN"),
            new Language("ru", "Russian, Русский", "ru"),
            new Language("sa", "Sanskrit, संस्कृतम्", "hi-IN"),
            new Language("sd", "Sindhi, سنڌي", "sd"),
            new Language("si", "Sinhala, සිංහල", "si-LK"),
            new Language("es", "Spanish, Español", "es"),
            new Language("sw", "Swahili, Kiswahili", "sw"),
            new Language("ta", "Tamil, தமிழ்", "ta-IN"),
            new Language("te", "Telugu, తెలుగు", "te-IN"),
            new Language("th", "Thai, ไทย", "th"),
            new Language("tr", "Turkish, Türkçe", "tr"),
            new Language("uk", "Ukrainian, Українська", "uk"),
            new Language("ur", "Urdu, اردو", "ur-IN"),
            new Language("vi", "Vietnamese, Tiếng Việt", "vi"),
    };

    private Languages() { }

    static String[] labels() {
        String[] out = new String[ALL.length];
        for (int i = 0; i < ALL.length; i++) out[i] = ALL[i].label;
        return out;
    }

    static Language byCode(String code) {
        for (Language language : ALL) {
            if (language.code.equals(code)) return language;
        }
        return ALL[0];
    }

    static String nameOf(String code) {
        return byCode(code).label.split(",")[0].trim();
    }

    static String speechOf(String code) {
        return byCode(code).speech;
    }
}
