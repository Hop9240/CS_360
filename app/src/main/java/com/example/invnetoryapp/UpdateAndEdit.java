package com.example.invnetoryapp;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.Button;
import android.widget.EditText;

public class UpdateAndEdit extends AppCompatActivity {
    private Button backClick;
    private Button save;
    private EditText editName;
    private EditText editId;
    private EditText editAmount;
    private InventoryDatabase database;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_update_and_edit);
        database = new InventoryDatabase(this);
        backClick = findViewById(R.id.anotherBackButton);
        save = findViewById(R.id.saveButton);
        editName = findViewById(R.id.editName);
        editId = findViewById(R.id.editId);
        editAmount = findViewById(R.id.editAmount);
        long editRowId = getIntent().getLongExtra("rowId", -1L);


        save.setOnClickListener(view ->{
            String enterEditedName = editName.getText().toString();
            String enterEditedId = editId.getText().toString();
            int enterEditedAmount = Integer.parseInt(editAmount.getText().toString());




            Thread backgroundJob = new Thread(() ->{
                boolean saved;
                // No row ID means Add.
                if(editRowId == -1L){
                    long newRowId = database.addItem(
                            enterEditedName, enterEditedId, enterEditedAmount
                    );
                    saved = newRowId != -1L;

                }

                else {
                    saved = database.updateItem(editRowId, enterEditedName, enterEditedId, enterEditedAmount);
                }
                runOnUiThread(() ->{
                   if(saved){
                       boolean smsAllowed = checkSelfPermission(android.Manifest.permission.SEND_SMS)
                               == android.content.pm.PackageManager.PERMISSION_GRANTED;

                       // Only text if stock is low and SMS is allowed.
                       if(enterEditedAmount < 400 && smsAllowed){
                           android.telephony.SmsManager smsManager = getSystemService(android.telephony.SmsManager.class);

                           if(smsManager != null){
                               String message = "Low inventory: " + enterEditedName + " has " + enterEditedAmount + " left.";

                               try{
                                   smsManager.sendTextMessage("5556", null, message, null, null);
                               }catch(SecurityException | UnsupportedOperationException e){
                                   android.util.Log.w("InventorySms", "Could not send low inventory text", e);
                               }
                           }
                       }
                       finish();
                   }
                });
            });
            backgroundJob.start();


        });


        backClick.setOnClickListener(view -> {
            finish();
        });


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}