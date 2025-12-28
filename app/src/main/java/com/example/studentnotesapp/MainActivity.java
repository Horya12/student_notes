package com.example.studentnotesapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentnotesapp.adapters.NoteAdapter;
import com.example.studentnotesapp.api.RetrofitClient;
import com.example.studentnotesapp.database.DatabaseHelper;
import com.example.studentnotesapp.models.Note;
import com.example.studentnotesapp.models.Quote;
import com.example.studentnotesapp.utils.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Main Activity - Display notes and motivational quotes
 */
public class MainActivity extends AppCompatActivity {

    private RecyclerView notesRecyclerView;
    private NoteAdapter noteAdapter;
    private List<Note> notesList;
    private FloatingActionButton fabAddNote;
    private TextView quoteText, quoteAuthor, emptyView;
    
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Database and Session
        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        // Setup toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("My Notes");

        // Initialize views
        notesRecyclerView = findViewById(R.id.notes_recycler_view);
        fabAddNote = findViewById(R.id.fab_add_note);
        quoteText = findViewById(R.id.quote_text);
        quoteAuthor = findViewById(R.id.quote_author);
        emptyView = findViewById(R.id.empty_view);

        // Setup RecyclerView
        notesList = new ArrayList<>();
        noteAdapter = new NoteAdapter(this, notesList, new NoteAdapter.OnNoteClickListener() {
            @Override
            public void onNoteClick(Note note) {
                openNoteDetail(note);
            }

            @Override
            public void onNoteEdit(Note note) {
                editNote(note);
            }

            @Override
            public void onNoteDelete(Note note) {
                deleteNote(note);
            }
        });
        
        notesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        notesRecyclerView.setAdapter(noteAdapter);

        // Set click listeners
        fabAddNote.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditNoteActivity.class);
            startActivity(intent);
        });

        // Load data
        loadNotes();
        loadMotivationalQuote();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotes();
    }

    /**
     * Load notes from SQLite database
     */
    private void loadNotes() {
        String userId = sessionManager.getUserId();
        
        // Load notes from database
        notesList.clear();
        List<Note> notes = dbHelper.getUserNotes(userId);
        notesList.addAll(notes);
        noteAdapter.notifyDataSetChanged();
        
        // Show/hide empty view
        if (notesList.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            notesRecyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            notesRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Load motivational quote from public API
     */
    private void loadMotivationalQuote() {
        RetrofitClient.getQuoteApiService().getTodayQuote()
                .enqueue(new Callback<List<Quote>>() {
                    @Override
                    public void onResponse(Call<List<Quote>> call, Response<List<Quote>> response) {
                        if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                            Quote quote = response.body().get(0);
                            quoteText.setText("\"" + quote.getQuote() + "\"");
                            quoteAuthor.setText("- " + quote.getAuthor());
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Quote>> call, Throwable t) {
                        // Fallback quote
                        quoteText.setText("\"Success is not final, failure is not fatal: it is the courage to continue that counts.\"");
                        quoteAuthor.setText("- Winston Churchill");
                    }
                });
    }

    /**
     * Open note detail
     */
    private void openNoteDetail(Note note) {
        Intent intent = new Intent(MainActivity.this, NoteDetailActivity.class);
        intent.putExtra("noteId", note.getNoteId());
        startActivity(intent);
    }

    /**
     * Edit note
     */
    private void editNote(Note note) {
        Intent intent = new Intent(MainActivity.this, AddEditNoteActivity.class);
        intent.putExtra("noteId", note.getNoteId());
        startActivity(intent);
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
                    Toast.makeText(MainActivity.this, 
                        "Note deleted", 
                        Toast.LENGTH_SHORT).show();
                    loadNotes();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        
        // Hide admin menu if not admin
        if (!sessionManager.isAdmin()) {
            MenuItem adminItem = menu.findItem(R.id.action_admin);
            if (adminItem != null) {
                adminItem.setVisible(false);
            }
        }
        
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_admin) {
            startActivity(new Intent(this, AdminActivity.class));
            return true;
        } else if (id == R.id.action_categories) {
            startActivity(new Intent(this, CategoriesActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }

    /**
     * Logout user
     */
    private void logout() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    sessionManager.logout();
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}