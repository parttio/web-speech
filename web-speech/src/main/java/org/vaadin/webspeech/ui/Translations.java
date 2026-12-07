package org.vaadin.webspeech.ui;

import java.util.Locale;

import com.vaadin.flow.i18n.I18NProvider;
import com.vaadin.flow.server.VaadinService;

/**
 * Resolves the texts of the components: a text set through the i18n object,
 * otherwise the application's translation for the key, otherwise the English
 * default.
 */
final class Translations {

    private Translations() {
    }

    static String get(Locale locale, String explicit, String key, String fallback) {
        if (explicit != null) {
            return explicit;
        }
        VaadinService service = VaadinService.getCurrent();
        I18NProvider provider = service == null || service.getInstantiator() == null ? null
                : service.getInstantiator().getI18NProvider();
        return translate(provider, locale, key, fallback);
    }

    static String translate(I18NProvider provider, Locale locale, String key, String fallback) {
        if (provider == null) {
            return fallback;
        }
        String value = provider.getTranslation(key, locale);
        // Providers report a missing key in different ways: the key itself,
        // "!{key}!" or "!en: key" in the default one
        return value == null || value.isBlank() || value.contains(key) ? fallback : value;
    }
}
