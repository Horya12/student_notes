package com.example.studentnotesapp;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentnotesapp.adapters.CategoryAdapter;
import com.example.studentnotesapp.database.DatabaseHelper;
import com.example.studentnotesapp.models.Category;
import com.example.studentnotesapp.models.Note;
import com.example.studentnotesapp.utils.SessionManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Shows a list of distinct categories for the logged-in user.
 * Data comes from SQLite.
 */
public class CategoriesActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private RecyclerView categoriesRecyclerView;
    private TextView emptyView;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categories);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        categoriesRecyclerView = findViewById(R.id.categories_recycler);
        emptyView = findViewById(R.id.empty_view);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        userId = sessionManager.getUserId();

        loadCategories();
    }

    private void loadCategories() {
        List<Note> notes = dbHelper.getUserNotes(userId);
        Map<String, Integer> categoryCount = new HashMap<>();

        for (Note note : notes) {
            String cat = note.getCategory();
            categoryCount.put(cat, categoryCount.getOrDefault(cat, 0) + 1);
        }

        if (categoryCount.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            categoriesRecyclerView.setVisibility(View.GONE);
            return;
        }

        emptyView.setVisibility(View.GONE);
        categoriesRecyclerView.setVisibility(View.VISIBLE);

        List<Category> categories = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : categoryCount.entrySet()) {
            categories.add(new Category(entry.getKey(), entry.getValue()));
        }

        CategoryAdapter adapter = new CategoryAdapter(this, categories);
        categoriesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        categoriesRecyclerView.setAdapter(adapter);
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
