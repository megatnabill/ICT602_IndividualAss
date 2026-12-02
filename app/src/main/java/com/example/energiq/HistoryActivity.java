
package com.example.energiq;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    ListView listBills;
    Button btnBack;

    DatabaseHelper databaseHelper;

    ArrayList<String> billList;
    ArrayList<Integer> billIds;

    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listBills = findViewById(R.id.listBills);
        btnBack = findViewById(R.id.btnBack);

        databaseHelper = new DatabaseHelper(this);

        billList = new ArrayList<>();
        billIds = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );

        listBills.setAdapter(adapter);

        loadBills();

        // Open selected bill details
        listBills.setOnItemClickListener((parent, view, position, id) -> {

            if (position < billIds.size()) {

                int selectedBillId = billIds.get(position);

                Intent intent = new Intent(
                        HistoryActivity.this,
                        DetailActivity.class
                );

                intent.putExtra("billId", selectedBillId);
                startActivity(intent);
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }

    // Retrieve bills from SQLite
    private void loadBills() {

        billList.clear();
        billIds.clear();

        Cursor cursor = databaseHelper.getAllBills();

        if (cursor != null) {

            if (cursor.getCount() == 0) {

                billList.add("No electricity bill records found.");

            } else {

                while (cursor.moveToNext()) {

                    int billId = cursor.getInt(
                            cursor.getColumnIndexOrThrow("id")
                    );

                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow("month")
                    );

                    double finalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("final_cost")
                    );

                    String bill = month + "     RM " +
                            String.format(
                                    Locale.getDefault(),
                                    "%.2f",
                                    finalCost
                            );

                    billIds.add(billId);
                    billList.add(bill);
                }
            }

            cursor.close();
        }

        adapter.notifyDataSetChanged();
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }
}
