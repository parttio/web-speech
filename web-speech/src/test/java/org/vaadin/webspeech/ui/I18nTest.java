package org.vaadin.webspeech.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vaadin.webspeech.RecognitionErrorCode;
import org.vaadin.webspeech.SimulatedSpeech;
import org.vaadin.webspeech.SpeechRecognition;
import org.vaadin.webspeech.TriggerMode;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.i18n.I18NProvider;

class I18nTest {

    private static final Locale ES = Locale.of("es");

    private UI ui;

    @BeforeEach
    void setUp() {
        ui = new UI();
        UI.setCurrent(ui);
    }

    @AfterEach
    void tearDown() {
        UI.setCurrent(null);
    }

    private static I18NProvider provider(Map<String, String> translations, String missing) {
        return new I18NProvider() {
            @Override
            public List<Locale> getProvidedLocales() {
                return List.of(ES);
            }

            @Override
            public String getTranslation(String key, Locale locale, Object... params) {
                return translations.getOrDefault(key, missing.replace("KEY", key));
            }
        };
    }

    @Test
    void usesTheApplicationTranslation() {
        I18NProvider provider = provider(Map.of(DictationButtonI18n.TEXT, "Dictar"), "KEY");
        assertEquals("Dictar", Translations.translate(provider, ES, DictationButtonI18n.TEXT, "Dictate"));
    }

    @Test
    void fallsBackToEnglishWhenTheKeyIsMissing() {
        // What Flow's default provider and others return for a missing key
        for (String missing : List.of("KEY", "!{KEY}!", "!es: KEY", "", "Missing: KEY")) {
            I18NProvider provider = provider(Map.of(), missing);
            assertEquals("Dictate", Translations.translate(provider, ES, DictationButtonI18n.TEXT, "Dictate"),
                    missing);
        }
        assertEquals("Dictate", Translations.translate(null, ES, DictationButtonI18n.TEXT, "Dictate"));
    }

    @Test
    void dictationButtonDefaultsToEnglish() {
        DictationButton button = new DictationButton(new TextArea());
        ui.add(button);
        assertEquals("Dictate", button.getText());
        assertEquals("Tap to dictate, or hold down and speak", button.getTooltip().getText());
    }

    @Test
    void dictationButtonTooltipsSurviveStateChanges() {
        TextArea field = new TextArea();
        DictationButton button = new DictationButton(field);
        ui.add(field, button);
        button.setI18n(new DictationButtonI18n().setText("Dictar").setActiveText("Parar")
                .setTapOrHoldTooltip("Pulsa o mantén").setHoldTooltip("Mantén y habla")
                .setActiveTooltip("Escuchando").setUnsupported("No disponible"));
        assertEquals("Dictar", button.getText());
        assertEquals("Pulsa o mantén", button.getTooltip().getText());

        SpeechRecognition recognition = button.getRecognition();
        SimulatedSpeech.start(recognition);
        assertEquals("Parar", button.getText());
        assertEquals("Escuchando", button.getTooltip().getText());

        SimulatedSpeech.end(recognition);
        assertEquals("Pulsa o mantén", button.getTooltip().getText());

        button.setTriggerMode(TriggerMode.HOLD);
        assertEquals("Mantén y habla", button.getTooltip().getText());

        SimulatedSpeech.error(recognition, RecognitionErrorCode.RECOGNITION_UNAVAILABLE);
        assertFalse(button.isEnabled());
        assertEquals("No disponible", button.getTooltip().getText());
    }

    @Test
    void unsetTextsKeepTheDefaults() {
        DictationButton button = new DictationButton(new TextArea());
        button.setI18n(new DictationButtonI18n().setText("Dictar"));
        assertEquals("Dictar", button.getText());
        assertEquals("Tap to dictate, or hold down and speak", button.getTooltip().getText());
    }

    @Test
    void setTextsIsKeptInTheI18n() {
        DictationButton button = new DictationButton(new TextArea());
        button.setTexts("Dictar", "Parar");
        assertEquals("Dictar", button.getI18n().getText());
        assertEquals("Parar", button.getI18n().getActiveText());
        assertEquals("Dictar", button.getText());
    }

    @Test
    void readAloudButtonUsesI18n() {
        ReadAloudButton button = new ReadAloudButton(() -> "");
        assertEquals("Read aloud", button.getText());
        assertEquals("Read the text aloud", button.getTooltip().getText());

        button.setI18n(new ReadAloudButtonI18n().setText("Leer").setTooltip("Leer el texto en voz alta"));
        assertEquals("Leer", button.getText());
        assertEquals("Leer el texto en voz alta", button.getTooltip().getText());
    }

    @Test
    void selectsTranslateOnlyTheirDefaultLabel() {
        assertEquals("Language", new LanguageSelect().getLabel());
        assertEquals("Voice", new VoiceSelect().getLabel());
        assertEquals("Idioma", new LanguageSelect("Idioma").getLabel());

        VoiceSelect select = new VoiceSelect();
        select.setLabel("Voz");
        ui.add(select);
        ui.setLocale(ES);
        assertEquals("Voz", select.getLabel());
    }
}
