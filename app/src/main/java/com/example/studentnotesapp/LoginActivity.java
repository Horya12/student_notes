package com.example.studentnotesapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentnotesapp.database.DatabaseHelper;
import com.example.studentnotesapp.models.User;
import com.example.studentnotesapp.utils.SessionManager;
import com.example.studentnotesapp.utils.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Login Activity - User authentication screen with validation using SQLite
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout emailLayout, passwordLayout;
    private TextInputEditText emailInput, passwordInput;
    private Button loginButton;
    private TextView registerLink;
    private ProgressBar progressBar;
    
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize Database and Session
        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        // Initialize views
        emailLayout = findViewById(R.id.email_layout);
        passwordLayout = findViewById(R.id.password_layout);
        emailInput = findViewById(R.id.email_input);
        passwordInput = findViewById(R.id.password_input);
        loginButton = findViewById(R.id.login_button);
        registerLink = findViewById(R.id.register_link);
        progressBar = findViewById(R.id.progress_bar);

        // Set click listeners
        loginButton.setOnClickListener(v -> validateAndLogin());
        registerLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    /**
     * Validate inputs and perform login
     */
    private void validateAndLogin() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        // Reset errors
        emailLayout.setError(null);
        passwordLayout.setError(null);

        boolean isValid = true;

        // Validate email
        String emailError = ValidationUtils.getEmailError(email);
        if (emailError != null) {
            emailLayout.setError(emailError);
            isValid = false;
        }

        // Validate password
        String passwordError = ValidationUtils.getPasswordError(password);
        if (passwordError != null) {
            passwordLayout.setError(passwordError);
            isValid = false;
        }

        if (isValid) {
            performLogin(email, password);
        }
    }

    /**
     * Perform login with SQLite database
     */
    private void performLogin(String email, String password) {
        progressBar.setVisibility(View.VISIBLE);
        loginButton.setEnabled(false);

        // Perform database operation in background (simulated with handler)
        new android.os.Handler().postDelayed(() -> {
            User user = dbHelper.loginUser(email, password);
            
            progressBar.setVisibility(View.GONE);
            loginButton.setEnabled(true);

            if (user != null) {
                // Login successful
                sessionManager.createLoginSession(user);
                
                Toast.makeText(LoginActivity.this, 
                    "Welcome, " + user.getFullName() + "!", 
                    Toast.LENGTH_SHORT).show();
                
                // Navigate to main activity
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } else {
                // Login failed
                Toast.makeText(LoginActivity.this, 
                    "Invalid email or password", 
                    Toast.LENGTH_SHORT).show();
            }
        }, 500); // Small delay to show progress
    }
}
