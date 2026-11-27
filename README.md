# Mars Explorer

Android application for exploring raw Mars photographs published by NASA. Choose a mission and a day, browse the results, and open a photo to inspect its metadata.


<p align="center">
  <img src="https://github.com/user-attachments/assets/0031b3c0-ca41-4a04-b84d-811f83e8874e" alt="Screen 1" width="260" height="540" />
  &nbsp;&nbsp;
  <img src="https://github.com/user-attachments/assets/c0a279ab-866f-4b6e-ad3b-5a81a7458296" alt="Screen 2" width="260" height="540" />
  &nbsp;&nbsp;
  <img src="https://github.com/user-attachments/assets/b172ca7b-2603-4ecc-9b41-95a098b59ab3" alt="Screen 3" width="260" height="540" />
</p>


## Features

- Search by mission: **Curiosity** or **InSight**.
- Search by Martian sol or Earth date in `YYYY-MM-DD` format.
- Sol range validation: **0 to 5058** for Curiosity and **0 to 1436** for InSight, inclusive.
- Paginated gallery of 25 photos per page, with **Previous** and **Next** controls.
- Camera filter scoped to the currently displayed page.
- Detailed photo view featuring zoom, capture metadata, description, image credit, and a direct link to the original file.
- Loading, empty result, and error state handling with retry support.

InSight is a Mars lander. The sol limits listed above correspond to the bounds configured in the application.

## Tech Stack

- Kotlin and Jetpack Compose with Material 3
- MVVM architecture, ViewModel, Coroutines, Flow, and StateFlow
- Navigation Compose
- Retrofit and Gson for network requests and JSON parsing
- Coil for image loading
- JUnit for unit testing

## Setup & Installation

### Prerequisites

- Android Studio with Android SDK **API 37**
- JDK **17**
- An Android device or emulator running **API 29 or higher**
- An active Internet connection to load photographs

### Getting Started

1. Clone the repository:

   ```bash
   git clone [https://github.com/johannvig/NASA-Mars-Rover-Explorer.git](https://github.com/johannvig/NASA-Mars-Rover-Explorer.git)
