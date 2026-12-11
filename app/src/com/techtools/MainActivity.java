package com.techtools;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Tech Tools: a native app for visually impaired users. No web view, no sign-in, no browser anywhere. */
public class MainActivity extends Activity {

    private static final int PICK_PHOTO = 7701;

    private static final String YOUTUBE = "https://youtube.com/@satyamtechnicleforvi";
    private static final String WHATSAPP_CHANNEL = "https://whatsapp.com/channel/0029VbDU5085kg77Qfqulx3v";
    private static final String WHATSAPP_GROUP = "https://chat.whatsapp.com/GADMYyG0zowLXCn2CCuAhQ?s=cl&p=a&ia";

    private static final String WELCOME_SPEECH = "Welcome. Tech Tools is an app for visually impaired users. "
            + "It is a technical project, and its tools work with voice and with screen readers. "
            + "Developed by Satyam Technical for VI Team. Press OK, continue, to go ahead.";

    private Voice voice;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    private FrameLayout content;
    private LinearLayout tabBar;

    private String tab = "home";

    private String translatorText = "";
    private int translatorLanguage = 12;
    private String photoKey = "";
    private TextView photoResult;
    private String photoText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        voice = new Voice(this);
        showWelcome();
    }

    @Override
    protected void onDestroy() {
        voice.shutdown();
        worker.shutdownNow();
        super.onDestroy();
    }

    // ---------------------------------------------------------------- screens

    private void setScreen(View view) {
        setContentView(view);
    }

    private void showWelcome() {
        LinearLayout column = Ui.column(this);
        final TextView title = Ui.heading(this, "Tech Tools", true);
        Ui.add(column, title);
        Ui.add(column, Ui.body(this,
                "Welcome. Tech Tools is an app for visually impaired users. It is a technical project, "
                        + "and its tools work with voice and with screen readers."));
        Ui.add(column, Ui.body(this, "Developed by Satyam Technical for VI Team"));
        Ui.gap(this, column, 16);

        Button ok = Ui.primaryButton(this, "OK, continue");
        ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showShell();
            }
        });
        Ui.add(column, ok);

        Button read = Ui.button(this, "Read this page aloud");
        read.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                voice.speak(WELCOME_SPEECH, "en-IN");
            }
        });
        Ui.add(column, read);

        setScreen(Ui.scroll(this, column));
        focusView(title);
    }

    private void showShell() {
        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setBackgroundColor(Ui.PAPER);

        TextView appTitle = Ui.heading(this, "Tech Tools", true);
        appTitle.setPadding(Ui.dp(this, 20), Ui.dp(this, 16), Ui.dp(this, 20), Ui.dp(this, 4));
        shell.addView(appTitle, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        tabBar = new LinearLayout(this);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), Ui.dp(this, 8));
        addTab("Home", "home");
        addTab("Tools", "tools");
        addTab("More", "more");
        shell.addView(tabBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        content = new FrameLayout(this);
        shell.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setScreen(shell);
        showTab("home");
    }

    private void addTab(String label, final String id) {
        Button tabButton = Ui.button(this, label);
        tabButton.setTag(id);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.setMargins(Ui.dp(this, 4), 0, Ui.dp(this, 4), 0);
        tabButton.setLayoutParams(params);
        tabButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showTab(id);
            }
        });
        tabBar.addView(tabButton);
    }

    private void showTab(String id) {
        tab = id;
        if (tabBar != null) {
            for (int i = 0; i < tabBar.getChildCount(); i++) {
                View child = tabBar.getChildAt(i);
                boolean chosen = id.equals(child.getTag());
                child.setSelected(chosen);
                child.setBackgroundColor(chosen ? Ui.INK : Ui.PAPER);
                if (child instanceof Button) {
                    ((Button) child).setTextColor(chosen ? android.graphics.Color.WHITE : Ui.INK);
                }
            }
        }
        View screen;
        if ("tools".equals(id)) screen = toolsScreen();
        else if ("more".equals(id)) screen = moreScreen();
        else screen = homeScreen();
        content.removeAllViews();
        content.addView(screen, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private View homeScreen() {
        LinearLayout column = Ui.column(this);
        TextView title = Ui.heading(this, "Home", true);
        Ui.add(column, title);

        Ui.add(column, Ui.heading(this, "Privacy notice", false));
        Ui.add(column, Ui.body(this, "\u2022  This app does not save anything on your phone. Your text disappears when you close the app."));
        Ui.add(column, Ui.body(this, "\u2022  The app never opens the camera or microphone by itself."));
        Ui.add(column, Ui.body(this, "\u2022  There is no login inside the app."));
        Ui.add(column, Ui.body(this, "\u2022  No ads, no payment."));

        Ui.add(column, Ui.heading(this, "About", false));
        Ui.add(column, Ui.body(this, "Tech Tools is an app for visually impaired users. It works with voice and with screen readers."));
        return Ui.scroll(this, column);
    }

    private View toolsScreen() {
        LinearLayout column = Ui.column(this);
        TextView title = Ui.heading(this, "Tools", true);
        Ui.add(column, title);

        Button translator = Ui.rowButton(this, "Text Translator");
        translator.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showTranslator();
            }
        });
        Ui.add(column, translator);

        Button imageReader = Ui.rowButton(this, "Image Reader");
        imageReader.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showImageReader();
            }
        });
        Ui.add(column, imageReader);

        Button cashReader = Ui.rowButton(this, "Cash Reader");
        cashReader.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                voice.speak("Cash Reader is not ready yet. It needs a model trained on thousands of photos "
                        + "of Indian notes, and that model is not inside the app yet.", "en-IN");
            }
        });
        Ui.add(column, cashReader);

        Button talkingCamera = Ui.rowButton(this, "Talking Camera");
        talkingCamera.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                voice.speak("Talking Camera is not ready yet. It needs a vision service that understands a photo. "
                        + "That service runs over the internet and charges for each photo.", "en-IN");
            }
        });
        Ui.add(column, talkingCamera);
        return Ui.scroll(this, column);
    }

    private View moreScreen() {
        LinearLayout column = Ui.column(this);
        Ui.add(column, Ui.heading(this, "More", true));

        Ui.add(column, linkButton("YouTube channel", YOUTUBE));
        Ui.add(column, linkButton("WhatsApp channel", WHATSAPP_CHANNEL));
        Ui.add(column, linkButton("WhatsApp group", WHATSAPP_GROUP));
        return Ui.scroll(this, column);
    }

    private Button linkButton(String label, final String address) {
        Button button = Ui.rowButton(this, label);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(address)));
                } catch (Exception noBrowser) {
                    voice.speak("No app on this phone can open that link.", "en-IN");
                }
            }
        });
        return button;
    }

    // -------------------------------------------------------------- translator

    private void showTranslator() {
        LinearLayout column = Ui.column(this);
        Ui.add(column, backButton("Back to tools"));

        final TextView title = Ui.heading(this, "Text Translator", true);
        Ui.add(column, title);

        Ui.add(column, Ui.heading(this, "Type and paste your text", false));
        final EditText input = Ui.edit(this, "Type or paste here", 5);
        input.setText(translatorText);
        Ui.add(column, input);

        Ui.add(column, Ui.heading(this, "Target language", false));
        final Spinner languages = Ui.spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, Languages.labels());
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        languages.setAdapter(adapter);
        languages.setSelection(translatorLanguage);
        languages.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                translatorLanguage = position;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
        Ui.add(column, languages);

        final TextView status = Ui.status(this);
        Ui.gap(this, column, 12);

        Button translate = Ui.primaryButton(this, "Translate");
        translate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                translatorText = input.getText().toString();
                if (translatorText.trim().isEmpty()) {
                    say(status, "Write or paste the text first.");
                    return;
                }
                Languages.Language target = Languages.ALL[translatorLanguage];
                say(status, "Translating, please wait.");
                worker.execute(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            final Net.Translation result = Net.translate(translatorText, target.code);
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    showTranslation(translatorText, result.text, result.detected, target.code);
                                }
                            });
                        } catch (final Net.NetException problem) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    say(status, problem.kind.equals("unreachable")
                                            ? "The translation service is not answering. Check the internet and try again."
                                            : "The translation did not work. Try again.");
                                }
                            });
                        }
                    }
                });
            }
        });
        Ui.add(column, translate);
        Ui.add(column, status);

        setScreen(Ui.scroll(this, column));
        focusView(title);
    }

    private void showTranslation(final String original, final String translated,
                                 final String detectedCode, final String targetCode) {
        LinearLayout column = Ui.column(this);
        Ui.add(column, backButton("Back to tools"));

        final TextView title = Ui.heading(this, "Result", true);
        Ui.add(column, title);

        String detectedName = detectedCode == null || detectedCode.isEmpty()
                ? "the original language" : Languages.nameOf(detectedCode);
        Ui.add(column, Ui.body(this, "Detected language: " + detectedName
                + ". Translated into: " + Languages.nameOf(targetCode) + "."));

        Ui.add(column, Ui.heading(this, "Original", false));
        Ui.add(column, Ui.body(this, original));
        Button copyOriginal = Ui.button(this, "Copy original");
        copyOriginal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copy(original, "Original copied.");
            }
        });
        Ui.add(column, copyOriginal);
        Button readOriginal = Ui.button(this, "Read original");
        readOriginal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String tag = detectedCode == null || detectedCode.isEmpty() ? "en-IN" : Languages.speechOf(detectedCode);
                voice.speak(original, tag);
            }
        });
        Ui.add(column, readOriginal);

        Ui.add(column, Ui.heading(this, "Translated", false));
        Ui.add(column, Ui.body(this, translated));
        Button copyTranslated = Ui.button(this, "Copy translated");
        copyTranslated.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copy(translated, "Translation copied.");
            }
        });
        Ui.add(column, copyTranslated);
        Button readTranslated = Ui.button(this, "Read translated");
        readTranslated.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                voice.speak(translated, Languages.speechOf(targetCode));
            }
        });
        Ui.add(column, readTranslated);
        Button stop = Ui.button(this, "Stop");
        stop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                voice.stop();
            }
        });
        Ui.add(column, stop);

        Ui.gap(this, column, 12);
        Button again = Ui.primaryButton(this, "Translate another text");
        again.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                voice.stop();
                showTranslator();
            }
        });
        Ui.add(column, again);

        setScreen(Ui.scroll(this, column));
        focusView(title);
        voice.speak(translated, Languages.speechOf(targetCode));
    }

    // ------------------------------------------------------------ image reader

    private void showImageReader() {
        LinearLayout column = Ui.column(this);
        Ui.add(column, backButton("Back to tools"));

        final TextView title = Ui.heading(this, "Image Reader", true);
        Ui.add(column, title);

        Ui.add(column, Ui.heading(this, "Free key", false));
        Ui.add(column, Ui.note(this, "Reading photos needs a free key from OCR.space. "
                + "The key is kept in this visit only and is sent only to OCR.space."));
        final EditText keyField = Ui.singleLine(this, "Your OCR.space key");
        keyField.setText(photoKey);
        Ui.add(column, keyField);

        Ui.add(column, Ui.heading(this, "Photo to read", false));
        Button choose = Ui.primaryButton(this, "Choose photo");
        choose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                photoKey = keyField.getText().toString().trim();
                if (photoKey.isEmpty()) {
                    String message = "Reading photos needs a free key from OCR.space. "
                            + "It is free and takes about a minute. Enter your key above, then choose the photo again.";
                    Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
                    voice.speak(message, "en-IN");
                    keyField.requestFocus();
                    return;
                }
                Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
                pick.addCategory(Intent.CATEGORY_OPENABLE);
                pick.setType("image/*");
                try {
                    startActivityForResult(Intent.createChooser(pick, "Choose photo"), PICK_PHOTO);
                } catch (Exception noPicker) {
                    voice.speak("No app on this phone can choose a photo.", "en-IN");
                }
            }
        });
        Ui.add(column, choose);
        Ui.add(column, Ui.note(this, "The photo you choose is sent to an online service to be read."));

        Ui.add(column, Ui.heading(this, "Text in the photo", false));
        photoResult = Ui.body(this, photoText.isEmpty() ? "No text yet." : photoText);
        photoResult.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        Ui.add(column, photoResult);

        Button readAgain = Ui.button(this, "Read it again");
        readAgain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (photoText.isEmpty()) {
                    voice.speak("There is no text to read yet.", "en-IN");
                    return;
                }
                voice.speak(photoText, "en-IN");
            }
        });
        Ui.add(column, readAgain);

        Button stop = Ui.button(this, "Stop");
        stop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                voice.stop();
            }
        });
        Ui.add(column, stop);

        Button clear = Ui.button(this, "Clear");
        clear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                photoText = "";
                if (photoResult != null) photoResult.setText("No text yet.");
                voice.speak("Cleared. Choose another photo.", "en-IN");
            }
        });
        Ui.add(column, clear);

        setScreen(Ui.scroll(this, column));
        focusView(title);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == PICK_PHOTO) {
            if (resultCode != RESULT_OK || data == null || data.getData() == null) {
                voice.speak("No photo chosen.", "en-IN");
                return;
            }
            readPhoto(data.getData());
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void readPhoto(final Uri uri) {
        final String key = photoKey;
        if (key.isEmpty()) return;
        if (photoResult != null) photoResult.setText("Reading the photo, please wait.");
        voice.speak("Reading the photo, please wait.", "en-IN");
        worker.execute(new Runnable() {
            @Override
            public void run() {
                String message = null;
                String text = "";
                try {
                    byte[] jpeg = Photos.prepare(MainActivity.this, uri);
                    text = Net.readPhoto(jpeg, key, "eng");
                    if (text.isEmpty()) text = Net.readPhoto(jpeg, key, "hin");
                    if (text.isEmpty()) message = "No text found in this photo. Try a closer, brighter photo.";
                } catch (Net.NetException problem) {
                    if (problem.kind.equals("busy")) {
                        message = "The free reading service is busy right now. Wait a minute, then try again.";
                    } else if (problem.kind.equals("key")) {
                        message = "That key was not accepted. Check the key and paste it again.";
                    } else if (problem.kind.equals("too-large")) {
                        message = "That photo is too big to send. Try a photo taken with the normal camera.";
                    } else {
                        message = "The reading service is not answering. Check the internet and try again.";
                    }
                } catch (Exception problem) {
                    message = "That file could not be opened as a photo. Choose a photo instead.";
                }
                final String finalText = text;
                final String finalMessage = message;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (finalMessage != null) {
                            photoText = "";
                            if (photoResult != null) photoResult.setText(finalMessage);
                            voice.speak(finalMessage, "en-IN");
                            return;
                        }
                        photoText = finalText;
                        if (photoResult != null) photoResult.setText(finalText);
                        voice.speak("Text found. Reading it now.", "en-IN");
                        voice.speak(finalText, "en-IN");
                    }
                });
            }
        });
    }

    // ------------------------------------------------------------------ shared

    private Button backButton(String label) {
        Button back = Ui.button(this, label);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                voice.stop();
                showShell();
                showTab("tools");
            }
        });
        return back;
    }

    @Override
    public void onBackPressed() {
        voice.stop();
        if (content == null) {
            super.onBackPressed();
            return;
        }
        if (!"home".equals(tab)) {
            showTab("home");
            return;
        }
        super.onBackPressed();
    }

    private void copy(String text, String confirmation) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null) return;
        clipboard.setPrimaryClip(ClipData.newPlainText("Tech Tools", text));
        Toast.makeText(this, confirmation, Toast.LENGTH_SHORT).show();
        voice.speak(confirmation, "en-IN");
    }

    private void say(TextView status, String message) {
        if (status != null) status.setText(message);
        voice.speak(message, "en-IN");
    }

    private void focusView(View view) {
        if (view == null) return;
        view.setFocusable(true);
        view.setFocusableInTouchMode(true);
        view.requestFocus();
        view.sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_FOCUSED);
    }
}
