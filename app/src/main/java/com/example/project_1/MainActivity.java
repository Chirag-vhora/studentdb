package com.example.project_1;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    AutoCompleteTextView autoCompleteName;
    EditText etName, etPhone;
    Button btnSave, btnShowAll;
    DBHelper dbHelper;
    ArrayList<String> nameList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        autoCompleteName = findViewById(R.id.autoCompleteName);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        btnSave = findViewById(R.id.btnSave);
        btnShowAll = findViewById(R.id.btnShowAll);

        dbHelper = new DBHelper(this);
        nameList = new ArrayList<>();

        loadAutoCompleteSuggestion();

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = etName.getText().toString();
                String phone = etPhone.getText().toString();
                dbHelper.addContact(name, phone);
                Toast.makeText(MainActivity.this,"Contact save !" ,Toast.LENGTH_SHORT).show();
                loadAutoCompleteSuggestion();
                etName.setText("");
                etPhone.setText("");
            }
        });

        btnShowAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Cursor cursor = dbHelper.getAllContact();
                StringBuilder builder = new StringBuilder();
                while (cursor.moveToNext()) {
                    builder.append("Name: ").append(cursor.getString(1))
                            .append(", Phone: ").append(cursor.getString(2)).append("\n");
                }
                cursor.close();

                // Send to DetailActivity via Intent
                 Intent intent = new Intent(MainActivity.this, activity_detail.class);
                intent.putExtra("allContacts", builder.toString());
                startActivity(intent);
            }
        });

        autoCompleteName.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long l) {
                String selectedName = parent.getItemAtPosition(position).toString();
                Toast.makeText(MainActivity.this, "Selected: " + selectedName, Toast.LENGTH_SHORT).show();

                // Example: Automatically fetch and display the phone number
                Cursor cursor = dbHelper.getContactByName(selectedName);
                if (cursor != null && cursor.moveToFirst()) {
                    int phoneIndex = cursor.getColumnIndex("phone");
                    if (phoneIndex != -1) {
                        String phone = cursor.getString(phoneIndex);
                        etPhone.setText(phone);
                    } else {
                        Toast.makeText(MainActivity.this, "Phone column not found!", Toast.LENGTH_SHORT).show();
                    }
                    cursor.close();
                }
            }
        });

    }

    private void loadAutoCompleteSuggestion() {
        nameList.clear();
        Cursor cursor = dbHelper.getAllContact();

        if (cursor != null) {
            int nameColIndex = cursor.getColumnIndex("name");

            if (cursor.moveToFirst()) {
                do {
                    String name = cursor.getString(nameColIndex);
                    nameList.add(name);
                } while (cursor.moveToNext());
            }
            cursor.close();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, nameList);
        autoCompleteName.setAdapter(adapter);
    }



}