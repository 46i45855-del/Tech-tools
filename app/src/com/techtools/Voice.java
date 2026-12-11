package com.techtools;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;

import java.util.Locale;

/** Android's own speech engine. Every spoken message in the app goes through here. */
final class Voice {

    interface Listener {
        void onFinished();
    }

    private final Handler main = new Handler(Looper.getMainLooper());
    private TextToSpeech engine;
    private volatile boolean ready;

    Voice(Context context) {
        engine = new TextToSpeech(context.getApplicationContext(), new TextToSpeech.OnInitListener() {
            @Override
            public void onInit(int status) {
                ready = status == TextToSpeech.SUCCESS;
            }
        });
    }

    boolean isReady() {
        return ready;
    }

    /** Speaks now, replacing anything already speaking. */
    void speak(String text, String languageTag) {
        speak(text, languageTag, null);
    }

    void speak(final String text, final String languageTag, final Listener listener) {
        if (text == null) return;
        final String clean = text.trim();
        if (clean.isEmpty()) return;
        main.post(new Runnable() {
            @Override
            public void run() {
                if (!ready || engine == null) {
                    if (listener != null) listener.onFinished();
                    return;
                }
                engine.stop();
                Locale wanted = Locale.forLanguageTag(languageTag == null || languageTag.isEmpty() ? "en-IN" : languageTag);
                int result = engine.setLanguage(wanted);
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale.getDefault());
                }
                if (listener != null) {
                    engine.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                        @Override public void onStart(String id) { }
                        @Override public void onDone(String id) { listener.onFinished(); }
                        @Override public void onError(String id) { listener.onFinished(); }
                    });
                }
                engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "techtools");
            }
        });
    }

    void stop() {
        main.post(new Runnable() {
            @Override
            public void run() {
                if (engine != null) engine.stop();
            }
        });
    }

    void shutdown() {
        main.post(new Runnable() {
            @Override
            public void run() {
                if (engine != null) {
                    engine.stop();
                    engine.shutdown();
                    engine = null;
                }
            }
        });
    }
}
