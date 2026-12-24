
# AI To-Do

### An Intelligent & Minimal Task Management Application

**Organize Your Tasks. Simplify Your Day. Stay Productive.**

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Google Gemini](https://img.shields.io/badge/AI-Google%20Gemini-8E75B2?style=for-the-badge&logo=googlegemini&logoColor=white)

---

## Overview

**AI To-Do** is an Android-based task management application designed to make everyday task organization simple, efficient, and accessible.

Built using Kotlin and Jetpack Compose, the application combines a modern user interface with local data management and Google Gemini AI integration.

The project explores the possibilities of bringing artificial intelligence into everyday productivity applications.

## Key Features

- Clean and intuitive user interface.
- Local data persistence using Room Database.
- Google Gemini API integration.
- Modern Android UI with Jetpack Compose.
- Asynchronous operations using Kotlin Coroutines.
- Local preference management with DataStore.

## Technology Stack

| Technology | Purpose |
|---|---|
| Kotlin | Programming Language |
| Jetpack Compose | UI Development |
| Material 3 | UI Components |
| Room Database | Local Data Storage |
| DataStore | Preference Management |
| Kotlin Coroutines | Asynchronous Operations |
| Google Gemini API | AI Integration |
| Gradle Kotlin DSL | Build System |
| Android Studio | Development Environment |

## Project Structure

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

### Prerequisites

- Android Studio
- Android SDK
- Kotlin
- Git
- Google Gemini API Key

### 1. Clone the Repository

```bash
git clone https://github.com/KarthikeyanSA369/AI-To-Do.git
```

### 2. Navigate to the Project

```bash
cd AI-To-Do
```

### 3. Open the Project

1. Open Android Studio.
2. Select Open Project.
3. Choose the cloned repository.
4. Allow Gradle synchronization to complete.

### 4. Configure API Key

If your local project uses the `.env` configuration, create the required environment file using `.env.example` as a reference.

```env
GEMINI_API_KEY=YOUR_GEMINI_API_KEY
```

Get your API key from:

https://aistudio.google.com/apikey

**Security:** Never upload private API keys or credentials to a public repository.

### 5. Run the Application

Connect an Android device or launch an emulator.

Click the Run button in Android Studio.

Alternatively, build the application using:

**Windows:**

```bash
gradlew.bat assembleDebug
```

**Linux / macOS:**

```bash
./gradlew assembleDebug
```

## AI Integration

The project includes Google Gemini API configuration for AI integration.

The AI capabilities depend on the implemented functionality and valid API configuration.

## Database Management

Room Database provides a structured local persistence layer built on SQLite.

DataStore is used for local application preference management.

## Future Enhancements

- [ ] AI-powered task assistance
- [ ] Smart task prioritization
- [ ] Intelligent task recommendations
- [ ] Task reminders and notifications
- [ ] Productivity analytics
- [ ] Advanced task categorization
- [ ] Calendar integration
- [ ] Enhanced personalization

## Contributing

Contributions and suggestions are welcome.

1. Fork the repository.
2. Create a feature branch.

```bash
git checkout -b feature/new-feature
```

3. Commit your changes.

```bash
git commit -m "Add: new feature"
```

4. Push your branch.

```bash
git push origin feature/new-feature
```

5. Submit a Pull Request.

## Developer

**Karthikeyan S A**

Artificial Intelligence & Data Science Student | Developer | AI Enthusiast

- GitHub: [@KarthikeyanSA369](https://github.com/KarthikeyanSA369)
- Repository: [AI-To-Do](https://github.com/KarthikeyanSA369/AI-To-Do)

## License

No open-source license has currently been specified.

---

**Built with Kotlin, Jetpack Compose & AI.**

*Making everyday productivity smarter.*
