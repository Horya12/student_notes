package com.example.studentnotesapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.studentnotesapp.database.DatabaseHelper;
import com.example.studentnotesapp.models.Note;
import com.example.studentnotesapp.utils.SessionManager;
import com.example.studentnotesapp.utils.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Activity for adding or editing notes
 */
public class AddEditNoteActivity extends AppCompatActivity {

    private TextInputLayout titleLayout, contentLayout, subjectLayout, categoryLayout;
    private TextInputEditText titleInput, contentInput;
    private AutoCompleteTextView subjectInput, categoryInput;
    private Button saveButton;
    private ProgressBar progressBar;
    
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private String noteId = null;
    private boolean isEditMode = false;

    // Predefined subjects and categories
    private String[] subjects = {"Mathematics", "Physics", "Chemistry", "Biology", 
                                 "Computer Science", "English", "History", "Geography", "Other"};
    private String[] categories = {"Lecture Notes", "Lab Notes", "Assignment", "Exam Prep", 
                                   "Project", "Research", "Summary", "Other"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_note);

        // Initialize Database and Session
        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        // Setup toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        // Check if editing existing note
        if (getIntent().hasExtra("noteId")) {
            noteId = getIntent().getStringExtra("noteId");
            isEditMode = true;
            getSupportActionBar().setTitle("Edit Note");
        } else {
            getSupportActionBar().setTitle("Add Note");
        }

        // Initialize views
        titleLayout = findViewById(R.id.title_layout);
        contentLayout = findViewById(R.id.content_layout);
        subjectLayout = findViewById(R.id.subject_layout);
        categoryLayout = findViewById(R.id.category_layout);
        
        titleInput = findViewById(R.id.title_input);
        contentInput = findViewById(R.id.content_input);
        subjectInput = findViewById(R.id.subject_input);
        categoryInput = findViewById(R.id.category_input);
        
        saveButton = findViewById(R.id.save_button);
        progressBar = findViewById(R.id.progress_bar);

        // Setup dropdowns
        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_dropdown_item_1line, subjects);
        subjectInput.setAdapter(subjectAdapter);
        
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_dropdown_item_1line, categories);
        categoryInput.setAdapter(categoryAdapter);

        // Set click listeners
        saveButton.setOnClickListener(v -> validateAndSave());
        toolbar.setNavigationOnClickListener(v -> finish());

        // Load note if editing
        if (isEditMode) {
            loadNote();
        }
    }

    /**
     * Load existing note for editing
     */
    private void loadNote() {
        progressBar.setVisibility(View.VISIBLE);
        
        Note note = dbHelper.getNoteById(noteId);
        progressBar.setVisibility(View.GONE);
        
        if (note != null) {
            titleInput.setText(note.getTitle());
            contentInput.setText(note.getContent());
            subjectInput.setText(note.getSubject(), false);
            categoryInput.setText(note.getCategory(), false);
        } else {
            Toast.makeText(this, "Failed to load note", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Validate inputs and save note
     */
    private void validateAndSave() {
        String title = titleInput.getText().toString().trim();
        String content = contentInput.getText().toString().trim();
        String subject = subjectInput.getText().toString().trim();
        String category = categoryInput.getText().toString().trim();

        // Reset errors
        titleLayout.setError(null);
        contentLayout.setError(null);
        subjectLayout.setError(null);
        categoryLayout.setError(null);

        boolean isValid = true;

        // Validate title
        if (!ValidationUtils.isNotEmpty(title)) {
            titleLayout.setError("Title is required");
            isValid = false;
        }

        // Validate content
        if (!ValidationUtils.isNotEmpty(content)) {
            contentLayout.setError("Content is required");
            isValid = false;
        }

        // Validate subject
        if (!ValidationUtils.isNotEmpty(subject)) {
            subjectLayout.setError("Subject is required");
            isValid = false;
        }

        // Validate category
        if (!ValidationUtils.isNotEmpty(category)) {
            categoryLayout.setError("Category is required");
            isValid = false;
        }

        if (isValid) {
            saveNote(title, content, subject, category);
        }
    }

    /**
     * Save note to SQLite database
     */
    private void saveNote(String title, String content, String subject, String category) {
        progressBar.setVisibility(View.VISIBLE);
        saveButton.setEnabled(false);

        String userId = sessionManager.getUserId();
        
        if (isEditMode) {
            // Update existing note
            Note note = new Note(noteId, userId, title, content, subject, category);
            int rowsAffected = dbHelper.updateNote(note);
            
            progressBar.setVisibility(View.GONE);
            
            if (rowsAffected > 0) {
                Toast.makeText(this, "Note updated successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                saveButton.setEnabled(true);
                Toast.makeText(this, "Failed to update note", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Create new note
            Note note = new Note(null, userId, title, content, subject, category);
            note.setUserName(sessionManager.getUserName());
            
            long noteId = dbHelper.addNote(note);
            progressBar.setVisibility(View.GONE);
            
            if (noteId > 0) {
                Toast.makeText(this, "Note added successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                saveButton.setEnabled(true);
                Toast.makeText(this, "Failed to add note", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
