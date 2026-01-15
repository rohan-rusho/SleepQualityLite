package com.humonicsglobal.soundrecognition;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextSleep, editTextWake;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextSleep = findViewById(R.id.editTextSleep);
        editTextWake = findViewById(R.id.editTextWake);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateSleepQuality();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateSleepQuality() {
        String sleepStr = editTextSleep.getText().toString().trim();
        String wakeStr = editTextWake.getText().toString().trim();

        if (sleepStr.isEmpty() || wakeStr.isEmpty()) {
            Toast.makeText(this, "Enter both sleep hours and wake count.", Toast.LENGTH_SHORT).show();
            return;
        }

        double sleep;
        int wake;
        try {
            sleep = Double.parseDouble(sleepStr);
            wake = Integer.parseInt(wakeStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers only.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (sleep <= 0 || sleep > 24) {
            resultText = "Sleep hours must be between 0 and 24.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }
        if (wake < 0) {
            resultText = "Wake count can't be negative.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        String rating;
        if (sleep >= 7 && wake <= 1) {
            rating = "Excellent";
        } else if (sleep >= 6 && wake <= 2) {
            rating = "Good";
        } else if (sleep >= 5 && wake <= 3) {
            rating = "Fair";
        } else {
            rating = "Poor";
        }

        resultText = "Sleep Quality: " + rating;
        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("SleepQualityLite Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextSleep.setText("");
        editTextWake.setText("");
        resultText = "";
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}