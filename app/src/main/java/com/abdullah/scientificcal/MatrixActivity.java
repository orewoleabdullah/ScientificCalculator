package com.abdullah.scientificcal;

import android.os.Bundle;
import android.text.InputType;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class MatrixActivity extends AppCompatActivity {

    private GridLayout gridA, gridB;
    private TextView tvResult;
    private EditText[][] inputsA, inputsB;
    private int matSize = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_matrix);

        // Initialize UI components
        gridA    = findViewById(R.id.gridA);
        gridB    = findViewById(R.id.gridB);
        tvResult = findViewById(R.id.tvMatResult);

        // Set up the matrix size selector spinner
        Spinner spinner = findViewById(R.id.spinnerSize);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"2×2", "3×3", "4×4"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, android.view.View v, int pos, long id) {
                // Update matrix size and rebuild input grids when selection changes
                matSize = pos + 2;
                buildGrids(matSize);
            }
            public void onNothingSelected(AdapterView<?> p) {}
        });

        // Initialize with default size
        buildGrids(2);

        // Set up matrix operation button listeners
        findViewById(R.id.btnMatAdd).setOnClickListener(v  -> showMatrix(addMat(readMatrix(inputsA), readMatrix(inputsB), matSize)));
        findViewById(R.id.btnMatSub).setOnClickListener(v  -> showMatrix(subMat(readMatrix(inputsA), readMatrix(inputsB), matSize)));
        findViewById(R.id.btnMatMul).setOnClickListener(v  -> showMatrix(mulMat(readMatrix(inputsA), readMatrix(inputsB), matSize)));
        findViewById(R.id.btnMatDet).setOnClickListener(v  -> tvResult.setText(getString(R.string.det_a_label, String.valueOf(det(readMatrix(inputsA), matSize)))));
        findViewById(R.id.btnMatTrans).setOnClickListener(v -> showMatrix(transpose(readMatrix(inputsA), matSize)));
    }

    /**
     * Rebuilds both matrix A and B input grids for a new size
     */
    private void buildGrids(int n) {
        inputsA = buildGrid(gridA, n);
        inputsB = buildGrid(gridB, n);
    }

    /**
     * Dynamically creates a grid of EditTexts for matrix input
     */
    private EditText[][] buildGrid(GridLayout grid, int n) {
        grid.removeAllViews();
        grid.setColumnCount(n);
        EditText[][] inputs = new EditText[n][n];
        int cellW = 180;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                EditText et = new EditText(this);
                et.setInputType(InputType.TYPE_CLASS_NUMBER |
                        InputType.TYPE_NUMBER_FLAG_SIGNED |
                        InputType.TYPE_NUMBER_FLAG_DECIMAL);
                et.setHint("0");
                et.setTextColor(0xFFFFFFFF);
                et.setHintTextColor(0xFF555555);
                GridLayout.LayoutParams p = new GridLayout.LayoutParams();
                p.width = cellW; p.height = GridLayout.LayoutParams.WRAP_CONTENT;
                p.setMargins(4, 4, 4, 4);
                et.setLayoutParams(p);
                grid.addView(et);
                inputs[i][j] = et;
            }
        }
        return inputs;
    }

    /**
     * Reads values from the EditText grid into a 2D double array
     */
    private double[][] readMatrix(EditText[][] inputs) {
        int n = matSize;
        double[][] m = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                String t = inputs[i][j].getText().toString().trim();
                m[i][j] = t.isEmpty() ? 0 : Double.parseDouble(t);
            }
        }
        return m;
    }

    private double[][] addMat(double[][] a, double[][] b, int n) {
        double[][] r = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                r[i][j] = a[i][j] + b[i][j];
            }
        }
        return r;
    }

    private double[][] subMat(double[][] a, double[][] b, int n) {
        double[][] r = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                r[i][j] = a[i][j] - b[i][j];
            }
        }
        return r;
    }

    private double[][] mulMat(double[][] a, double[][] b, int n) {
        double[][] r = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                r[i][j] = 0;
                for (int k = 0; k < n; k++) {
                    r[i][j] += a[i][k] * b[k][j];
                }
            }
        }
        return r;
    }

    private double[][] transpose(double[][] a, int n) {
        double[][] r = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                r[j][i] = a[i][j];
            }
        }
        return r;
    }

    /**
     * Computes the determinant of a square matrix recursively
     */
    private double det(double[][] m, int n) {
        if (n == 1) return m[0][0];
        if (n == 2) return m[0][0] * m[1][1] - m[0][1] * m[1][0];
        double d = 0;
        for (int c = 0; c < n; c++) {
            double[][] minor = getMinor(m, 0, c, n);
            d += Math.pow(-1, c) * m[0][c] * det(minor, n - 1);
        }
        return d;
    }

    /**
     * Extracts a minor matrix by removing a specific row and column
     */
    private double[][] getMinor(double[][] m, int row, int col, int n) {
        double[][] minor = new double[n - 1][n - 1];
        int r = 0;
        for (int i = 0; i < n; i++) {
            if (i == row) continue;
            int c = 0;
            for (int j = 0; j < n; j++) {
                if (j == col) continue;
                minor[r][c++] = m[i][j];
            }
            r++;
        }
        return minor;
    }

    /**
     * Displays the result matrix in the UI
     */
    private void showMatrix(double[][] r) {
        StringBuilder sb = new StringBuilder();
        for (double[] row : r) {
            sb.append("[ ");
            for (double v : row) sb.append(String.format(java.util.Locale.US, "%.2f  ", v));
            sb.append("]\n");
        }
        tvResult.setText(sb.toString());
    }
}