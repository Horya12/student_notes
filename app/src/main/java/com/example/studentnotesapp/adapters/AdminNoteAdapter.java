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
 * Adapter for displaying all notes in admin panel
 */
public class AdminNoteAdapter extends RecyclerView.Adapter<AdminNoteAdapter.NoteViewHolder> {

    private Context context;
    private List<Note> notesList;
    private OnNoteClickListener listener;

    public interface OnNoteClickListener {
        void onNoteDelete(Note note);
    }

    public AdminNoteAdapter(Context context, List<Note> notesList, OnNoteClickListener listener) {
        this.context = context;
        this.notesList = notesList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = notesList.get(position);
        
        holder.titleText.setText(note.getTitle());
        holder.contentText.setText(note.getContent());
        holder.subjectText.setText(note.getSubject());
        holder.categoryText.setText(note.getCategory());
        holder.userText.setText("User ID: " + note.getUserId());
        
        // Format date
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        String dateStr = sdf.format(new Date(note.getUpdatedAt()));
        holder.dateText.setText(dateStr);
        
        // Set click listener
        holder.deleteButton.setOnClickListener(v -> listener.onNoteDelete(note));
    }

    @Override
    public int getItemCount() {
        return notesList.size();
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView titleText, contentText, subjectText, categoryText, userText, dateText;
        ImageButton deleteButton;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.note_card);
            titleText = itemView.findViewById(R.id.note_title);
            contentText = itemView.findViewById(R.id.note_content);
            subjectText = itemView.findViewById(R.id.note_subject);
            categoryText = itemView.findViewById(R.id.note_category);
            userText = itemView.findViewById(R.id.note_user);
            dateText = itemView.findViewById(R.id.note_date);
            deleteButton = itemView.findViewById(R.id.btn_delete);
        }
    }
}
