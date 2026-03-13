package com.rgrgg5565.iptypecheckerx;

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
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {

    private EditText editTextIP, editTextFormat;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    // Patterns for IPv4 and IPv6
    private static final Pattern IPV4_PATTERN = Pattern.compile(
            "^([0-9]{1,3}\\.){3}[0-9]{1,3}$"
    );
    private static final Pattern IPV6_PATTERN = Pattern.compile(
            "^[0-9a-fA-F:]+$"
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextIP = findViewById(R.id.editTextIP);
        editTextFormat = findViewById(R.id.editTextFormat);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("IP type will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkIPType();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void checkIPType() {
        String ip = editTextIP.getText().toString().trim();
        String format = editTextFormat.getText().toString().trim().toLowerCase();

        if (ip.isEmpty() || format.isEmpty()) {
            Toast.makeText(this, "Enter IP address and format.", Toast.LENGTH_SHORT).show();
            return;
        }

        String type = "Unknown";
        boolean ipv4 = IPV4_PATTERN.matcher(ip).matches();
        boolean ipv6 = IPV6_PATTERN.matcher(ip).matches() && ip.contains(":");

        if (format.equals("ipv4") && ipv4) {
            type = "IPv4";
        } else if (format.equals("ipv6") && ipv6) {
            type = "IPv6";
        } else if (format.equals("auto")) {
            if (ipv4) type = "IPv4";
            else if (ipv6) type = "IPv6";
            else type = "Unknown";
        } else {
            type = "Format must be 'auto', 'ipv4', or 'ipv6'.";
        }

        resultText = String.format("IP type: %s", type);
        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("IPTypeCheckerX Result", resultText);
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
        editTextIP.setText("");
        editTextFormat.setText("");
        resultText = "";
        textResult.setText("IP type will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}