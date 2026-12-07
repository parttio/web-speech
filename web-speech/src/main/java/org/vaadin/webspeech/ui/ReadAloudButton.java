package org.vaadin.webspeech.ui;

import java.util.Locale;
import java.util.Objects;

import org.vaadin.webspeech.SpeechSynthesis;
import org.vaadin.webspeech.SynthesisErrorCode;
import org.vaadin.webspeech.Utterance;
import org.vaadin.webspeech.Voice;

import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.function.SerializableSupplier;
import com.vaadin.flow.i18n.LocaleChangeEvent;
import com.vaadin.flow.i18n.LocaleChangeObserver;

/**
 * A button that reads text aloud using speech synthesis. Click again while
 * speaking to stop.
 *
 * <pre>{@code
 * add(new ReadAloudButton(() -> article.getText()));
 * add(new ReadAloudButton(textArea));
 * }</pre>
 * <p>
 * The texts and tooltips come from the application's translations when it
 * has them, see {@link ReadAloudButtonI18n} for the keys, or can be set with
 * {@link #setI18n(ReadAloudButtonI18n)}.
 */
public class ReadAloudButton extends Button implements LocaleChangeObserver {

    private final SerializableSupplier<String> text;
    private Locale lang;
    private Voice voice;
    private Double rate;
    private boolean speaking;
    private boolean unsupported;
    private ReadAloudButtonI18n i18n = new ReadAloudButtonI18n();

    /**
     * @param text supplies the text to read when the button is clicked
     */
    public ReadAloudButton(SerializableSupplier<String> text) {
        this.text = Objects.requireNonNull(text, "text must not be null");
        addClickListener(e -> toggle());
        updateLook();
    }

    /**
     * @param source the field whose value is read
     */
    public ReadAloudButton(HasValue<?, String> source) {
        this(source::getValue);
    }

    private void toggle() {
        if (speaking) {
            SpeechSynthesis.cancel();
            return;
        }
        String value = text.get();
        if (value == null || value.isBlank()) {
            return;
        }
        Utterance.Builder utterance = Utterance.builder(value).lang(lang).voice(voice);
        if (rate != null) {
            utterance.rate(rate);
        }
        setSpeaking(true);
        SpeechSynthesis.speak(utterance.build(), () -> setSpeaking(false), error -> {
            setSpeaking(false);
            if (error.code() == SynthesisErrorCode.SYNTHESIS_UNAVAILABLE) {
                unsupported = true;
                setEnabled(false);
                updateLook();
            }
        });
    }

    private void setSpeaking(boolean speaking) {
        this.speaking = speaking;
        updateLook();
    }

    @Override
    public void localeChange(LocaleChangeEvent event) {
        updateLook();
    }

    private String text(String explicit, String key, String fallback) {
        return Translations.get(getLocale(), explicit, key, fallback);
    }

    private void updateLook() {
        setText(speaking ? text(i18n.getActiveText(), ReadAloudButtonI18n.ACTIVE_TEXT, "Stop reading")
                : text(i18n.getText(), ReadAloudButtonI18n.TEXT, "Read aloud"));
        setIcon((speaking ? VaadinIcon.STOP : VaadinIcon.PLAY).create());
        if (unsupported) {
            setTooltipText(text(i18n.getUnsupported(), ReadAloudButtonI18n.UNSUPPORTED,
                    "Speech synthesis is not supported by this browser"));
        } else if (speaking) {
            setTooltipText(text(i18n.getActiveTooltip(), ReadAloudButtonI18n.ACTIVE_TOOLTIP, "Stop reading"));
        } else {
            setTooltipText(text(i18n.getTooltip(), ReadAloudButtonI18n.TOOLTIP, "Read the text aloud"));
        }
    }

    /**
     * @param lang the language, or {@code null} for the voice's or the page's
     *             language
     */
    public void setLang(Locale lang) {
        this.lang = lang;
    }

    /**
     * @param voice the voice, or {@code null} for the browser's choice
     */
    public void setVoice(Voice voice) {
        this.voice = voice;
    }

    /**
     * @param rate speaking rate, 0.1 - 10, 1 is normal, or {@code null} for
     *             default
     */
    public void setRate(Double rate) {
        this.rate = rate;
    }

    /**
     * Sets the button texts. Same as setting them with {@link #setI18n}.
     *
     * @param idleText   text when not speaking, default "Read aloud"
     * @param activeText text when speaking, default "Stop reading"
     */
    public void setTexts(String idleText, String activeText) {
        i18n.setText(idleText).setActiveText(activeText);
        updateLook();
    }

    /**
     * Sets the texts and tooltips. Texts left {@code null} come from the
     * application's translations or the English defaults.
     *
     * @param i18n the texts
     */
    public void setI18n(ReadAloudButtonI18n i18n) {
        this.i18n = Objects.requireNonNull(i18n, "i18n must not be null");
        updateLook();
    }

    /**
     * @return the texts set with {@link #setI18n}, changes take effect on the
     *         next call to {@link #setI18n}
     */
    public ReadAloudButtonI18n getI18n() {
        return i18n;
    }
}
