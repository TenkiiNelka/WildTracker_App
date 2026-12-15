# 🐾 WildTracker – Wildlife Observation & Monitoring App

WildTracker is an Android-based wildlife observation and data collection application designed to support researchers and wildlife enthusiasts in recording, managing, and visualizing wildlife sightings.

Developed as a university Mobile Computing project, WildTracker focuses on making wildlife data collection more accessible, organized, and reliable, particularly in remote environments with limited internet connectivity.

## 🌿 Key Features

- **Wildlife Observation Recording** – Record structured information about wildlife sightings.
- **Offline-First Data Storage** – Store observation records locally using Room Database (SQLite), allowing users to work without an internet connection.
- **GPS Location Tracking** – Capture geographical coordinates of wildlife observations.
- **Interactive Map Visualization** – View historical wildlife sightings through Google Maps.
- **Photo Capture** – Capture and attach wildlife photographs using CameraX.
- **Audio Recording** – Record audio associated with wildlife observations using MediaRecorder.
- **Cloud Synchronization** – Synchronize locally stored data with Supabase when connectivity is available.
- **Dashboard & Analytics** – Explore observation data through visual summaries and statistics.
- **User Authentication** – User authentication through Supabase Auth.

## 🛠️ Technologies Used

- **Kotlin** – Primary programming language.
- **Android Jetpack Compose** – Modern Android UI development.
- **Room Database (SQLite)** – Local data storage and persistence.
- **Supabase** – Backend and cloud services.
- **PostgREST** – Database communication and API integration.
- **Supabase Storage** – Multimedia file storage.
- **Supabase Auth** – User authentication.
- **Google Maps & GPS** – Location tracking and map visualization.
- **CameraX** – Wildlife photo capture.
- **Android MediaRecorder** – Audio recording.

## 🏗️ Architecture Overview

WildTracker follows an offline-first architecture:

1. Users record wildlife observations through the Android application.
2. Observation data is stored locally using Room Database.
3. GPS coordinates and multimedia attachments are associated with observations.
4. When internet connectivity is available, data can be synchronized with Supabase.
5. The application retrieves and visualizes observation data through its dashboard and map interface.

This approach helps maintain data availability even in environments with unreliable network connectivity.

## 🔐 Security Notice

This project uses Supabase for backend services.

- Never commit Supabase secret keys or service-role keys.
- Keep sensitive credentials outside the public repository.
- Configure appropriate Row Level Security (RLS) policies.
- Review storage bucket permissions before deploying the application.

## 🚀 Future Improvements

- AI/ML-based wildlife species identification.
- Improved wildlife population and distribution analysis.
- Enhanced synchronization and conflict resolution.
- Additional geographical and environmental insights.

---

**WildTracker – Making Wildlife Observation Smarter, More Accessible, and More Connected.** 🐾

## 📱 Application Screenshots

### Dashboard
![Dashboard](screenshots/dashboard.jpeg)

### Splash Screen
![Splash Screen](screenshots/splashscreen.jpeg)

### Authentication

#### Sign In
![Sign In](screenshots/sign in.jpeg)

#### Sign Out
![Sign Out](screenshots/sign out.jpeg)

### Observation Management

#### Observation Form
![Observation Form](screenshots/observation%20details%201.jpeg)

#### Observation Details
![Observation Details](screenshots/observation details.jpeg)

#### Observation Details – View 1
![Observation Details 1](screenshots/observation details 1.jpeg)

#### Observation Details – View 2
![Observation Details 2](screenshots/observation details 2.jpeg)

### Wildlife Map
![Wildlife Map](screenshots/map.jpeg)

### Past Records
![Past Records](screenshots/past records.jpeg)



