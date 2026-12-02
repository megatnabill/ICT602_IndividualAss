
package com.example.energiq;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EditBillActivity extends AppCompatActivity {

    Spinner editMonth;
    EditText editUsage;
    SeekBar editRebate;
    TextView editRebateText;

    Button btnUpdateBill, btnCancelEdit;

    DatabaseHelper databaseHelper;

    int billId;

    String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_bill);

        editMonth = findViewById(R.id.editMonth);
        editUsage = findViewById(R.id.editUsage);
        editRebate = findViewById(R.id.editRebate);
        editRebateText = findViewById(R.id.editRebateText);

        btnUpdateBill = findViewById(R.id.btnUpdateBill);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);

        databaseHelper = new DatabaseHelper(this);

        billId = getIntent().getIntExtra("billId", -1);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        editMonth.setAdapter(adapter);

        editRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {
                        editRebateText.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        loadExistingBill();

        btnCancelEdit.setOnClickListener(v -> finish());
        btnUpdateBill.setOnClickListener(v -> updateBill());
    }

    private void loadExistingBill() {

        if (billId == -1) {
            Toast.makeText(this, "Bill not found.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Cursor cursor = databaseHelper.getBillById(billId);

        if (cursor != null) {

            if (cursor.moveToFirst()) {

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow("month"));

                int usage = cursor.getInt(
                        cursor.getColumnIndexOrThrow("usage"));

                int rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow("rebate"));

                for (int i = 0; i < months.length; i++) {
                    if (months[i].equals(month)) {
                        editMonth.setSelection(i);
                        break;
                    }
                }

                editUsage.setText(String.valueOf(usage));
                editRebate.setProgress(rebate);
                editRebateText.setText(rebate + "%");

            } else {
                Toast.makeText(this, "Bill record not found.",
                        Toast.LENGTH_SHORT).show();
                finish();
            }

            cursor.close();
        }
    }


    private void updateBill() {

        String usageInput = editUsage.getText().toString().trim();

        if (usageInput.isEmpty()) {
            editUsage.setError("Please enter electricity usage");
            editUsage.requestFocus();
            return;
        }

        int usage = Integer.parseInt(usageInput);

        if (usage < 1 || usage > 1000) {
            editUsage.setError("Usage must be between 1 and 1000 kWh");
            editUsage.requestFocus();
            return;
        }

        double totalCharges;

        if (usage <= 200) {
            totalCharges = usage * 0.218;
        } else if (usage <= 300) {
            totalCharges = (200 * 0.218) + ((usage - 200) * 0.334);
        } else if (usage <= 600) {
            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((usage - 300) * 0.516);
        } else {
            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((usage - 600) * 0.546);
        }

        int rebate = editRebate.getProgress();

        double finalCost = totalCharges - (totalCharges * rebate / 100.0);

        String month = editMonth.getSelectedItem().toString();

        boolean updated = databaseHelper.updateBill(
                billId,
                month,
                usage,
                totalCharges,
                rebate,
                finalCost
        );

        if (updated) {
            Toast.makeText(this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT).show();

            finish();
        } else {
            Toast.makeText(this,
                    "Unable to update bill.",
                    Toast.LENGTH_SHORT).show();
        }
    }

}
