# Minesweeper (Java Swing) 💣🚩

An aesthetic, modern Java Minesweeper with themes, smooth UX, and first-click safety. 

<img width="611" height="525" alt="Screenshot 2025-09-25 at 2 44 14 PM" src="https://github.com/user-attachments/assets/7b987828-df08-414f-9c92-d95bcc4239ff" />

<img width="611" height="90" alt="Screenshot 2025-09-25 at 2 44 39 PM" src="https://github.com/user-attachments/assets/849e959f-f655-4383-9668-2951d168c149" />

<img width="609" height="625" alt="Screenshot 2025-09-25 at 2 45 20 PM" src="https://github.com/user-attachments/assets/239436c4-832f-4323-b145-c0d2df9fb10a" />


---

## ✨ Features

- 🧩 **Three difficulty presets**
  - **Beginner** — 9×9, 10 bombs
  - **Intermediate** — 16×16, 40 bombs
  - **Expert** — 30×16, 99 bombs
- 🧁 **Themes** (switch anytime in the dropdown)
  - **Mint** — soft greens with pink accents 💚
  - **Cotton Candy** — pinks with gentle whites 💗
- 🛡️ **First-click safe** (your first reveal never hits a bomb)
- 🏷️ **Status bar** shows: total bombs, placed flags, and how many bombs are left to flag
- 🖱️ **Friendly controls** (right-click to flag + Mac trackpad support)
- 🧱 Crisp borders, readable number colors, and emoji tiles (💣 🚩)
- 📦 **Zero external libraries** — pure Java (Swing/AWT)

---

## 🎮 How to Play

1. **Pick a difficulty** and a **theme** from the top bar.
2. **Left-click** a cell to reveal it.
   - Empty regions flood open.
   - Numbers show how many bombs touch that cell.
3. **Right-click** (or the flag gesture below) to place/remove a 🚩.
4. Reveal all safe cells **without hitting a 💣** to win. 🏁

> The first reveal is guaranteed safe—no unlucky instant losses.

---

## 🖱️ Controls & Shortcuts

- **Reveal:** Left-click
- **Flag / Unflag:**
  - **Windows/Linux:** Right-click, **or** `Alt` + Left-click, **or** `Ctrl` + Left-click
  - **macOS:** Right-click, **or** `⌘` (Command) + Left-click, **or** `Ctrl` + Left-click  
    *(Tip: On Mac trackpads, two-finger click = right-click.)*
- **New game:** Click **New Game** (resets with current difficulty/theme)

---

## 🧠 Game Rules Refresher

- Numbers (1–8) show how many bombs are adjacent (8-neighbors).
- 🚩 flags are just markers for you; they don’t affect logic.
- Win when all **non-bomb** cells are revealed.  
  *(The game auto-flags bombs on win to celebrate 🎉)*



