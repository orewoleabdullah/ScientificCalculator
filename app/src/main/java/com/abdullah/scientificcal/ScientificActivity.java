package com.abdullah.scientificcal;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class ScientificActivity extends AppCompatActivity {

    private TextView tvDisplay;
    private String currentInput = "0";
    private boolean isStartOfNewInput = true;
    
    // Binary operation state
    private double firstOperand = 0;
    private String pendingBinaryOperator = "";
    
    // Unary function state (e.g., sin, cos, log)
    private String pendingUnaryFunctionName = "";
    private UnaryOp pendingUnaryOp = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scientific);
        tvDisplay = findViewById(R.id.tvDisplay);

        // Initialize all button groups
        setupDigitButtons();
        setupOperatorButtons();
        setupUnaryButtons();
        setupSpecialButtons();
    }

    /**
     * Sets up click listeners for numeric buttons (0-9)
     */
    private void setupDigitButtons() {
        int[] ids = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, 
                     R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9};
        for (int id : ids) {
            findViewById(id).setOnClickListener(v -> {
                String digit = ((Button) v).getText().toString();
                if (isStartOfNewInput) {
                    currentInput = digit;
                    isStartOfNewInput = false;
                } else {
                    currentInput += digit;
                }
                updateDisplay();
            });
        }
    }

    /**
     * Sets up click listeners for binary operator buttons (+, -, *, /) and the Equals button
     */
    private void setupOperatorButtons() {
        int[] ids = {R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply, R.id.btnDivide};
        for (int id : ids) {
            findViewById(id).setOnClickListener(v -> {
                String newOp = ((Button) v).getText().toString();
                // If we just clicked an operator and haven't typed a new number, just swap the operator
                if (isStartOfNewInput && pendingUnaryFunctionName.isEmpty() && !pendingBinaryOperator.isEmpty()) {
                    pendingBinaryOperator = newOp;
                } else {
                    performPendingOperations();
                    pendingBinaryOperator = newOp;
                    isStartOfNewInput = true;
                }
                updateDisplay();
            });
        }
        
        findViewById(R.id.btnEqual).setOnClickListener(v -> {
            performPendingOperations();
            displayResult(firstOperand);
            pendingBinaryOperator = "";
            pendingUnaryFunctionName = "";
            pendingUnaryOp = null;
            isStartOfNewInput = true;
        });
    }

    /**
     * Sets up click listeners for scientific unary function buttons
     */
    private void setupUnaryButtons() {
        findViewById(R.id.btnSin).setOnClickListener(v -> setPendingUnary("sin", x -> Math.sin(Math.toRadians(x))));
        findViewById(R.id.btnCos).setOnClickListener(v -> setPendingUnary("cos", x -> Math.cos(Math.toRadians(x))));
        findViewById(R.id.btnTan).setOnClickListener(v -> setPendingUnary("tan", x -> Math.tan(Math.toRadians(x))));
        findViewById(R.id.btnSinh).setOnClickListener(v -> setPendingUnary("sinh", x -> Math.sinh(x)));
        findViewById(R.id.btnCosh).setOnClickListener(v -> setPendingUnary("cosh", x -> Math.cosh(x)));
        findViewById(R.id.btnTanh).setOnClickListener(v -> setPendingUnary("tanh", x -> Math.tanh(x)));
        findViewById(R.id.btnLog).setOnClickListener(v -> setPendingUnary("log", x -> x > 0 ? Math.log10(x) : Double.NaN));
        findViewById(R.id.btnLn).setOnClickListener(v -> setPendingUnary("ln", x -> x > 0 ? Math.log(x) : Double.NaN));
        findViewById(R.id.btnSqrt).setOnClickListener(v -> setPendingUnary("√", x -> x >= 0 ? Math.sqrt(x) : Double.NaN));
        findViewById(R.id.btnSquare).setOnClickListener(v -> setPendingUnary("sqr", x -> Math.pow(x, 2)));
        findViewById(R.id.btnFactorial).setOnClickListener(v -> setPendingUnary("fact", x -> {
            if (x < 0 || x > 20) return Double.NaN;
            long res = 1;
            for (int i = 2; i <= (int) x; i++) res *= i;
            return (double) res;
        }));
    }

    /**
     * Sets a unary operation to be applied to the next number entered or currently displayed
     */
    private void setPendingUnary(String name, UnaryOp op) {
        pendingUnaryFunctionName = name;
        pendingUnaryOp = op;
        isStartOfNewInput = true;
        currentInput = "0";
        updateDisplay();
    }

    /**
     * Executes any pending unary or binary operations based on the current state
     */
    private void performPendingOperations() {
        try {
            double value = Double.parseDouble(currentInput);
            
            if (pendingUnaryOp != null) {
                value = pendingUnaryOp.apply(value);
                pendingUnaryOp = null;
                pendingUnaryFunctionName = "";
            }
            
            if (pendingBinaryOperator.isEmpty()) {
                firstOperand = value;
            } else {
                switch (pendingBinaryOperator) {
                    case "+": firstOperand += value; break;
                    case "-": firstOperand -= value; break;
                    case "×": firstOperand *= value; break;
                    case "÷": 
                        if (value != 0) firstOperand /= value;
                        else firstOperand = Double.NaN;
                        break;
                }
            }
            currentInput = formatNumber(firstOperand);
        } catch (NumberFormatException ignored) {}
    }

    /**
     * Sets up click listeners for special buttons: Clear, Backspace, Dot, Percent, and Pi
     */
    private void setupSpecialButtons() {
        findViewById(R.id.btnClear).setOnClickListener(v -> {
            currentInput = "0";
            firstOperand = 0;
            pendingBinaryOperator = "";
            pendingUnaryFunctionName = "";
            pendingUnaryOp = null;
            isStartOfNewInput = true;
            tvDisplay.setText("0");
        });

        findViewById(R.id.btnBackspace).setOnClickListener(v -> {
            if (!isStartOfNewInput) {
                currentInput = currentInput.substring(0, currentInput.length() - 1);
                if (currentInput.isEmpty()) {
                    currentInput = "0";
                    isStartOfNewInput = true;
                }
            } else if (!pendingUnaryFunctionName.isEmpty()) {
                pendingUnaryFunctionName = "";
                pendingUnaryOp = null;
            } else if (!pendingBinaryOperator.isEmpty()) {
                pendingBinaryOperator = "";
                currentInput = formatNumber(firstOperand);
                isStartOfNewInput = false;
            }
            updateDisplay();
        });

        findViewById(R.id.btnDot).setOnClickListener(v -> {
            if (!currentInput.contains(".")) {
                if (isStartOfNewInput) {
                    currentInput = "0.";
                    isStartOfNewInput = false;
                } else {
                    currentInput += ".";
                }
                updateDisplay();
            }
        });

        findViewById(R.id.btnPercent).setOnClickListener(v -> {
            try {
                double val = Double.parseDouble(currentInput);
                currentInput = formatNumber(val / 100.0);
                isStartOfNewInput = true;
                updateDisplay();
            } catch (Exception ignored) {}
        });

        findViewById(R.id.btnPi).setOnClickListener(v -> {
            currentInput = String.valueOf(Math.PI);
            isStartOfNewInput = false;
            updateDisplay();
        });
    }

    private void updateDisplay() {
        StringBuilder sb = new StringBuilder();
        if (!pendingBinaryOperator.isEmpty()) {
            sb.append(formatNumber(firstOperand)).append(" ").append(pendingBinaryOperator).append(" ");
        }
        
        if (!pendingUnaryFunctionName.isEmpty()) {
            sb.append(pendingUnaryFunctionName).append("(").append(isStartOfNewInput ? "" : currentInput).append(")");
        } else {
            if (sb.length() == 0 || !isStartOfNewInput) {
                sb.append(currentInput);
            }
        }
        tvDisplay.setText(sb.toString().isEmpty() ? "0" : sb.toString());
    }

    private void displayResult(double result) {
        if (Double.isNaN(result)) tvDisplay.setText(R.string.error_calc);
        else {
            currentInput = formatNumber(result);
            tvDisplay.setText(currentInput);
        }
    }

    private String formatNumber(double d) {
        if (d == (long) d) return String.format(Locale.US, "%d", (long) d);
        else return String.valueOf(d);
    }

    interface UnaryOp { double apply(double x); }
}
