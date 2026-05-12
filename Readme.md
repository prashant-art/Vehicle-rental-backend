# 🚗 Vehicle Rental Management System - Backend

A comprehensive backend API for vehicle rental platform with role-based access control, JWT authentication, and MongoDB integration.

## 📋 Table of Contents
- [Tech Stack](#tech-stack)
- [Features](#features)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Configuration](#configuration)
- [Running the Application](#running-the-application)
- [API Endpoints](#api-endpoints)
- [Environment Variables](#environment-variables)
- [Deployment](#deployment)
- [Project Structure](#project-structure)

## 🛠 Tech Stack

| Technology | Version |
|------------|---------|
| Java | 21 |
| Spring Boot | 3.5.14 |
| MongoDB Atlas | Latest |
| JWT | 0.12.5 |
| Maven | 3.9+ |

## ✨ Features

### 👤 Customer Features
- User registration & login with JWT
- Browse available vehicles with filters
- View vehicle details
- Book vehicles (Daily/Weekly/Monthly)
- Dummy payment integration
- View booking history
- Cancel bookings

### 🏢 Agency Owner Features
- Dashboard with statistics
- Add/Edit/Delete vehicles
- Manage vehicle availability
- Approve/Complete bookings
- View booking requests

### 👑 Admin Features
- Dashboard with platform stats
- Approve/Reject vehicle listings
- Manage users (view/delete)
- View all bookings
- Revenue analytics
- Contact messages management

## 📋 Prerequisites

- Java 21 or higher
- MongoDB Atlas account (free tier)
- Maven 3.9+
- Git

## 🚀 Installation

### 1. Clone the repository
```bash
git clone https://github.com/prashant-art/Vehicle-rental-backend
cd vehicle-rental-backend