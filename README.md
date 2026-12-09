# LangUp

## Introduction

In the modern world, knowing English is becoming an increasingly important skill, opening up numerous opportunities in various areas of life. With the growing popularity of learning English, there is a need for effective and accessible teaching methods. One such method is using video content, such as movies and TV shows, which not only entertains but also serves as an excellent tool for immersion in the language environment.

**LangUp** is a mobile application designed to help users learn English through watching movies and TV shows. The app offers interactive exercises for memorizing words and phrases extracted from subtitles, making the learning process both engaging and enjoyable.

**LangUp** is aimed at:
- People who want to learn English in their free time.
- Movie and TV show enthusiasts.
- Mobile users seeking convenient and effective ways to learn a language.

## Key Features

- **Interactive Exercises**: Users can create sentences from provided words.
- **Level and Life System**: Motivation for users and increased interest in learning.
- **Personal Account and Settings**: Manage account details, change passwords, set nicknames, enable dark mode, and adjust other parameters.

## Technologies Used

- **Gson**: For extracting data from subtitles.
- **Cloud Firestore and Firebase Realtime Database**: For storing and managing user data.
- **Java and Android Studio**: For creating a user-friendly and intuitive interface.

## Libraries Used

- **SharedPreferences**: Mechanism for storing simple data in key-value pairs.
- **Firebase Authentication (FirebaseAuth)**: User authentication through various methods.
- **Gson**: Serialization and deserialization of Java objects to and from JSON format.
- **Intent (android.content.Intent)**: Launching Android components and exchanging data between them.
- **androidx.core.content.ContextCompat**: Access to application resources and functions.
- **TypeToken (com.google.gson.reflect.TypeToken)**: Handling complex data types in JSON format.
- **ArrayList (java.util.ArrayList)**: Storing and managing collections of objects.

## Input and Output Data

### Input Data

The mobile application uses the following input data:
- **JSON with Content from TV Shows**: JSON format data containing information about TV show titles, episode numbers, episode titles, and dialogue text in both original and translated languages, used for level functionality and learning.
- **Authorization**: Login and password for accessing personal accounts and application features.
- **Sentences in Levels and Flags in Settings**: Collected sentences and flags for setting language proficiency levels and other application settings.

### Output Data

The output data of the mobile application includes:
- **Content in Levels**: Content relevant to the user’s language proficiency level.
- **Dynamic Buttons**: Buttons for selecting specific actions, such as choosing a movie or episode.
- **Profile Data Output**: Display of user information, language proficiency level, and other settings in the personal account.
- **Error Messages**: Informative messages for users in case of errors or malfunctions in the application.

## UI redesign, animations and reminders

### Design
- **Calm, minimal palette** — deep teal primary (`#2F7D6D`), warm off-white background (`#F6F5F1`), soft sand accent for streaks; muted green/coral/amber for answer feedback. All colours live in `res/values/colors.xml`.
- **Consistent components** — one set of button, card, chip, input and toolbar styles (`res/values/styles.xml`), Inter typography, rounded 16–20 dp corners, no heavy shadows.
- **New icon set** — line icons (`ic_nav_*`, `ic_book`, `ic_quiz`, …) and a new adaptive launcher icon (speech bubble with an "up" arrow).

### Clearer UX
- **Onboarding** explains the app in 3 steps (pick a scene → watch → practise) with one primary action.
- **Home** greets the user, shows the learning streak, a dismissible "How LangUp works" hint, language chips with names (not just flags), scene count, a labelled *Filters* button and a labelled bottom navigation (Home / Profile / Settings).
- **Scene screen** shows the banner, CEFR level (A1–C2), a numbered "how to study this scene" block with a *Watch video* button, and the four exercises as cards with icon, description and item count.
- **Exercises** have a progress bar, "N of M answered" counter, clear correct/wrong option states and an animated result screen.

### Animations
- Shared screen transitions (slide + fade) for every activity.
- Staggered entrance animations, grid/list item animations, press-scale feedback on cards and buttons.
- Answer feedback: pulse on correct, shake on wrong / invalid input; animated result ring and counters.
- Helpers: `presentation/util/Anim.java`, `res/anim/*`, `res/animator/press_scale.xml`.

### Inactivity reminders (push notifications)
- `data/local/ActivityTracker` stores the last visit and a daily streak.
- `notifications/ReminderWorker` (WorkManager, every ~3 h) shows a reminder if the user has not opened the app for 22 h+, at most once per 20 h and never at night (22:00–09:00).
- Messages adapt to the situation: streak at risk 🔥, long absence, or a friendly nudge. Tapping opens the app.
- Can be turned off in *Settings → Daily reminders*; *Send a test reminder* shows one immediately. Android 13+ asks for the notification permission on the home screen.

### Demo video

`docs/LangUp_demo.mp4` (1920×1080, about 3.5 minutes) walks through every scenario: onboarding and sign-up, the home screen with language chips and filters, a scene with vocabulary, questions, grammar and transcript, the profile, settings with a test reminder notification, and logging out and back in. It was recorded on an Android emulator; idle waiting time is shortened.

## Program Components

The application consists of the following activities and classes:
- **WelcomeActivity**: The first screen users see when launching the app, offering options for login or registration. Uses the `AuthManager` class to check the user's login status and redirect them to the appropriate screens.
- **LoginActivity**: The login screen where users enter their credentials. Uses Firebase Authentication to verify credentials and the `AuthManager` class to manage login status.
- **SigninActivity**: The registration screen where users can create a new account by entering the necessary details. Uses Firebase Authentication to create new accounts and the `AuthManager` class to manage login status.
- **StartupActivity**: Determines if the user is authorized. Uses the `AuthManager` class to check if the user has logged in previously and redirects them to either the main app screen or the welcome screen.
- **MainActivity**: The main screen of the app with a list of available TV show episodes. Allows users to select and view episodes.
- **SettingsActivity**: The settings screen where users can adjust sound effects, vibration, and other parameters. Uses the `AuthManager` class to manage login status.
- **UserProfileActivity**: The user profile screen where personal details can be viewed and edited. Uses the `AuthManager` class to manage login status and provides the option to log out.
- **AuthManager**: Manages user authentication in the app. It maintains information about whether the user is logged in and provides methods for managing this state.

<img width="318" height="709" alt="изображение" src="https://github.com/user-attachments/assets/d1412881-be5e-4dd4-97a0-b5f839b4ee4d" />
<img width="318" height="709" alt="изображение" src="https://github.com/user-attachments/assets/c4998a8f-f399-48e9-99ef-2d4ff0efcb3a" />
<img width="318" height="709" alt="изображение" src="https://github.com/user-attachments/assets/5549703d-c9bf-45e5-a5dc-3d338e894f5b" />
<img width="318" height="709" alt="изображение" src="https://github.com/user-attachments/assets/6b12cc94-f511-4890-baa6-7ea9d9c1b975" />
<img width="318" height="709" alt="изображение" src="https://github.com/user-attachments/assets/69390bdf-22a1-4bf4-b381-a27a5f815e35" />
<img width="318" height="709" alt="изображение" src="https://github.com/user-attachments/assets/b0c2a88e-ea41-492a-9231-baf3d217f42d" />





