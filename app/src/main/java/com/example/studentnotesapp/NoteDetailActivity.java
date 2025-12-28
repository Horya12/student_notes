package com.example.studentnotesapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.studentnotesapp.database.DatabaseHelper;
import com.example.studentnotesapp.models.Note;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NoteDetailActivity extends AppCompatActivity {

    private TextView titleView, contentView, subjectView, categoryView,
            createdAtView, updatedAtView;
    private Toolbar toolbar;

    private DatabaseHelper dbHelper;
    private String noteId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_detail);

        // Init DB helper
        dbHelper = new DatabaseHelper(this);

        // Views
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        titleView = findViewById(R.id.title_view);
        contentView = findViewById(R.id.content_view);
        subjectView = findViewById(R.id.subject_view);
        categoryView = findViewById(R.id.category_view);
        createdAtView = findViewById(R.id.created_at_view);
        updatedAtView = findViewById(R.id.updated_at_view);

        // Get note ID from intent
        noteId = getIntent().getStringExtra("noteId");
        if (noteId == null) {
            Toast.makeText(this, "No note ID supplied", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadNote();
    }

    /** Load note from SQLite */
    private void loadNote() {
        Note note = dbHelper.getNoteById(noteId);
        if (note == null) {
            Toast.makeText(this, "Note not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        titleView.setText(note.getTitle());
        contentView.setText(note.getContent());
        subjectView.setText(note.getSubject());
        categoryView.setText(note.getCategory());

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault());
        createdAtView.setText(sdf.format(new Date(note.getCreatedAt())));
        updatedAtView.setText(sdf.format(new Date(note.getUpdatedAt())));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.note_detail_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_edit) {
            // Edit note
            Intent intent = new Intent(this, AddEditNoteActivity.class);
            intent.putExtra("noteId", noteId);
            startActivity(intent);
            finish();
            return true;
        } else if (id == R.id.action_delete) {
            // Delete note
            deleteNote();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }

    /** Delete note (SQLite) */
    private void deleteNote() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to delete this note?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteNote(noteId);
                    Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show();
                    // Return to MainActivity
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
