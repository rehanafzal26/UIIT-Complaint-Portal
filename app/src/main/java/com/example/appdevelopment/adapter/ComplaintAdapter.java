package com.example.appdevelopment.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdevelopment.R;
import com.example.appdevelopment.model.Complaint;

import java.util.ArrayList;
import java.util.List;

public class ComplaintAdapter extends RecyclerView.Adapter<ComplaintAdapter.ViewHolder> {

    public interface OnComplaintClickListener {
        void onComplaintClick(Complaint complaint);
    }

    public interface OnComplaintMenuClickListener {
        void onEditComplaint(Complaint complaint);
        void onDeleteComplaint(Complaint complaint);
        void onChangeStatus(Complaint complaint, String newStatus);
    }

    private final Context context;
    private List<Complaint> complaintList;
    private final OnComplaintClickListener clickListener;
    private final OnComplaintMenuClickListener menuClickListener;

    public ComplaintAdapter(Context context, List<Complaint> complaintList,
                            OnComplaintClickListener clickListener,
                            OnComplaintMenuClickListener menuClickListener) {
        this.context = context;
        this.complaintList = complaintList != null ? complaintList : new ArrayList<>();
        this.clickListener = clickListener;
        this.menuClickListener = menuClickListener;
    }

    public void updateList(List<Complaint> newList) {
        this.complaintList = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_complaint, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Complaint complaint = complaintList.get(position);

        holder.tvTitle.setText(complaint.getTitle());
        holder.tvCategory.setText(complaint.getCategory());
        holder.tvDescription.setText(complaint.getDescription());
        holder.tvDate.setText(complaint.getDate());
        holder.tvPriority.setText(complaint.getPriority() + " Priority");

        String status = complaint.getStatus();
        holder.tvStatus.setText(status);

        if ("Resolved".equalsIgnoreCase(status)) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_resolved);
            holder.tvStatus.setTextColor(Color.parseColor("#388E3C"));
        } else if ("In Progress".equalsIgnoreCase(status)) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_in_progress);
            holder.tvStatus.setTextColor(Color.parseColor("#1976D2"));
        } else {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
            holder.tvStatus.setTextColor(Color.parseColor("#FB8C00"));
        }

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onComplaintClick(complaint);
            }
        });

        holder.btnMenu.setOnClickListener(v -> showPopupMenu(v, complaint));
    }

    private void showPopupMenu(View view, Complaint complaint) {
        PopupMenu popupMenu = new PopupMenu(context, view);
        popupMenu.getMenuInflater().inflate(R.menu.menu_complaint_item_context, popupMenu.getMenu());

        popupMenu.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_edit) {
                if (menuClickListener != null) menuClickListener.onEditComplaint(complaint);
                return true;
            } else if (itemId == R.id.action_mark_resolved) {
                if (menuClickListener != null) menuClickListener.onChangeStatus(complaint, "Resolved");
                return true;
            } else if (itemId == R.id.action_mark_in_progress) {
                if (menuClickListener != null) menuClickListener.onChangeStatus(complaint, "In Progress");
                return true;
            } else if (itemId == R.id.action_delete) {
                if (menuClickListener != null) menuClickListener.onDeleteComplaint(complaint);
                return true;
            }
            return false;
        });

        popupMenu.show();
    }

    @Override
    public int getItemCount() {
        return complaintList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCategory, tvDescription, tvDate, tvStatus, tvPriority;
        ImageView btnMenu;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            btnMenu = itemView.findViewById(R.id.btnMenu);
        }
    }
}
