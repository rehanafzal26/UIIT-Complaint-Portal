# Postman API Testing Guide & Collection Specification

**Project:** UIIT Complaint Portal (Assignment 4)  
**Module:** Web Services & Postman API Testing (Required Component 2)

---

## 🚀 Overview

This document provides complete instructions for testing the **UIIT Complaint Portal Web Services** using **Postman**. It covers endpoint URLs, HTTP methods, headers, request body payloads, expected status codes, and step-by-step testing workflows.

---

## 📡 Base API Endpoints

| Resource | Base Endpoint URL |
|---|---|
| **Users API** | `https://crudcrud.com/api/88fdb77fb0c0423c8a91be247bf2bda9/users` |
| **Complaints API** | `https://crudcrud.com/api/88fdb77fb0c0423c8a91be247bf2bda9/complaints` |

---

## 🛠️ Postman Test Suite Execution (Step-by-Step)

### Request 1: Register User / Create User (`POST /users`)
- **HTTP Method:** `POST`
- **URL:** `https://crudcrud.com/api/88fdb77fb0c0423c8a91be247bf2bda9/users`
- **Headers:**
  - `Content-Type`: `application/json`
  - `Accept`: `application/json`
- **Body (raw JSON):**
```json
{
  "name": "Zain Ali",
  "email": "zain@uiit.edu.pk",
  "password": "password123",
  "gender": "Male",
  "role": "Student"
}
```
- **Expected Status Code:** `201 Created`
- **Postman Test Script:**
```javascript
pm.test("Status code is 201 Created", function () {
    pm.response.to.have.status(201);
});
pm.test("Response contains generated ID", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData).to.have.property("_id");
});
```

---

### Request 2: Fetch All Registered Users (`GET /users`)
- **HTTP Method:** `GET`
- **URL:** `https://crudcrud.com/api/88fdb77fb0c0423c8a91be247bf2bda9/users`
- **Headers:**
  - `Accept`: `application/json`
- **Expected Status Code:** `200 OK`
- **Postman Test Script:**
```javascript
pm.test("Status code is 200 OK", function () {
    pm.response.to.have.status(200);
});
pm.test("Response is a valid user array", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData).to.be.an('array');
});
```

---

### Request 3: Submit New Complaint (`POST /complaints`)
- **HTTP Method:** `POST`
- **URL:** `https://crudcrud.com/api/88fdb77fb0c0423c8a91be247bf2bda9/complaints`
- **Headers:**
  - `Content-Type`: `application/json`
  - `Accept`: `application/json`
- **Body (raw JSON):**
```json
{
  "title": "Defective Projector in Computer Lab 3",
  "category": "IT & Lab",
  "description": "The overhead projector in Computer Lab 3 has a broken HDMI port and flickers continuously during lectures.",
  "status": "Pending",
  "priority": "High",
  "date": "2025-02-25",
  "userEmail": "zain@uiit.edu.pk"
}
```
- **Expected Status Code:** `201 Created`
- **Postman Test Script:**
```javascript
pm.test("Status code is 201 Created", function () {
    pm.response.to.have.status(201);
});
pm.test("Response includes complaint details", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.title).to.eql("Defective Projector in Computer Lab 3");
});
```

---

### Request 4: Fetch All Complaints (`GET /complaints`)
- **HTTP Method:** `GET`
- **URL:** `https://crudcrud.com/api/88fdb77fb0c0423c8a91be247bf2bda9/complaints`
- **Headers:**
  - `Accept`: `application/json`
- **Expected Status Code:** `200 OK`
- **Postman Test Script:**
```javascript
pm.test("Status code is 200 OK", function () {
    pm.response.to.have.status(200);
});
pm.test("Response is an array of complaints", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData).to.be.an('array');
});
```

---

## 📋 How to Import Collection in Postman
1. Open **Postman**.
2. Click **Import** in the top left.
3. Choose **Raw Text** or create a new Collection named `UIIT Complaint Portal API`.
4. Add the 4 Requests outlined above with their HTTP Methods, Headers, Body, and Test Scripts.
5. Click **Run Collection** (Postman Runner) to execute all tests automatically in sequence!
