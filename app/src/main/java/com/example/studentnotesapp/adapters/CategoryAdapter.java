package com.example.studentnotesapp.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentnotesapp.CategoryNotesActivity;
import com.example.studentnotesapp.R;
import com.example.studentnotesapp.models.Category;

import java.util.List;

/**
 * Adapter for displaying categories in grid
 */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private Context context;
    private List<Category> categoriesList;

    public CategoryAdapter(Context context, List<Category> categoriesList) {
        this.context = context;
        this.categoriesList = categoriesList;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categoriesList.get(position);
        
        holder.nameText.setText(category.getName());
        holder.countText.setText(category.getNoteCount() + " notes");
        
        // Set click listener to open category notes
        holder.cardView.setOnClickListener(v -> {
            Intent intent = new Intent(context, CategoryNotesActivity.class);
            intent.putExtra("category", category.getName());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return categoriesList.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView nameText, countText;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.category_card);
            nameText = itemView.findViewById(R.id.category_name);
            countText = itemView.findViewById(R.id.category_count);
        }
    }
}
