# Game Arcade 🎮

Welcome to **Game Arcade**, a comprehensive Android application featuring a collection of classic logic puzzles and strategic games, integrated with a domain-specific AI chat assistant. This project was developed as part of the Mobile Application Development course (CSE2505 & CSE2506).

## 🚀 Features

The arcade currently hosts 6 engaging games:

### 1. N-Queens Puzzle 👑
A famous chess-based logic problem where you must place N queens on an N×N board so that no two queens attack each other.
- **Logic:** Uses backtracking principles.

### 2. Tower of Hanoi 🏛️
A mathematical puzzle where you move a stack of disks from one peg to another following strict movement rules.
- **Customization:** Select between 3 to 7 disks.

### 3. Rat in a Maze 🐀
A path-finding puzzle where you guide a rat through a grid-based maze.
- **Solver:** Includes an "Auto-Solve" feature to visualize the correct path.

### 4. Sudoku 🔢
The classic 9×9 number-placement puzzle with an intuitive touch interface.

### 5. Taxi Tycoon 🚕
A strategy and management simulation—drive, pick up passengers, and manage fuel.

### 6. Mastermind 🎨
A classic code-breaking logic game where you guess the secret 4-color code.

---

## 🤖 AI Chat Assistant (Game Arcade Assistant)
The app features a built-in **Specialized AI Assistant** powered by the **Groq API** (Llama 3.1 8B Instant model).

### Features & Guardrails:
- **Game Expertise:** It provides rules, logic explanations, and winning strategies for all 6 games in the arcade.
- **Strict Domain Limitation:** The assistant is programmed to **only** answer questions related to this application.
- **In-Scope:** Rules for Sudoku, how to solve N-Queens, Taxi Tycoon tips, etc.
- **Out-of-Scope:** It will politely decline questions about general knowledge, coding, weather, or unrelated topics.

---

## 🛠️ Tech Stack
- **Language:** Java
- **UI Framework:** Android XML with Material Design 3
- **Networking:** OkHttp (for AI API integration via Groq)
- **Architecture:** Activity-based with Custom Views for game logic rendering.

---

## 📦 Installation & Setup

1. **Clone the repository:**
   ```bash
   git clone https://github.com/your-username/game-arcade.git
   ```
2. **Configure API Key (Security):**
   - Create a file named `secrets.properties` in the root directory.
   - Add your Groq API key to it:
     ```properties
     GROQ_API_KEY="your_api_key_here"
     ```
   - *Note: This file is ignored by Git to keep your key safe.*

3. **Open in Android Studio:**
   - File > Open > Select the `gamearcade` folder.
4. **Build Project:**
   - Wait for Gradle sync to complete. (Requires API 34+).
5. **Run:**
   - Connect an Android device or use an Emulator.

---

## 📂 Project Structure
```text
com.example.gamearcade
├── mastermid/       # Mastermind Game Logic
├── nqueens/         # N-Queens Logic
├── ratinmaze/       # Rat in a Maze Logic & View
├── sudoku/          # Sudoku Game Logic
├── taxitycoon/      # Taxi Tycoon Simulation
├── toh/             # Tower of Hanoi Logic
├── MainActivity     # Main Hub / Game Selector
├── ChatManager.java # AI Logic & API Integration
└── ChatDialogFragment # AI UI Interface
```

---
*Developed by Siddharth - 5th SEM Mini Project*
