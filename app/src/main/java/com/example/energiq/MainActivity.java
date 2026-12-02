
package com.example.energiq;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText editUsage;
    SeekBar seekRebate;

    TextView textRebate;
    TextView textTotalCharges;
    TextView textFinalCost;
    TextView textNotice;

    Button btnCalculate;

    // Database object
    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        // Connect XML components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUsage = findViewById(R.id.editUsage);
        seekRebate = findViewById(R.id.seekRebate);

        textRebate = findViewById(R.id.textRebate);
        textTotalCharges = findViewById(R.id.textTotalCharges);
        textFinalCost = findViewById(R.id.textFinalCost);
        textNotice = findViewById(R.id.textNotice);

        btnCalculate = findViewById(R.id.btnCalculate);

        // Initialize database
        databaseHelper = new DatabaseHelper(this);

        Button btnHistory = findViewById(R.id.btnHistory);

        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        // About Button
        Button btnAbout = findViewById(R.id.btnAbout);

        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });

        // Month Selection
        String[] months = {
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        // Rebate Slider
        seekRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        textRebate.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // Calculate Button
        btnCalculate.setOnClickListener(v -> calculateBill());
    }

    // Electricity Bill Calculation
    private void calculateBill() {

        String usageInput = editUsage.getText().toString().trim();

        // Check empty input
        if (usageInput.isEmpty()) {

            editUsage.setError("Please enter electricity usage");
            editUsage.requestFocus();

            Toast.makeText(
                    this,
                    "Electricity usage is required",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int usage = Integer.parseInt(usageInput);

        // Check usage range
        if (usage < 1 || usage > 1000) {

            editUsage.setError(
                    "Usage must be between 1 and 1000 kWh"
            );

            editUsage.requestFocus();
            return;
        }

        // Calculate electricity charges
        double totalCharges = 0;

        if (usage <= 200) {

            totalCharges = usage * 0.218;

        } else if (usage <= 300) {

            totalCharges =
                    (200 * 0.218) +
                            ((usage - 200) * 0.334);

        } else if (usage <= 600) {

            totalCharges =
                    (200 * 0.218) +
                            (100 * 0.334) +
                            ((usage - 300) * 0.516);

        } else {

            totalCharges =
                    (200 * 0.218) +
                            (100 * 0.334) +
                            (300 * 0.516) +
                            ((usage - 600) * 0.546);
        }

        // Calculate rebate
        int rebatePercentage = seekRebate.getProgress();

        double rebateAmount =
                totalCharges * rebatePercentage / 100.0;

        double finalCost = totalCharges - rebateAmount;

        // Get selected month
        String selectedMonth =
                spinnerMonth.getSelectedItem().toString();

        // Save bill into SQLite database
        boolean isSaved = databaseHelper.insertBill(
                selectedMonth,
                usage,
                totalCharges,
                rebatePercentage,
                finalCost
        );

        // Display calculation results
        textTotalCharges.setText(
                String.format(
                        Locale.getDefault(),
                        "Total Charges: RM %.2f",
                        totalCharges
                )
        );

        textFinalCost.setText(
                String.format(
                        Locale.getDefault(),
                        "Final Cost: RM %.2f",
                        finalCost
                )
        );

        textNotice.setText(
                "Bill calculated successfully for " +
                        selectedMonth +
                        " (" + usage + " kWh)."
        );

        // Show database save status
        if (isSaved) {

            Toast.makeText(
                    this,
                    "Bill calculated and saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();

        } else {

            Toast.makeText(
                    this,
                    "Calculation completed, but saving failed.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
