# IAM Reading

A simple app for tracking the books you're reading, want to read and have finished. Built with Kotlin Multiplatform and Compose for Android and iOS.

## Screenshots

| Home | Home with a book | Add a book |
|:---:|:---:|:---:|
| <img src="imgScreens/home-empty.png" width="220" alt="Home screen with an empty library"> | <img src="imgScreens/home-with-book.png" width="220" alt="Home screen showing a book in the reading history"> | <img src="imgScreens/add-book.png" width="220" alt="Form for adding a new book"> |

| Book details | Log in | Profile |
|:---:|:---:|:---:|
| <img src="imgScreens/book-details.png" width="220" alt="Book details with a Start Reading button"> | <img src="imgScreens/profile-login.png" width="220" alt="Profile screen with the login form"> | <img src="imgScreens/profile-signed-in.png" width="220" alt="Profile screen when signed in"> |

## Features

- Sort books into Currently Reading, Want to Read and Finished
- Add, edit and delete books
- Save notes and track the page you're on
- See your reading activity at a glance
- Create an account and log in
- Cloud sync (Almost done). Currently Books and notes are stored on your device.

## Built with

Kotlin Multiplatform, Compose Multiplatform, Room, Ktor and Koin.

## Run it

You need JDK 17 and the Android SDK, plus Xcode for iOS.

**Android:** open the project in Android Studio and run `composeApp`, or install it on a connected device:

```sh
./gradlew :composeApp:installDebug
```

**iOS:** open `iosApp/iosApp.xcodeproj` in Xcode and run the `iosApp` scheme.
