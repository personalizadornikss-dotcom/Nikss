
package com.nikss.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.RecognitionListener;
import android.speech.tts.TextToSpeech;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    TextToSpeech tts;
    SpeechRecognizer recognizer;
    TextView answer;
    EditText input;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(25, 35, 25, 35);
        layout.setBackgroundColor(Color.rgb(10, 15, 28));

        TextView heading = new TextView(this);
        heading.setText("K H U S H I");
        heading.setTextSize(34);
        heading.setTextColor(Color.CYAN);
        heading.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("YOUR PERSONAL AI ASSISTANT");
        subtitle.setTextColor(Color.WHITE);
        subtitle.setGravity(Gravity.CENTER);

        answer = new TextView(this);
        answer.setText("Namaste! Main KHUSHI hoon. Bataiye, kya madad karun?");
        answer.setTextColor(Color.WHITE);
        answer.setTextSize(18);
        answer.setPadding(10, 40, 10, 40);

        input = new EditText(this);
        input.setHint("Mujhse kuch puchiye...");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);

        Button ask = new Button(this);
        ask.setText("ASK KHUSHI");

        Button voice = new Button(this);
        voice.setText("🎙 SPEAK");

        layout.addView(heading);
        layout.addView(subtitle);
        layout.addView(answer);
        layout.addView(input);
        layout.addView(ask);
        layout.addView(voice);

        setContentView(layout);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(new Locale("hi", "IN"));
                tts.setSpeechRate(0.88f);
                tts.setPitch(1.15f);
            }
        });

        ask.setOnClickListener(v -> {
            String question = input.getText().toString().trim();
            if (!question.isEmpty()) {
                reply(question);
            }
        });

        voice.setOnClickListener(v -> startListening());
    }

    private void startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            answer.setText("Voice recognition available nahi hai.");
            return;
        }

        if (recognizer != null) recognizer.destroy();

        recognizer = SpeechRecognizer.createSpeechRecognizer(this);

        recognizer.setRecognitionListener(new RecognitionListener() {
            @Override public void onReadyForSpeech(Bundle params) {}
            @Override public void onBeginningOfSpeech() {}
            @Override public void onRmsChanged(float rmsdB) {}
            @Override public void onBufferReceived(byte[] buffer) {}
            @Override public void onEndOfSpeech() {}
            @Override public void onEvent(int eventType, Bundle params) {}
            @Override public void onPartialResults(Bundle partialResults) {}

            @Override
            public void onError(int error) {
                answer.setText("Dobara bolkar dekhiye.");
            }

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches =
                    results.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION
                    );

                if (matches != null && !matches.isEmpty()) {
                    input.setText(matches.get(0));
                    reply(matches.get(0));
                }
            }
        });

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN");
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

        recognizer.startListening(intent);
    }

    private void reply(String question) {
        String response;
        String q = question.toLowerCase(Locale.ROOT);

        if (q.contains("namaste") || q.contains("hello") ||
                q.contains("hi")) {
            response = "Namaste! Main KHUSHI hoon. Bataiye, kya madad karun?";
        } else if (q.contains("naam")) {
            response = "Mera naam KHUSHI hai.";
        } else if (q.contains("time") || q.contains("samay")) {
            response = "Aapke phone ka samay dekh sakte hain.";
        } else {
            response = "Aapne kaha: " + question +
                    ". Abhi mera demo mode chal raha hai.";
        }

        answer.setText(response);

        if (tts != null) {
            tts.speak(response, TextToSpeech.QUEUE_FLUSH, null, "KHUSHI");
        }
    }

    @Override
    protected void onDestroy() {
        if (recognizer != null) recognizer.destroy();

        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }

        super.onDestroy();
    }
}
