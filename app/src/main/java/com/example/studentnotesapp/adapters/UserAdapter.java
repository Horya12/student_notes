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
import com.example.studentnotesapp.models.User;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying users in admin panel
 */
public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private Context context;
    private List<User> usersList;
    private OnUserClickListener listener;

    public interface OnUserClickListener {
        void onUserDelete(User user);
    }

    public UserAdapter(Context context, List<User> usersList, OnUserClickListener listener) {
        this.context = context;
        this.usersList = usersList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = usersList.get(position);
        
        holder.nameText.setText(user.getFullName());
        holder.emailText.setText(user.getEmail());
        holder.studentIdText.setText("ID: " + user.getStudentId());
        holder.universityText.setText(user.getUniversity());
        holder.roleText.setText(user.getRole().toUpperCase());
        
        // Format date
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        String dateStr = sdf.format(new Date(user.getCreatedAt()));
        holder.dateText.setText("Joined: " + dateStr);
        
        // Set role badge color
        if ("admin".equals(user.getRole())) {
            holder.roleText.setBackgroundResource(R.drawable.badge_admin);
        } else {
            holder.roleText.setBackgroundResource(R.drawable.badge_student);
        }
        
        // Set click listener
        holder.deleteButton.setOnClickListener(v -> listener.onUserDelete(user));
    }

    @Override
    public int getItemCount() {
        return usersList.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView nameText, emailText, studentIdText, universityText, roleText, dateText;
        ImageButton deleteButton;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.user_card);
            nameText = itemView.findViewById(R.id.user_name);
            emailText = itemView.findViewById(R.id.user_email);
            studentIdText = itemView.findViewById(R.id.user_student_id);
            universityText = itemView.findViewById(R.id.user_university);
            roleText = itemView.findViewById(R.id.user_role);
            dateText = itemView.findViewById(R.id.user_date);
            deleteButton = itemView.findViewById(R.id.btn_delete);
        }
    }
}
