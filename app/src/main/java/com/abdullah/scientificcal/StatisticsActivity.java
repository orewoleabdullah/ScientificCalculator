package com.abdullah.scientificcal;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Collections;

public class StatisticsActivity extends AppCompatActivity {

    private EditText etData;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        // Initialize UI components
        etData   = findViewById(R.id.etData);
        tvResult = findViewById(R.id.tvResult);

        // Set up click listeners for statistics operations
        findViewById(R.id.btnMean).setOnClickListener(v -> {
            double[] d = parse(); if (d == null) return;
            tvResult.setText(getString(R.string.mean_label, round(mean(d))));
        });
        findViewById(R.id.btnMedian).setOnClickListener(v -> {
            double[] d = parse(); if (d == null) return;
            tvResult.setText(getString(R.string.median_label, round(median(d))));
        });
        findViewById(R.id.btnMode).setOnClickListener(v -> {
            double[] d = parse(); if (d == null) return;
            tvResult.setText(getString(R.string.mode_label, mode(d)));
        });
        findViewById(R.id.btnRange).setOnClickListener(v -> {
            double[] d = parse(); if (d == null) return;
            double[] sorted = d.clone(); Arrays.sort(sorted);
            tvResult.setText(getString(R.string.range_label, round(sorted[sorted.length-1] - sorted[0])));
        });
        findViewById(R.id.btnVariance).setOnClickListener(v -> {
            double[] d = parse(); if (d == null) return;
            tvResult.setText(getString(R.string.variance_label, round(variance(d))));
        });
        findViewById(R.id.btnStdDev).setOnClickListener(v -> {
            double[] d = parse(); if (d == null) return;
            tvResult.setText(getString(R.string.std_dev_label, round(Math.sqrt(variance(d)))));
        });
    }

    /**
     * Parses the comma-separated input string into an array of doubles
     */
    private double[] parse() {
        try {
            String[] parts = etData.getText().toString().split(",");
            double[] data = new double[parts.length];
            for (int i = 0; i < parts.length; i++)
                data[i] = Double.parseDouble(parts[i].trim());
            return data;
        } catch (Exception e) {
            Toast.makeText(this, R.string.error_comma_sep, Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    /**
     * Calculates the arithmetic mean
     */
    private double mean(double[] d) {
        double sum = 0;
        for (double v : d) sum += v;
        return sum / d.length;
    }

    /**
     * Calculates the median (middle value)
     */
    private double median(double[] d) {
        double[] s = d.clone(); Arrays.sort(s);
        int mid = s.length / 2;
        return (s.length % 2 == 0) ? (s[mid - 1] + s[mid]) / 2.0 : s[mid];
    }

    /**
     * Finds the mode (most frequent value(s))
     */
    private String mode(double[] d) {
        HashMap<Double, Integer> freq = new HashMap<>();
        for (double v : d) {
            freq.merge(v, 1, Integer::sum);
        }
        int max = Collections.max(freq.values());
        if (max == 1) return getString(R.string.no_mode);
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Double, Integer> e : freq.entrySet())
            if (e.getValue() == max) sb.append(e.getKey()).append(" ");
        return sb.toString().trim();
    }

    /**
     * Calculates the population variance
     */
    private double variance(double[] d) {
        double m = mean(d), sum = 0;
        for (double v : d) sum += Math.pow(v - m, 2);
        return sum / d.length;
    }

    private String round(double v) {
        return String.format(Locale.US, "%.4f", v);
    }
}