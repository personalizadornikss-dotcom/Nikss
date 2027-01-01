package com.nikss.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.*;
import android.graphics.Color;
import android.graphics.Typeface;
import java.util.*;

public class MainActivity extends Activity {
    TextView status, answer;
    TextToSpeech tts;
    SpeechRecognizer recognizer;
    final int INK = Color.rgb(8,12,22), PANEL = Color.rgb(19,27,43), CYAN = Color.rgb(83,210,230);

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL); page.setPadding(28,48,28,28);
        page.setBackgroundColor(INK); page.setGravity(Gravity.CENTER_HORIZONTAL);
        setContentView(page);

        TextView brand = new TextView(this);
        brand.setText("N I K S S"); brand.setTextColor(CYAN); brand.setTextSize(30);
        brand.setTypeface(Typeface.DEFAULT, Typeface.BOLD); brand.setGravity(Gravity.CENTER);
        page.addView(brand, new LinearLayout.LayoutParams(-1,100));

        TextView tagline = new TextView(this);
        tagline.setText("YOUR INTELLIGENCE. YOUR COMMAND.");
        tagline.setTextColor(Color.LTGRAY); tagline.setTextSize(11); tagline.setGravity(Gravity.CENTER);
        page.addView(tagline);

        status = new TextView(this); status.setText("SYSTEM ONLINE  •  READY"); status.setTextColor(CYAN);
        status.setGravity(Gravity.CENTER); status.setPadding(0,36,0,24); page.addView(status);

        answer = new TextView(this); answer.setText("Namaste! Main NIKSS hoon. Bolo, main kaise madad karun?");
        answer.setTextColor(Color.WHITE); answer.setTextSize(18); answer.setGravity(Gravity.CENTER);
        answer.setPadding(20,28,20,28); answer.setBackgroundColor(PANEL);
        page.addView(answer, new LinearLayout.LayoutParams(-1,0,1));

        Button speak = new Button(this); speak.setText("TALK TO NIKSS");
        page.addView(speak, new LinearLayout.LayoutParams(-1,60));
        EditText input = new EditText(this); input.setHint("Yahan type karo..."); input.setTextColor(Color.WHITE); input.setHintTextColor(Color.GRAY);
        page.addView(input, new LinearLayout.LayoutParams(-1,-2));
        Button send = new Button(this); send.setText("SEND");
        page.addView(send, new LinearLayout.LayoutParams(-1,54));

        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) tts.setLanguage(new Locale("hi","IN"));
        });
        speak.setOnClickListener(v -> listen());
        send.setOnClickListener(v -> respond(input.getText().toString()));
    }

    void listen() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) { status.setText("Speech recognition unavailable"); return; }
        if (recognizer != null) recognizer.destroy();
        recognizer = SpeechRecognizer.createSpeechRecognizer(this);
        recognizer.setRecognitionListener(new android.speech.RecognitionListener() {
            public void onReadyForSpeech(Bundle p) { status.setText("SUN RAHA HOON..."); }
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float r) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() { status.setText("PROCESSING..."); }
            public void onError(int e) { status.setText("READY — dobara try karo"); }
            public void onResults(Bundle r) {
                ArrayList<String> a = r.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (a != null && !a.isEmpty()) respond(a.get(0));
            }
            public void onPartialResults(Bundle p) {}
            public void onEvent(int t, Bundle p) {}
        });
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN");
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN");
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        recognizer.startListening(i);
    }

    void respond(String q) {
        if (q == null || q.trim().isEmpty()) return;
        String s = q.toLowerCase(Locale.ROOT), reply;
        if (s.contains("namaste") || s.contains("hello") || s.contains("hi")) reply = "Namaste! Bataiye, aaj kya karna hai?";
        else if (s.contains("time") || s.contains("samay")) reply = "Phone ki clock mein abhi ka samay dekh sakte hain.";
        else if (s.contains("who are you") || s.contains("tum kaun")) reply = "Main NIKSS hoon, aapka Hindi voice assistant.";
        else reply = "Aapne kaha: " + q + ". Main abhi basic prototype hoon. Online AI brain agle build mein connect hoga.";
        answer.setText(reply); status.setText("SYSTEM ONLINE  •  READY");
        if (tts != null) tts.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "nikss-reply");
    }

    @Override protected void onDestroy() {
        if (recognizer != null) recognizer.destroy();
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
