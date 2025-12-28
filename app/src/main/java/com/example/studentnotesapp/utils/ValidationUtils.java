package com.example.studentnotesapp.utils;

import android.text.TextUtils;
import android.util.Patterns;

/**
 * Input validation utility class
 */
public class ValidationUtils {

    /**
     * Validate email format
     */
    public static boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    /**
     * Validate password strength
     * Password must be at least 6 characters
     */
    public static boolean isValidPassword(String password) {
        return !TextUtils.isEmpty(password) && password.length() >= 6;
    }

    /**
     * Validate phone number
     * Must be 10 digits
     */
    public static boolean isValidPhoneNumber(String phone) {
        return !TextUtils.isEmpty(phone) && phone.matches("\\d{10}");
    }

    /**
     * Validate student ID
     * Must not be empty and should be alphanumeric
     */
    public static boolean isValidStudentId(String studentId) {
        return !TextUtils.isEmpty(studentId) && studentId.matches("[a-zA-Z0-9]+");
    }

    /**
     * Validate name
     * Must not be empty and should contain only letters and spaces
     */
    public static boolean isValidName(String name) {
        return !TextUtils.isEmpty(name) && name.matches("[a-zA-Z ]+");
    }

    /**
     * Validate required field
     */
    public static boolean isNotEmpty(String text) {
        return !TextUtils.isEmpty(text) && !text.trim().isEmpty();
    }

    /**
     * Get email validation error message
     */
    public static String getEmailError(String email) {
        if (TextUtils.isEmpty(email)) {
            return "Email is required";
        } else if (!isValidEmail(email)) {
            return "Invalid email format";
        }
        return null;
    }

    /**
     * Get password validation error message
     */
    public static String getPasswordError(String password) {
        if (TextUtils.isEmpty(password)) {
            return "Password is required";
        } else if (password.length() < 6) {
            return "Password must be at least 6 characters";
        }
        return null;
    }

    /**
     * Get phone validation error message
     */
    public static String getPhoneError(String phone) {
        if (TextUtils.isEmpty(phone)) {
            return "Phone number is required";
        } else if (!isValidPhoneNumber(phone)) {
            return "Phone number must be 10 digits";
        }
        return null;
    }

    /**
     * Get student ID validation error message
     */
    public static String getStudentIdError(String studentId) {
        if (TextUtils.isEmpty(studentId)) {
            return "Student ID is required";
        } else if (!isValidStudentId(studentId)) {
            return "Student ID must be alphanumeric";
        }
        return null;
    }

    /**
     * Get name validation error message
     */
    public static String getNameError(String name) {
        if (TextUtils.isEmpty(name)) {
            return "Name is required";
        } else if (!isValidName(name)) {
            return "Name must contain only letters";
        }
        return null;
    }
}
