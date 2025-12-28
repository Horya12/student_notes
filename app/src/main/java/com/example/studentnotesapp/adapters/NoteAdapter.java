package com.example.studentnotesapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentnotesapp.R;
import com.example.studentnotesapp.models.Note;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying notes in RecyclerView
 */
public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    private Context context;
    private List<Note> notesList;
    private OnNoteClickListener listener;

    public interface OnNoteClickListener {
        void onNoteClick(Note note);
        void onNoteEdit(Note note);
        void onNoteDelete(Note note);
    }

    public NoteAdapter(Context context, List<Note> notesList, OnNoteClickListener listener) {
        this.context = context;
        this.notesList = notesList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = notesList.get(position);
        
        holder.titleText.setText(note.getTitle());
        holder.contentText.setText(note.getContent());
        holder.subjectText.setText(note.getSubject());
        holder.categoryText.setText(note.getCategory());
        
        // Format date
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        String dateStr = sdf.format(new Date(note.getUpdatedAt()));
        holder.dateText.setText(dateStr);
        
        // Set click listeners
        holder.cardView.setOnClickListener(v -> listener.onNoteClick(note));
        holder.editButton.setOnClickListener(v -> listener.onNoteEdit(note));
        holder.deleteButton.setOnClickListener(v -> listener.onNoteDelete(note));
    }

    @Override
    public int getItemCount() {
        return notesList.size();
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView titleText, contentText, subjectText, categoryText, dateText;
        ImageButton editButton, deleteButton;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.note_card);
            titleText = itemView.findViewById(R.id.note_title);
            contentText = itemView.findViewById(R.id.note_content);
            subjectText = itemView.findViewById(R.id.note_subject);
            categoryText = itemView.findViewById(R.id.note_category);
            dateText = itemView.findViewById(R.id.note_date);
            editButton = itemView.findViewById(R.id.btn_edit);
            deleteButton = itemView.findViewById(R.id.btn_delete);
        }
    }
}
