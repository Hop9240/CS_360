package com.example.invnetoryapp;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

public class InventoryControl extends AppCompatActivity {

    private TextView manageInventory;
    private Button logout;
    private RecyclerView inventoryList;
    private InventoryService service;
    private Button enable;
    private static final int REQUEST_SMS_CODE = 100;
    private Button addButton;
    private Button editButton;
    private InventoryList selectedItem;





    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_inventory_control);
        manageInventory = findViewById(R.id.manageInventory);
        logout = findViewById(R.id.logOut);
        enable = findViewById(R.id.enableSms);
        addButton = findViewById(R.id.addButton);
        editButton = findViewById(R.id.updateButton);
        service = new InventoryService();
        inventoryList = findViewById(R.id.inventoryList);
        inventoryList.setLayoutManager(new LinearLayoutManager(this));
        inventoryList.setAdapter(new HelpAdapter());

        String permission = android.Manifest.permission.SEND_SMS;
        enable.setOnClickListener(view -> {
            if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED){
                Toast.makeText(this, "Text messages are already allowed", Toast.LENGTH_SHORT).show();

            }
            else{
                ActivityCompat.requestPermissions(this, new String[]{permission}, REQUEST_SMS_CODE);
            }

        });
        addButton.setOnClickListener(view -> {
            Intent intent = new Intent(
                    InventoryControl.this, UpdateAndEdit.class
            );
            startActivity(intent);
        });

        editButton.setOnClickListener(view -> {
            if(selectedItem == null){
                return;
            }
            Intent intent = new Intent(
                    InventoryControl.this, UpdateAndEdit.class
            );
            intent.putExtra("rowId", selectedItem.getRowId());
            startActivity(intent);
        });





        logout.setOnClickListener(view ->{
            finish();
        });




        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    @Override
    protected void onResume(){
        super.onResume();
        displayInventory();
    }
    private void displayInventory(){
        new Thread(() -> {
            ArrayList<InventoryList> savedItems;
            try(InventoryDatabase database = new InventoryDatabase(this)){
                savedItems = database.getInventory();

            }

            runOnUiThread(() ->{
                // Keep the same list the adapter already uses.
                service.getLists().clear();
                service.getLists().addAll(savedItems);
                inventoryList.getAdapter().notifyDataSetChanged();

            });
        }).start();
    }





    private class HelpAdapter extends RecyclerView.Adapter<HelpHolder>{
        private ArrayList<InventoryList> recentEntries = service.getLists();

        @Override
        public int getItemCount(){
            return recentEntries.size();
        }
        @Override
        public HelpHolder onCreateViewHolder(ViewGroup parent, int viewType){
            View row = LayoutInflater.from(parent.getContext()).inflate(R.layout.table_rows,
                    parent, false);
            return new HelpHolder(row);


        }
        @Override
        public void onBindViewHolder(HelpHolder holder, int position){
            holder.bind(recentEntries.get(position));
        }
    }

    private class HelpHolder extends RecyclerView.ViewHolder{
        private TextView materialId;
        private TextView materialName;
        private TextView materialQuantity;
        private Button deleteButton;

        public HelpHolder(View itemView){
            super(itemView);
            materialId = itemView.findViewById(R.id.materialId);
            materialName = itemView.findViewById(R.id.materialName);
            materialQuantity = itemView.findViewById(R.id.materialQuantity);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
        public void bind(InventoryList list){
            materialId.setText(list.getMaterialId());
            materialName.setText(list.getMaterialName());
            materialQuantity.setText(String.valueOf(list.getMaterialQuantity()));
            itemView.setOnClickListener(view -> selectedItem = list);
            deleteButton.setOnClickListener(view -> {
               new Thread(() ->{
                   boolean deleted;
                   try(InventoryDatabase database = new InventoryDatabase(InventoryControl.this)){
                       deleted = database.deleteItem(list.getRowId());
                   }
                   if(deleted){
                       runOnUiThread(() ->{
                           displayInventory();
                       });
                   }
               }).start();

            });


        }

    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode, String[] permissions, int[] grantResults){
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if(requestCode != REQUEST_SMS_CODE){
            return;
        }
        if(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED){
            Toast.makeText(this, "text messages allowed", Toast.LENGTH_SHORT).show();
        }
        else{
            Toast.makeText(this, "text messages not allowed", Toast.LENGTH_SHORT).show();
        }


    }

}