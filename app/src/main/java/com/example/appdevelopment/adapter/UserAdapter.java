package com.example.appdevelopment.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdevelopment.R;
import com.example.appdevelopment.model.User;

import java.util.ArrayList;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {

    public interface OnUserClickListener {
        void onUserClick(User user);
        void onUserLongClick(User user);
    }

    private final Context context;
    private List<User> userList;
    private final OnUserClickListener listener;

    public UserAdapter(Context context, List<User> userList, OnUserClickListener listener) {
        this.context = context;
        this.userList = userList != null ? userList : new ArrayList<>();
        this.listener = listener;
    }

    public void updateList(List<User> newList) {
        this.userList = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = userList.get(position);

        holder.tvUserName.setText(user.getName());
        holder.tvUserEmail.setText(user.getEmail());
        holder.tvUserRole.setText(user.getRole());
        holder.tvUserGender.setText("Gender: " + user.getGender() + " | ID: #" + user.getId());

        if ("Admin".equalsIgnoreCase(user.getRole())) {
            holder.tvUserRole.setBackgroundResource(R.drawable.bg_status_in_progress);
            holder.tvUserRole.setTextColor(Color.parseColor("#1976D2"));
            holder.ivUserAvatar.setColorFilter(Color.parseColor("#1976D2"));
        } else {
            holder.tvUserRole.setBackgroundResource(R.drawable.bg_priority_chip);
            holder.tvUserRole.setTextColor(Color.parseColor("#1E88E5"));
            holder.ivUserAvatar.setColorFilter(Color.parseColor("#1E88E5"));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onUserClick(user);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onUserLongClick(user);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserName, tvUserEmail, tvUserRole, tvUserGender;
        ImageView ivUserAvatar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserEmail = itemView.findViewById(R.id.tvUserEmail);
            tvUserRole = itemView.findViewById(R.id.tvUserRole);
            tvUserGender = itemView.findViewById(R.id.tvUserGender);
            ivUserAvatar = itemView.findViewById(R.id.ivUserAvatar);
        }
    }
}
