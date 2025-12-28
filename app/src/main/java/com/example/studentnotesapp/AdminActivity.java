package com.example.studentnotesapp;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentnotesapp.adapters.AdminNoteAdapter;
import com.example.studentnotesapp.adapters.UserAdapter;
import com.example.studentnotesapp.database.DatabaseHelper;
import com.example.studentnotesapp.models.Note;
import com.example.studentnotesapp.models.User;

import java.util.List;

/**
 * Admin Activity - Dashboard for managing all users and notes
 * Uses SQLite database
 */
public class AdminActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private RecyclerView usersRecyclerView, notesRecyclerView;
    private TextView totalUsers, totalNotes;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Initialize database
        dbHelper = new DatabaseHelper(this);

        // Setup toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Initialize views
        usersRecyclerView = findViewById(R.id.users_list);
        notesRecyclerView = findViewById(R.id.notes_list);
        totalUsers = findViewById(R.id.total_users);
        totalNotes = findViewById(R.id.total_notes);

        // Setup RecyclerViews
        usersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        notesRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Load data
        loadUsers();
        loadNotes();
        loadStatistics();
    }

    /**
     * Load all users from SQLite
     */
    private void loadUsers() {
        List<User> users = dbHelper.getAllUsers();
        
        UserAdapter adapter = new UserAdapter(this, users, new UserAdapter.OnUserClickListener() {
            @Override
            public void onUserDelete(User user) {
                deleteUser(user);
            }
        });
        
        usersRecyclerView.setAdapter(adapter);
    }

    /**
     * Load all notes from SQLite
     */
    private void loadNotes() {
        List<Note> notes = dbHelper.getAllNotes();
        
        AdminNoteAdapter adapter = new AdminNoteAdapter(this, notes, new AdminNoteAdapter.OnNoteClickListener() {
            @Override
            public void onNoteDelete(Note note) {
                deleteNote(note);
            }
        });
        
        notesRecyclerView.setAdapter(adapter);
    }

    /**
     * Load statistics
     */
    private void loadStatistics() {
        int userCount = dbHelper.getUserCount();
        int noteCount = dbHelper.getNoteCount();
        
        totalUsers.setText(String.valueOf(userCount));
        totalNotes.setText(String.valueOf(noteCount));
    }

    /**
     * Delete user
     */
    private void deleteUser(User user) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete User")
                .setMessage("Are you sure you want to delete this user? This will also delete all their notes.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteUser(user.getUserId());
                    android.widget.Toast.makeText(AdminActivity.this, 
                        "User deleted", 
                        android.widget.Toast.LENGTH_SHORT).show();
                    loadUsers();
                    loadNotes();
                    loadStatistics();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Delete note
     */
    private void deleteNote(Note note) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to delete this note?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteNote(note.getNoteId());
                    android.widget.Toast.makeText(AdminActivity.this, 
                        "Note deleted", 
                        android.widget.Toast.LENGTH_SHORT).show();
                    loadNotes();
                    loadStatistics();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
