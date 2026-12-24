# AI To-Do

### An Intelligent & Minimal Task Management Application

\<p align="center">
&#x20; \<b>Organize Your Tasks. Simplify Your Day. Stay Productive.\</b>
\</p>

\<p align="center">
&#x20; \<img src="[https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge\&logo=android\&logoColor=white)" />
&#x20; \<img src="[https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge\&logo=kotlin\&logoColor=white)" />
&#x20; \<img src="[https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge\&logo=jetpackcompose\&logoColor=white)" />
&#x20; \<img src="[https://img.shields.io/badge/AI-Google%20Gemini-8E75B2?style=for-the-badge&logo=googlegemini&logoColor=white](https://img.shields.io/badge/AI-Google%20Gemini-8E75B2?style=for-the-badge\&logo=googlegemini\&logoColor=white)" />
\</p>

---

## Overview

**AI To-Do** is an Android-based task management application designed to make everyday task organization simple, efficient, and accessible.

Built using Kotlin and Jetpack Compose, the application combines a clean user interface with local data management and Google Gemini AI integration.

The project focuses on providing a lightweight task management experience while exploring the possibilities of integrating AI capabilities into everyday productivity applications.

## Key Highlights

- **Minimal User Experience:** Clean and intuitive Android interface.
- **Local Data Management:** Room Database integration for local persistence.
- **AI Integration:** Google Gemini API configuration for AI-powered capabilities.
- **Modern Android Development:** Built with Kotlin and Jetpack Compose.
- **Asynchronous Processing:** Kotlin Coroutines for asynchronous operations.
- **Preference Management:** Android DataStore integration.

## Technology Stack

| Technology        | Purpose                      |
| ----------------- | ---------------------------- |
| Kotlin            | Primary programming language |
| Jetpack Compose   | Modern declarative UI        |
| Material 3        | UI components and styling    |
| Room Database     | Local database management    |
| DataStore         | Local preference storage     |
| Kotlin Coroutines | Asynchronous programming     |
| Google Gemini API | AI integration               |
| Gradle Kotlin DSL | Build configuration          |
| Android Studio    | Development environment      |

## Architecture & Project Structure

```text
AI-To-Do/
│
├── .github/
│   └── workflows/
│
├── app/
│   ├── build.gradle.kts
│   └── src/
│
├── gradle/
│
├── .env.example
├── .gitignore
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── settings.gradle.kts
├── metadata.json
│
└── README.md
```

## Getting Started

Follow these steps to run the project locally.

### Prerequisites

- Android Studio
- Android SDK
- Kotlin support
- Git
- Google Gemini API key (for Gemini-powered functionality)

### 1. Clone the Repository

```bash
git clone https://github.com/KarthikeyanSA369/AI-To-Do.git
```

### 2. Navigate to the Project

```bash
cd AI-To-Do
```

### 3. Open in Android Studio

1. Launch Android Studio.
2. Select **Open**.
3. Choose the cloned project directory.
4. Allow Gradle synchronization to complete.
5. Wait for the required dependencies to download.

### 4. Configure Environment Variables

Create a `.env` file in the root directory.

Use `.env.example` as a reference.

```env
GEMINI_API_KEY=YOUR_GEMINI_API_KEY
```

Replace `YOUR_GEMINI_API_KEY` with your actual API key.

Get an API key from [Google AI Studio](https://aistudio.google.com/apikey).

**Important:** Never commit your actual API key or other sensitive credentials to GitHub.

### 5. Configure Debug Signing

If the project cannot locate its configured debug keystore, follow the repository's original setup instructions and remove the debug signing configuration assignment from `app/build.gradle.kts` for local development.

### 6. Run the Application

1. Connect an Android device or start an emulator.
2. Enable USB debugging if using a physical device.
3. Select the target device in Android Studio.
4. Click **Run**.

Alternatively, build using:

```bash
./gradlew assembleDebug
```

On Windows:

```bash
gradlew.bat assembleDebug
```

## AI Integration

The project includes Google Gemini API configuration to support AI-powered functionality.

The API key is managed through the project's environment configuration.

AI capabilities depend on the corresponding implementation and valid API configuration.

## Database

The project uses **Room Database**, an abstraction layer over SQLite, for local data persistence.

This supports a locally managed data architecture and reduces dependence on external database services for local storage.

## Future Improvements

Potential areas for further development:

- [ ] Enhanced AI-powered task assistance
- [ ] Smart task prioritization
- [ ] Intelligent task recommendations
- [ ] Task reminders and notifications
- [ ] Productivity analytics
- [ ] Advanced task categorization
- [ ] Calendar integration
- [ ] Improved application personalization

## Contributing

Contributions, suggestions, and improvements are welcome.

1. Fork this repository.
2. Create a new branch.

```bash
git checkout -b feature/your-feature
```

3. Commit your changes.

```bash
git commit -m "Add: your feature"
```

4. Push your branch.

```bash
git push origin feature/your-feature
```

5. Open a Pull Request.

## Developer

**Karthikeyan S A**

Artificial Intelligence & Data Science Student | Android Developer | AI Enthusiast

- GitHub: [@KarthikeyanSA369](https://github.com/KarthikeyanSA369)
- Project Repository: [AI-To-Do](https://github.com/KarthikeyanSA369/AI-To-Do)

## License

This project is currently not distributed under a specified open-source license. All rights are reserved by the repository owner unless a license is added.

---

\<p align="center">   \<b>Built with Kotlin, Jetpack Compose & AI.\</b>   \<br/>   \<i>Making everyday productivity smarter.\</i> \</p>
