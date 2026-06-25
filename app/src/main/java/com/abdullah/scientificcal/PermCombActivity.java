package com.abdullah.scientificcal;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.math.BigInteger;

public class PermCombActivity extends AppCompatActivity {

    private EditText etN, etR;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perm_comb);

        // Initialize UI components
        etN      = findViewById(R.id.etN);
        etR      = findViewById(R.id.etR);
        tvResult = findViewById(R.id.tvResult);

        // Permutation (nPr) calculation
        findViewById(R.id.btnNPR).setOnClickListener(v -> {
            Integer[] vals = getValues(true);
            if (vals == null) return;
            tvResult.setText(getString(R.string.npr_label, nPr(vals[0], vals[1]).toString()));
        });

        // Combination (nCr) calculation
        findViewById(R.id.btnNCR).setOnClickListener(v -> {
            Integer[] vals = getValues(true);
            if (vals == null) return;
            tvResult.setText(getString(R.string.ncr_label, nCr(vals[0], vals[1]).toString()));
        });

        // Simple Factorial (n!) calculation
        findViewById(R.id.btnFactorial).setOnClickListener(v -> {
            Integer[] vals = getValues(false);
            if (vals == null) return;
            tvResult.setText(getString(R.string.fact_label, vals[0], factorial(vals[0]).toString()));
        });
    }

    /**
     * Validates and retrieves n and r values from EditTexts
     * @param requireR Whether the operation requires both n and r
     * @return Integer array [n, r] or null if validation fails
     */
    private Integer[] getValues(boolean requireR) {
        try {
            int n = Integer.parseInt(etN.getText().toString().trim());
            if (requireR) {
                int r = Integer.parseInt(etR.getText().toString().trim());
                if (r > n || r < 0 || n < 0) {
                    Toast.makeText(this, R.string.error_invalid_range, Toast.LENGTH_SHORT).show();
                    return null;
                }
                return new Integer[]{n, r};
            }
            return new Integer[]{n, 0};
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.error_invalid_numbers, Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    /**
     * Calculates factorial using BigInteger to handle large numbers
     */
    private BigInteger factorial(int n) {
        BigInteger result = BigInteger.ONE;
        for (int i = 2; i <= n; i++) result = result.multiply(BigInteger.valueOf(i));
        return result;
    }

    /**
     * Calculates permutations: nPr = n! / (n-r)!
     */
    private BigInteger nPr(int n, int r) {
        return factorial(n).divide(factorial(n - r));
    }

    /**
     * Calculates combinations: nCr = n! / (r! * (n-r)!)
     */
    private BigInteger nCr(int n, int r) {
        return factorial(n).divide(factorial(r).multiply(factorial(n - r)));
    }
}