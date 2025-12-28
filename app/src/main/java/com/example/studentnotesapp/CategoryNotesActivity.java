package com.example.studentnotesapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentnotesapp.adapters.NoteAdapter;
import com.example.studentnotesapp.database.DatabaseHelper;
import com.example.studentnotesapp.models.Note;
import com.example.studentnotesapp.utils.SessionManager;

import java.util.List;

/**
 * Shows notes belonging to a specific category for the logged-in user.
 * Fully SQLite based.
 */
public class CategoryNotesActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private RecyclerView notesRecyclerView;
    private TextView emptyView;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private String userId;
    private String category;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_notes);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        notesRecyclerView = findViewById(R.id.notes_recycler);
        emptyView = findViewById(R.id.empty_view);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        userId = sessionManager.getUserId();
        category = getIntent().getStringExtra("category");

        if (category == null) {
            finish();
            return;
        }

        getSupportActionBar().setTitle(category);
        loadNotes();
    }

    private void loadNotes() {
        List<Note> notes = dbHelper.getNotesByCategory(userId, category);
        
        if (notes.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            notesRecyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            notesRecyclerView.setVisibility(View.VISIBLE);
            
            NoteAdapter adapter = new NoteAdapter(this, notes, new NoteAdapter.OnNoteClickListener() {
                @Override
                public void onNoteClick(Note note) {
                    Intent intent = new Intent(CategoryNotesActivity.this, NoteDetailActivity.class);
                    intent.putExtra("noteId", note.getNoteId());
                    startActivity(intent);
                }

                @Override
                public void onNoteEdit(Note note) {
                    Intent intent = new Intent(CategoryNotesActivity.this, AddEditNoteActivity.class);
                    intent.putExtra("noteId", note.getNoteId());
                    startActivity(intent);
                }

                @Override
                public void onNoteDelete(Note note) {
                    dbHelper.deleteNote(note.getNoteId());
                    loadNotes();
                }
            });
            
            notesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            notesRecyclerView.setAdapter(adapter);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotes(); // Refresh when returning from detail/edit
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
