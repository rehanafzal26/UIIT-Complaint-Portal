package com.example.appdevelopment.model;

import java.io.Serializable;

public class Complaint implements Serializable {

    private int id;
    private String title;
    private String category;
    private String description;
    private String status; // e.g. "Pending", "In Progress", "Resolved"
    private String priority; // e.g. "Low", "Medium", "High"
    private String date;
    private String userEmail;

    public Complaint() {
    }

    public Complaint(int id, String title, String category, String description,
                     String status, String priority, String date, String userEmail) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.date = date;
        this.userEmail = userEmail;
    }

    public Complaint(String title, String category, String description,
                     String status, String priority, String date, String userEmail) {
        this.title = title;
        this.category = category;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.date = date;
        this.userEmail = userEmail;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }
}
