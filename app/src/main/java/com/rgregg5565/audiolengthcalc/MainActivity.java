package com.rgregg5565.audiolengthcalc;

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

    private EditText editTextSize, editTextBitrate;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextSize = findViewById(R.id.editTextSize);
        editTextBitrate = findViewById(R.id.editTextBitrate);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Duration will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateLength();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    /**
     * Duration calculation:
     * - FileSize (MB), Bitrate (kbps)
     * - 1 MB = 8192 kilobits
     * - Duration (seconds) = (FileSize_MB * 8192) / Bitrate_kbps
     */
    private void calculateLength() {
        String sizeStr = editTextSize.getText().toString().trim();
        String bitrateStr = editTextBitrate.getText().toString().trim();

        if (sizeStr.isEmpty() || bitrateStr.isEmpty()) {
            Toast.makeText(this, "Enter both file size and bitrate.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double sizeMB = Double.parseDouble(sizeStr);
            double bitrateKbps = Double.parseDouble(bitrateStr);

            if (sizeMB <= 0 || bitrateKbps <= 0) {
                resultText = "File size and bitrate must be positive!";
            } else {
                double durationSec = (sizeMB * 8192.0) / bitrateKbps;
                int min = (int) (durationSec / 60);
                int sec = (int) (durationSec % 60);
                resultText = String.format("Duration: %d min %d sec", min, sec);
            }

            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("AudioLengthCalc Result", resultText);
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
        editTextSize.setText("");
        editTextBitrate.setText("");
        resultText = "";
        textResult.setText("Duration will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}