
package com.example.energiq;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    TextView detailMonth, detailUsage, detailTotal;
    TextView detailRebate, detailFinalCost;

    Button btnEdit, btnDelete, btnDetailBack;

    DatabaseHelper databaseHelper;
    int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        detailMonth = findViewById(R.id.detailMonth);
        detailUsage = findViewById(R.id.detailUsage);
        detailTotal = findViewById(R.id.detailTotal);
        detailRebate = findViewById(R.id.detailRebate);
        detailFinalCost = findViewById(R.id.detailFinalCost);

        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnDetailBack = findViewById(R.id.btnDetailBack);

        databaseHelper = new DatabaseHelper(this);

        billId = getIntent().getIntExtra("billId", -1);

        loadBillDetails();

        btnDetailBack.setOnClickListener(v -> finish());

        btnDelete.setOnClickListener(v -> {
            boolean deleted = databaseHelper.deleteBill(billId);

            if (deleted) {
                Toast.makeText(this,
                        "Bill deleted successfully!",
                        Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this,
                        "Unable to delete bill.",
                        Toast.LENGTH_SHORT).show();
            }
        });

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(DetailActivity.this, EditBillActivity.class);
            intent.putExtra("billId", billId);
            startActivity(intent);
        });
    }

    private void loadBillDetails() {

        if (billId == -1) {
            Toast.makeText(this,
                    "Bill record not found.",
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

                double totalCharges = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("total_charges"));

                int rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow("rebate"));

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("final_cost"));

                detailMonth.setText("Month: " + month);
                detailUsage.setText("Electricity Usage: " + usage + " kWh");

                detailTotal.setText(String.format(
                        Locale.getDefault(),
                        "Total Charges: RM %.2f",
                        totalCharges));

                detailRebate.setText("Rebate: " + rebate + "%");

                detailFinalCost.setText(String.format(
                        Locale.getDefault(),
                        "Final Cost: RM %.2f",
                        finalCost));

            } else {
                Toast.makeText(this,
                        "Bill record not found.",
                        Toast.LENGTH_SHORT).show();
                finish();
            }

            cursor.close();
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadBillDetails();
    }
}
