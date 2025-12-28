package com.example.studentnotesapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentnotesapp.database.DatabaseHelper;
import com.example.studentnotesapp.models.User;
import com.example.studentnotesapp.utils.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;


public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout fullNameLayout, emailLayout, passwordLayout, confirmPasswordLayout;
    private TextInputLayout studentIdLayout, universityLayout, phoneLayout;
    private TextInputEditText fullNameInput, emailInput, passwordInput, confirmPasswordInput;
    private TextInputEditText studentIdInput, universityInput, phoneInput;
    private RadioGroup roleGroup;
    private Button registerButton;
    private TextView loginLink;
    private ProgressBar progressBar;
    
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize Database
        dbHelper = new DatabaseHelper(this);

        // Initialize views
        fullNameLayout = findViewById(R.id.full_name_layout);
        emailLayout = findViewById(R.id.email_layout);
        passwordLayout = findViewById(R.id.password_layout);
        confirmPasswordLayout = findViewById(R.id.confirm_password_layout);
        studentIdLayout = findViewById(R.id.student_id_layout);
        universityLayout = findViewById(R.id.university_layout);
        phoneLayout = findViewById(R.id.phone_layout);
        
        fullNameInput = findViewById(R.id.full_name_input);
        emailInput = findViewById(R.id.email_input);
        passwordInput = findViewById(R.id.password_input);
        confirmPasswordInput = findViewById(R.id.confirm_password_input);
        studentIdInput = findViewById(R.id.student_id_input);
        universityInput = findViewById(R.id.university_input);
        phoneInput = findViewById(R.id.phone_input);
        
        roleGroup = findViewById(R.id.role_group);
        registerButton = findViewById(R.id.register_button);
        loginLink = findViewById(R.id.login_link);
        progressBar = findViewById(R.id.progress_bar);

        // Set click listeners
        registerButton.setOnClickListener(v -> validateAndRegister());
        loginLink.setOnClickListener(v -> finish());
    }

    /**
     * Validate all inputs and perform registration
     */
    private void validateAndRegister() {
        String fullName = fullNameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String confirmPassword = confirmPasswordInput.getText().toString().trim();
        String studentId = studentIdInput.getText().toString().trim();
        String university = universityInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();

        // Reset all errors
        fullNameLayout.setError(null);
        emailLayout.setError(null);
        passwordLayout.setError(null);
        confirmPasswordLayout.setError(null);
        studentIdLayout.setError(null);
        universityLayout.setError(null);
        phoneLayout.setError(null);

        boolean isValid = true;

        // Validate full name
        String nameError = ValidationUtils.getNameError(fullName);
        if (nameError != null) {
            fullNameLayout.setError(nameError);
            isValid = false;
        }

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

        // Validate confirm password
        if (!password.equals(confirmPassword)) {
            confirmPasswordLayout.setError("Passwords do not match");
            isValid = false;
        }

        // Validate student ID
        String studentIdError = ValidationUtils.getStudentIdError(studentId);
        if (studentIdError != null) {
            studentIdLayout.setError(studentIdError);
            isValid = false;
        }

        // Validate university
        if (!ValidationUtils.isNotEmpty(university)) {
            universityLayout.setError("University is required");
            isValid = false;
        }

        // Validate phone
        String phoneError = ValidationUtils.getPhoneError(phone);
        if (phoneError != null) {
            phoneLayout.setError(phoneError);
            isValid = false;
        }

        // Get selected role
        int selectedRoleId = roleGroup.getCheckedRadioButtonId();
        if (selectedRoleId == -1) {
            Toast.makeText(this, "Please select a role", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        if (isValid) {
            RadioButton selectedRole = findViewById(selectedRoleId);
            String role = selectedRole.getText().toString().toLowerCase();
            performRegistration(fullName, email, password, studentId, university, phone, role);
        }
    }

    /**
     * Perform registration with SQLite database
     */
    private void performRegistration(String fullName, String email, String password, 
                                     String studentId, String university, String phone, String role) {
        progressBar.setVisibility(View.VISIBLE);
        registerButton.setEnabled(false);

        // Perform database operation in background (simulated with handler)
        new android.os.Handler().postDelayed(() -> {
            // Check if email already exists
            if (dbHelper.emailExists(email)) {
                progressBar.setVisibility(View.GONE);
                registerButton.setEnabled(true);
                emailLayout.setError("Email already registered");
            } else {
                // Create new user
                User user = new User(null, fullName, email, password, 
                                   studentId, university, phone, role);
                
                long userId = dbHelper.registerUser(user);
                
                progressBar.setVisibility(View.GONE);
                registerButton.setEnabled(true);
                
                if (userId > 0) {
                    Toast.makeText(RegisterActivity.this, 
                        "Registration successful! Please login.", 
                        Toast.LENGTH_SHORT).show();
                    
                    finish();
                } else {
                    Toast.makeText(RegisterActivity.this, 
                        "Registration failed. Please try again.", 
                        Toast.LENGTH_SHORT).show();
                }
            }
        }, 500); // Small delay to show progress
    }
}
