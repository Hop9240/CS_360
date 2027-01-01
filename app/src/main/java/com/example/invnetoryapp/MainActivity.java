package com.example.invnetoryapp;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.TextView;
import android.widget.Button;
import android.widget.EditText;
import android.content.Intent;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {


        private EditText userName;
        private EditText passWord;
        private Button logIn;

        private Button createLog;

        private InventoryControl control;




        private InventoryDatabase dataBase;



        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            WindowCompat.enableEdgeToEdge(getWindow());
            setContentView(R.layout.activity_main);
            dataBase = new InventoryDatabase(this);

            userName = findViewById(R.id.userName);
            passWord = findViewById(R.id.passWord);
            logIn = findViewById(R.id.logIn);
            createLog = findViewById(R.id.createLogIn);
            control = new InventoryControl();

            logIn.setOnClickListener(view ->{
                String enterUserName = userName.getText().toString().trim();
                String enterPassWord = passWord.getText().toString();

                new Thread(() ->{
                    String savedHash = dataBase.getPasswordHash(enterUserName);
                    boolean correctPassword = PasswordHelper.matches(enterPassWord, savedHash);

                    runOnUiThread(() ->{
                        if(correctPassword){
                            Intent intent = new Intent(MainActivity.this, InventoryControl.class);
                            startActivity(intent);
                        }else{
                            Toast.makeText(this, "Invalid username or password.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
                }).start();


            });

            createLog.setOnClickListener(view -> {
              String enterUserName = userName.getText().toString();
              String enterPassWord = passWord.getText().toString();

              if(enterUserName.isEmpty() || enterPassWord.isEmpty()){
                  Toast.makeText(this, "Enter a username and password.", Toast.LENGTH_SHORT).show();
                  return;
              }

              new Thread(() ->{
                  try{
                      // Save the hash, not the password.
                      String passwordHash = PasswordHelper.createHash(enterPassWord);
                      long rowId = dataBase.addAccount(enterUserName, passwordHash);

                      runOnUiThread(() -> {
                          if(rowId == -1){
                              Toast.makeText(this, "Account not saved. Username may already exist.",
                                      Toast.LENGTH_SHORT).show();
                          }else{
                              Toast.makeText(this, "Account created. Tap login.",
                                      Toast.LENGTH_SHORT).show();
                          }


                      });
                  }catch(java.security.GeneralSecurityException e){
                      runOnUiThread(() ->
                              Toast.makeText(this, "Could not create account.",
                                      Toast.LENGTH_SHORT).show());
                  }
                }).start();
            });


            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }
    }
