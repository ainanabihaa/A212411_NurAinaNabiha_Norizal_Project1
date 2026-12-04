
# 🏡 StayMate — Project 1

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Android Studio](https://img.shields.io/badge/Android_Studio-3DDC84?style=for-the-badge&logo=androidstudio&logoColor=white)
![Platform](https://img.shields.io/badge/Platform-Android-green?style=for-the-badge)
![Project](https://img.shields.io/badge/Project-01-blue?style=for-the-badge)

## Project Overview

**StayMate** is a mobile rental accommodation application designed to help university students discover suitable rental properties, manage accommodation arrangements, and communicate with other users through a single platform.

Developed using Kotlin and Jetpack Compose, this project focuses on intuitive user interfaces, seamless navigation, interactive components and functional rental management features.

This application was developed as Project 1 for the Mobile Application Programming course at Universiti Kebangsaan Malaysia (UKM).


## Problem Statement

University students, particularly those studying at Universiti Kebangsaan Malaysia (UKM), often face difficulties finding suitable and affordable rental accommodation due to scattered information about rental prices, locations, facilities and room availability.

This makes the rental search process time consuming and challenging, potentially affecting students' financial planning, convenience and overall well being.

To address this issue, **StayMate** is developed as a student focused mobile application that centralizes rental listings that allows students to explore available accommodation, save preferred properties and communicate with property representatives.

## Sustainable Development Goal (SDG)

![SDG 11](https://img.shields.io/badge/SDG_11-Sustainable_Cities_and_Communities-F99D26?style=for-the-badge)

By improving access to rental information and supporting informed housing decisions, StayMate contributes to **SDG 11: Sustainable Cities and Communities**, particularly in promoting more accessible and inclusive housing opportunities.

## Key Features

| Feature | Description |
|---|---|
| Rental Discovery | Browse available rental properties and accommodation options. |
| Rental Details | View property information, rental prices, room details, and facilities. |
| Wishlist | Add and remove preferred rental properties. |
| Add Listing | Create new rental listings within the application. |
| My Listings | View and manage personally created rental listings. |
| Messaging | Send and display messages through a simulated messaging interface. |
| Tenant Assignment | Assign tenants to available rooms. |
| Tenant Invitations | Manage tenant invitations and responses. |
| Tenant Leave Requests | Submit and manage requests to leave rental accommodation. |
| My Rentals | View and manage personal rental arrangements. |
| User Profile | Access personal information and accommodation preferences. |

## Technology Stack

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| Jetpack Compose | Declarative UI development |
| Material Design 3 | UI components and visual consistency |
| Navigation Compose | Navigation between application screens |
| ViewModel | UI state and application logic management |
| Gradle | Build automation and dependency management |
| Android Studio | Integrated development environment |

## Project Structure

```text
StayMate/
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           │   ├── data/
│           │   ├── navigation/
│           │   ├── screens/
│           │   ├── viewmodel/
│           │   └── com/example/...
│           ├── res/
│           └── AndroidManifest.xml
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

| Directory | Description |
|---|---|
| `data/` | Data models for rentals, rooms, messages, tenant invitations, and leave requests |
| `navigation/` | Application navigation configuration |
| `screens/` | Individual application screens and UI components |
| `viewmodel/` | Application state and business logic |
| `res/` | Images, fonts, icons, and other application resources |

## roject Scope and Limitations

Project 1 focuses on user interface development, navigation, state management, and functional application interactions.

The current implementation has the following limitations:

- Application data is managed in memory using ViewModel.
- Data is not permanently stored in a local or remote database.
- Messaging functionality is simulated and does not support real-time communication between devices.
- Changes made during an application session may be lost when the application is restarted.
- External API integration and cloud-based services are not included in this version.

These limitations define the development scope of Project 1 and provide a foundation for further improvements in Project 2.

## Video Demonstration

Watch the Video Submission Report (VSR) to explore the application's interface, functionality, and key features.

[![Watch on YouTube](https://img.shields.io/badge/Watch_Project_1_Demonstration-FF0000?style=for-the-badge&logo=youtube&logoColor=white)](https://youtu.be/w97rat79MYc?si=XvW72fMcvp-6icOm)

## Getting Started

### Prerequisites

- Android Studio
- Android SDK
- Android emulator or physical Android device
- Git

### Installation

1. Clone this repository:

   ```bash
   git clone https://github.com/ainanabihaa/A212411_NurAinaNabiha_Norizal_Project1.git
   ```

2. Open the cloned project in Android Studio.
3. Allow Gradle to synchronise and download the required dependencies.
4. Select an Android emulator or connect a physical Android device.
5. Click **Run** to build and launch the application.

## 💡 Learning Outcomes

Through the development of StayMate, I gained practical experience in:

- Developing interactive Android interfaces using Jetpack Compose.
- Applying Material Design principles to create consistent and user-friendly interfaces.
- Implementing navigation between multiple application screens.
- Managing application state and user interactions using ViewModel.
- Developing functional rental and tenant management features.
- Organising source code into structured and maintainable components.
- Translating real-world problems into functional mobile application solutions.

## 🔮 Future Development

Project 1 establishes the foundation for StayMate. Future development in Project 2 will focus on extending the application's functionality through:

- Persistent data storage using Room Database.
- External API integration.
- Device sensor integration.
- Cloud-based services.
- Improved application functionality and user experience.

## 👩‍💻 Author

**Nur Aina Nabiha binti Norizal**

- **Matric Number:** A212411
- **Programme:** Bachelor of Computer Science
- **Specialisation:** Software Technology
- **Course:** Mobile Application Programming
- **University:** Universiti Kebangsaan Malaysia (UKM)

---

<p align="center">
  <b>StayMate — Find Your Space, Find Your Place.</b>
  <br><br>
  Developed as part of the Mobile Application Programming course.
  <br>
  Universiti Kebangsaan Malaysia (UKM)
  <br><br>
  © 2026 StayMate
</p>
