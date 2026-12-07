package org.vaadin.webspeech.ui;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.vaadin.webspeech.RecognitionErrorCode;
import org.vaadin.webspeech.RecognitionOptions;
import org.vaadin.webspeech.SpeechRecognition;
import org.vaadin.webspeech.SpeechSupport;
import org.vaadin.webspeech.TriggerMode;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.i18n.LocaleChangeEvent;
import com.vaadin.flow.i18n.LocaleChangeObserver;

/**
 * A button that dictates text into a field using speech recognition. Tap to
 * start and tap again to stop, or hold it down while speaking; Escape
 * cancels. The field is updated in the
 * browser while the user speaks, and the final text is set to it on the
 * server when dictation ends.
 *
 * <pre>{@code
 * TextArea notes = new TextArea("Notes");
 * add(notes, new DictationButton(notes));
 * }</pre>
 * <p>
 * After a tap, the button keeps listening until tapped again; for a single request (a
 * search box, a command), use {@link #setContinuous(boolean) setContinuous(false)}.
 * <p>
 * The browser starts listening directly when the button is pressed, without a
 * server round trip. With {@link #setTriggerMode(TriggerMode) TriggerMode.HOLD},
 * it works only as push-to-talk. A button that acts on the dictated text
 * should use {@link SpeechRecognition#finishBefore(Component)
 * getRecognition().finishBefore(button)}. For more control, use {@link #getRecognition()},
 * e.g. for a {@link SpeechRecognition#setServerFallback server fallback}.
 * <p>
 * The texts and tooltips come from the application's translations when it
 * has them, see {@link DictationButtonI18n} for the keys, or can be set with
 * {@link #setI18n(DictationButtonI18n)}.
 */
public class DictationButton extends Button implements LocaleChangeObserver {

    private final HasValue<?, String> target;
    private final SpeechRecognition recognition;
    private TriggerMode triggerMode = TriggerMode.TAP_OR_HOLD;
    private boolean append = true;
    private boolean iconOnly;
    private List<ButtonVariant> activeVariants = List.of(ButtonVariant.ERROR);
    private DictationButtonI18n i18n = new DictationButtonI18n();
    private boolean unsupported;
    private String textBefore = "";

    /**
     * Creates a dictation button that keeps listening until stopped, shows
     * the text in the field while the user speaks, and stops speech synthesis
     * when dictation starts.
     *
     * @param target the field to write the recognized text to
     */
    public DictationButton(HasValue<?, String> target) {
        this(target, RecognitionOptions.builder().continuous(true).interimResults(true).cancelSpeechOnStart(true)
                .build());
    }

    /**
     * Creates a dictation button with the given recognition options.
     *
     * @param target  the field to write the recognized text to
     * @param options the recognition options
     */
    public DictationButton(HasValue<?, String> target, RecognitionOptions options) {
        this.target = Objects.requireNonNull(target, "target must not be null");
        recognition = SpeechRecognition.create(this, options);
        if (target instanceof Component) {
            // Updated in the browser, only final results go to the server
            recognition.setLiveTarget(target, append);
            recognition.setInterimResultsToServer(false);
        } else {
            recognition.addActiveChangeListener(active -> {
                if (active) {
                    String current = target.getValue();
                    textBefore = append && current != null ? current : "";
                }
            });
            recognition.addResultListener(result -> updateTarget());
            recognition.addEndListener(transcript -> updateTarget());
        }
        recognition.addActiveChangeListener(active -> updateLook());
        recognition.addErrorListener(error -> {
            if (error.code() == RecognitionErrorCode.RECOGNITION_UNAVAILABLE) {
                markUnsupported();
            }
        });
        recognition.bindTrigger(this, triggerMode);
        updateLook();
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        SpeechRecognition.whenSupportKnown(attachEvent.getUI(), support -> {
            if (support == SpeechSupport.UNSUPPORTED && recognition.getServerFallback() == null) {
                markUnsupported();
            }
        });
    }

    @Override
    public void localeChange(LocaleChangeEvent event) {
        updateLook();
    }

    private void markUnsupported() {
        unsupported = true;
        setEnabled(false);
        updateLook();
    }

    private String text(String explicit, String key, String fallback) {
        return Translations.get(getLocale(), explicit, key, fallback);
    }

    private void updateTarget() {
        String text = Stream.of(textBefore, recognition.getTranscript(), recognition.getInterimTranscript())
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(" "));
        target.setValue(text);
    }

    private void updateLook() {
        boolean active = recognition.isActive();
        String text = active ? text(i18n.getActiveText(), DictationButtonI18n.ACTIVE_TEXT, "Stop dictation")
                : text(i18n.getText(), DictationButtonI18n.TEXT, "Dictate");
        if (iconOnly) {
            setText(null);
            setAriaLabel(text);
        } else {
            setText(text);
            setAriaLabel(null);
        }
        setIcon((active ? VaadinIcon.STOP : VaadinIcon.MICROPHONE).create());
        activeVariants.forEach(variant -> {
            if (active) {
                addThemeVariants(variant);
            } else {
                removeThemeVariants(variant);
            }
        });
        if (unsupported) {
            setTooltipText(text(i18n.getUnsupported(), DictationButtonI18n.UNSUPPORTED,
                    "Speech recognition is not supported by this browser"));
        } else if (active) {
            setTooltipText(text(i18n.getActiveTooltip(), DictationButtonI18n.ACTIVE_TOOLTIP,
                    "Stop listening, Escape to cancel"));
        } else {
            setTooltipText(switch (triggerMode) {
                case HOLD -> text(i18n.getHoldTooltip(), DictationButtonI18n.HOLD_TOOLTIP, "Hold down and speak");
                case TAP_OR_HOLD -> text(i18n.getTapOrHoldTooltip(), DictationButtonI18n.TAP_OR_HOLD_TOOLTIP,
                        "Tap to dictate, or hold down and speak");
                case TOGGLE -> text(i18n.getToggleTooltip(), DictationButtonI18n.TOGGLE_TOOLTIP,
                        "Dictate text using your microphone");
            });
        }
    }

    /**
     * @param lang the language to recognize, or {@code null} for the browser's
     *             language. Takes effect on the next start.
     */
    public void setLang(Locale lang) {
        recognition.setOptions(recognition.getOptions().toBuilder().lang(lang).build());
    }

    /**
     * By default the button keeps listening until it is clicked again, for
     * dictating longer text. For a single request, e.g. in a search box or a
     * command field, use {@code false}: the session ends when the user pauses,
     * and an {@link SpeechRecognition#addEndListener end listener} can act on
     * the text.
     *
     * <pre>{@code
     * DictationButton mic = new DictationButton(search);
     * mic.setContinuous(false);
     * mic.getRecognition().addEndListener(text -> runSearch(search.getValue()));
     * }</pre>
     *
     * @param continuous {@code true} (default) to listen until stopped,
     *                   {@code false} to stop after the first phrase. Takes
     *                   effect on the next start.
     */
    public void setContinuous(boolean continuous) {
        recognition.setOptions(recognition.getOptions().toBuilder().continuous(continuous).build());
    }

    /**
     * @param append {@code true} (default) to add the dictated text after the
     *               existing value, {@code false} to replace the value
     */
    public void setAppend(boolean append) {
        this.append = append;
        if (target instanceof Component) {
            recognition.setLiveTarget(target, append);
        }
    }

    /**
     * @param triggerMode {@link TriggerMode#TAP_OR_HOLD} (default) for
     *                    both tapping and holding, {@link TriggerMode#TOGGLE}
     *                    to start and stop with clicks only,
     *                    {@link TriggerMode#HOLD} for push-to-talk only
     */
    public void setTriggerMode(TriggerMode triggerMode) {
        this.triggerMode = Objects.requireNonNull(triggerMode, "triggerMode must not be null");
        recognition.bindTrigger(this, triggerMode);
        updateLook();
    }

    /**
     * Shows only the icon, e.g. for a button in a field's suffix. The texts
     * are still used as the accessible name.
     *
     * @param iconOnly {@code true} to hide the text
     */
    public void setIconOnly(boolean iconOnly) {
        this.iconOnly = iconOnly;
        updateLook();
    }

    /**
     * Sets the theme variants used while listening, by default
     * {@link ButtonVariant#ERROR}. Call without arguments to keep the button's
     * own look while listening.
     *
     * @param variants the variants
     */
    public void setActiveVariants(ButtonVariant... variants) {
        if (recognition.isActive()) {
            activeVariants.forEach(this::removeThemeVariants);
        }
        activeVariants = List.of(variants);
        updateLook();
    }

    /**
     * Sets the button texts. With {@link #setIconOnly(boolean)} they are the
     * accessible name. Same as setting them with {@link #setI18n}.
     *
     * @param idleText   text when not listening, default "Dictate"
     * @param activeText text when listening, default "Stop dictation"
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
    public void setI18n(DictationButtonI18n i18n) {
        this.i18n = Objects.requireNonNull(i18n, "i18n must not be null");
        updateLook();
    }

    /**
     * @return the texts set with {@link #setI18n}, changes take effect on the
     *         next call to {@link #setI18n}
     */
    public DictationButtonI18n getI18n() {
        return i18n;
    }

    /**
     * @return the underlying recognition session, e.g. for adding listeners
     */
    public SpeechRecognition getRecognition() {
        return recognition;
    }
}
