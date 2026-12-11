<div align="center">

# 🃏 UNO — Data Structures Project

**A complete UNO game in Java & JavaFX, built on hand-made data structures only.**

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-GUI-4285F4?style=for-the-badge)
![Architecture](https://img.shields.io/badge/Architecture-MVC-E4002B?style=for-the-badge)
![Collections](https://img.shields.io/badge/Java_Collections-0%25-00A651?style=for-the-badge)
![Gemini](https://img.shields.io/badge/AI-Gemini_Bot-FFC20E?style=for-the-badge)

University of Isfahan · Faculty of Computer Engineering · Data Structures · Fall 1405 (2026)
Instructor: **Dr. Afsaneh Fatemi**

</div>

---

## 📖 About

This project is a fully playable implementation of the card game **UNO**, created for the Data Structures course. The goal was not only to build a game, but to apply core data structures in the places where their operations genuinely fit the problem: turn order, hands, drawing, discarding, penalties and rankings.

> **The golden rule:** every core data structure and algorithm is written **from scratch** using only `Node` and raw arrays. `ArrayList`, `LinkedList`, `Stack`, `Queue`, `Arrays.sort` and the rest of `java.util` collections are **not used**.

The game follows a strict **MVC** architecture: the model and controller know nothing about how the game is displayed, so the JavaFX view could be swapped for another one without touching the game logic.

---

## ✨ Features

| | Feature | Description |
|---|---|---|
| 🎮 | **Classic UNO** | Full 108-card deck, 7 cards per player, scoring, and win condition by score or number of rounds |
| 🖥️ | **JavaFX GUI** | Graphical table showing your hand, top card, active color, turn, direction and opponents' card counts |
| 🤖 | **Gemini AI bot** | Bots can be driven by Google Gemini through an API key, with the game validating every answer |
| 🛟 | **Rule-based fallback** | If the API fails or returns an invalid move, the game switches to the built-in bot automatically |
| ↩️ | **Undo / Redo** | Revert or replay each play with the full game state restored |
| 🎰 | **Draw machine** | When hit by +2 / +4, try your luck with a weighted random machine instead of drawing the full penalty |
| 🧪 | **Cheat cards** | Debug commands to inject cards, change the top card, empty the deck or win the round instantly |
| 📜 | **Game log** | Every move and event is recorded in a readable log |
| 🪄 | **Labubu mode** | Adds the *Wild Swap Hands* card |
| 💀 | **No Mercy mode** | Brutal rules: stacking penalties, player elimination, 0-7 hand swapping and more |
| 🏆 | **Accounts & leaderboard** | Registered users, total score, wins, games played, ranked with a recursive sort |

---

## 🧱 Data Structures Map

Each structure is used where its operations match the problem.

| Game part | Structure | Why it fits | Key operations |
|---|---|---|---|
| Player hand | `SinglyLinkedList<Card>` | Cards are added at the end and removed from any index | `addLast` O(1) · `removeAt` O(k) |
| Round score history | `SinglyLinkedList<Integer>` | Append-only list of scores per round | `addLast` O(1) |
| Turn order | `DoublyCircularLinkedList<Player>` | Players sit around a table; direction can flip | `next` O(1) · `reverse` O(1) |
| Draw deck | `CustomQueue<Card>` | First card in is first card drawn | `enqueue` O(1) · `dequeue` O(1) |
| Discard pile | `CustomStack<Card>` | Only the top card matters | `push` O(1) · `peek` O(1) |
| Penalty chain | `CustomStack<Integer>` | Accumulate +2 / +4 and drain at the end | `push` O(1) · recursive sum O(m) |
| Accounts & leaderboard | `DynamicArray<Account>` | Growing list with random access, then sorted | `get` O(1) · sort O(U log U) |

### Recursion (no `for` / `while`)

Three algorithms are implemented purely recursively:

1. **Penalty draining:** pop and sum the penalty stack until it is empty.
2. **Hand scoring:** walk the hand's linked list node by node and add up card values.
3. **Leaderboard sorting:** divide and conquer (Merge Sort / Quick Sort) over the account array.

The hand is also sorted with a recursive **Merge Sort** in O(k log k).

### Other algorithms

- **Fisher–Yates shuffle** for building and rebuilding the deck.
- **Automatic deck rebuild:** when the deck runs out, the discard pile (except the top card) is reshuffled into a new draw queue.
- **Weighted random selection** using prefix sums for the draw machine.

---

## 🏗️ Architecture

```
┌────────────┐      ┌──────────────┐      ┌─────────────┐
│    View    │ ───► │  Controller  │ ───► │    Model    │
│  (JavaFX)  │      │ (game logic) │      │   (data)    │
└────────────┘      └──────────────┘      └─────────────┘
```

| Layer | Responsibility |
|---|---|
| **Model** | Cards, players, accounts, rounds and the hand-made data structures. Holds data only, no game decisions. |
| **Controller** | Game engine: turn cycle, move validation, penalties, scoring, bots, undo/redo, game modes. |
| **View** | JavaFX screens. Displays the state and collects input; never applies rules or changes a hand. |

Dependencies only point one way: View → Controller → Model.

### Turn cycle

```
Receive move → Validate → Apply card effect → Check end of round → Advance turn
```

The cycle is identical for human players, rule-based bots and the Gemini bot; only the way the decision is made differs.

---

## 🃏 Game Rules (Summary)

- **Deck:** 108 cards: numbers 0–9, Skip, Reverse, Draw Two (+2), Wild, Wild Draw Four (+4).
- **Goal:** be the first to empty your hand.
- **Playable card:** matches the active color, the number, or the action type of the top card. Wild cards can be played on anything; Wild Draw Four only when you hold no card of the active color (except during a penalty chain).
- **Stacking:** +2 and +4 add to a pending penalty that passes to the next player, who can stack another draw card or draw the whole penalty.
- **Two players:** Reverse acts like Skip.
- **Scoring:** number cards = face value · Skip / Reverse / +2 = 20 · Wild / +4 = 50.
- **Game end:** first to reach the target score (500 in classic), or after a fixed number of rounds.

### 🪄 Labubu mode
Classic rules plus **Wild Swap Hands**: swap your hand with any player and choose the new color. Because a hand is a linked list with `head`, `tail` and `size`, the swap is an O(1) exchange of those three values.

### 💀 No Mercy mode
Harsher rules built on the same structures: stacked penalties that only a card of equal or higher value can answer, elimination of players holding too many cards (O(1) node removal from the circular list), and the 0-7 rule for passing and swapping hands.

### 🎰 Draw machine
When a penalty hits you, you may use the machine instead of drawing it all:

| Card | Possible outcomes |
|---|---|
| +2 | 0 · 1 · 2 · 4 cards |
| +4 | 0 · 2 · 4 · 6 cards |

Outcomes are picked with a weighted random selection built from cumulative (prefix) sums.

---

## 🤖 Bots

| Bot | How it plays |
|---|---|
| **Rule-based bot** | Under a penalty it stacks the first +2/+4 it finds, otherwise draws. Normally it prefers colored valid cards, then Wild, then Wild Draw Four. If nothing is playable it draws, and plays the drawn card if possible. For Wild cards it picks the color it holds most of. |
| **Gemini bot** | Sends the game state and the list of legal moves to the Gemini API as a structured prompt. The answer is **never executed directly**: the engine validates it first, and falls back to the rule-based bot on any error or invalid reply. |

### Setting up the Gemini API key

<!-- TODO: replace with the exact way your project reads the key -->

1. Create a key in [Google AI Studio](https://aistudio.google.com/).
2. Provide it to the game as described in the run section below.

> ⚠️ Never commit your API key to the repository.

---

## 🧪 Cheat Commands

Available at the game table for testing special scenarios. Using a cheat does not advance the turn.

| Command | Effect |
|---|---|
| `cheat_give -t <type> -c <color> [-v <0-9>]` | Add any card to the current player's hand |
| `cheat_top -t <type> -c <color> [-v <0-9>]` | Replace the top card of the discard pile and set the active color |
| `cheat_empty_deck` | Leave only one card in the deck to test the automatic rebuild |
| `cheat_win_round` | Leave the current player with one card and end the round immediately |

---

## 📁 Project Structure

<!-- TODO: adjust names to match your actual packages and classes -->

```
src/
├── model/
│   ├── Card, Account, Player ...
│   └── structures/
│       ├── SinglyLinkedList
│       ├── DoublyCircularLinkedList
│       ├── CustomStack
│       ├── CustomQueue
│       └── DynamicArray
├── controller/
│   ├── Game, Round, TurnManager
│   ├── Deck, RuleManager, ScoreManager
│   └── bots, undo/redo, game modes
└── view/
    └── JavaFX screens and components
```

---

## 🚀 Getting Started

### Requirements

- JDK **21** or newer <!-- TODO: confirm your version -->
- JavaFX SDK matching your JDK
- Gemini API key (optional, only for the AI bot)

### Run

```bash
git clone https://github.com/aliiislm/UNO.git
cd UNO
```

<!-- TODO: add your real build/run command, e.g. Maven, Gradle or javac with --module-path -->

---

## 🧠 What I Learned

- Choosing a data structure by its **operation pattern**, not just by what it stores.
- Keeping game logic fully independent from the interface with MVC.
- Writing recursive algorithms over linked lists, stacks and arrays.
- Designing undo/redo so the whole game state is restored exactly.
- Safely integrating an LLM: treat its output as untrusted and always validate it.

---

## 👤 Author

**Ali Salimi**
University of Isfahan · Computer Engineering
GitHub: [@aliiislm](https://github.com/aliiislm) · Repository: [aliiislm/UNO](https://github.com/aliiislm/UNO)

---

<div align="center">

*Made with ♥ and a lot of linked lists.*

</div>
