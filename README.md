# Santorini

A two-player implementation of the Santorini board game with a Java rules engine, a React interface, and four optional God Cards. Players place workers on a 5×5 board, move between spaces, and build towers while trying to reach level three.

Created by **Thomas Cherian** as a Carnegie Mellon **17-214 Software Construction** course project. The repository preserves the original development history, including the progression from the game model to the browser interface and God Card extension.

## Features

- Point-and-click worker placement, selection, movement, and building.
- Tower levels, domes, turn progression, and level-three win detection.
- Optional God Cards selected independently for each player.
- An explicit game phase model that prevents actions from running out of order.
- A JSON API connecting the Java backend to the React interface.
- Backend unit tests for game rules and God Card behavior.

| God Card | Additional behavior |
| --- | --- |
| Demeter | Build a second time on a different space. |
| Hephaestus | Add a second block on the same space, without placing a dome. |
| Minotaur | Move into an opponent's space when that worker can be pushed straight backward. |
| Pan | Also win by moving down two or more levels. |

Choose **None** to play without a God Card.

## Design

The Java model separates the board, cells, towers, players, and workers from the HTTP server and browser interface. The `GodCard` interface uses the **Strategy pattern** to provide hooks for movement validation, extra win conditions, and optional second builds.

`Game.Phase` represents the progression through setup, worker selection, movement, building, optional actions, and completion. `Server` translates JSON requests into calls to the game model; the React frontend renders the returned state.

## Technology

| Part | Tools |
| --- | --- |
| Backend | Java, Maven, NanoHTTPD |
| JSON | Gson |
| Frontend | React 19, Vite 8, JavaScript, CSS |
| Checks | JUnit, ESLint, Vite production build |

## Run locally

Install a **JDK 11 or newer**, **Maven**, and **Node.js 22.12 or newer** with npm. The project was checked using Java 21 and Node.js 25.

```bash
git clone https://github.com/tpcherian/Santorini.git
cd Santorini
mvn compile exec:java -Dexec.mainClass="edu.cmu.santorini.App"
```

Leave the backend running at **http://localhost:8080**. In a second terminal, from the same project folder:

```bash
cd frontend
npm ci
npm run dev
```

Open **http://localhost:5173**, or the URL printed by Vite if that port is already occupied. The frontend currently connects to a backend at `http://localhost:8080`.

### How to play

1. Select a God Card, or None, for each player and click **Start Game**.
2. Place the workers in the order prompted by the UI: **A1, B1, A2, B2**.
3. Select one of the current player's workers.
4. Move to a valid adjacent space, then build on a valid adjacent space.
5. If your God Card offers a second build, take it or choose **Skip**.
6. Reach level three, or trigger Pan's additional win condition, to win.

## Checks

From the repository root:

```bash
mvn test
```

From `frontend/`:

```bash
npm run lint
npm run build
```

The portfolio preparation passed **26 backend tests**, the frontend lint check, and the frontend production build.

## Project structure

| Path | Contents |
| --- | --- |
| `src/main/java/edu/cmu/santorini/` | Domain model, rules, God Cards, and HTTP server |
| `src/test/java/edu/cmu/santorini/` | Game and God Card tests |
| `frontend/src/` | React interface and styles |
| `docs/design/` | Original design diagrams, contracts, and justification PDFs |
| [docs/GITHUB_WORKFLOW.md](docs/GITHUB_WORKFLOW.md) | Beginner guide to publishing and updating personal projects |

## Current scope

This version runs one shared match in server memory. It has no saved games, accounts, or matchmaking; starting a new game or restarting the backend clears the match. Win detection covers level-three movement and Pan's special condition. Automatically declaring a loss when a player has no legal move remains future work.

## Background

The project began in a [CMU 17-214 GitHub Classroom repository](https://github.com/CMU-17-214-Students/s26-santorini-tcherian23). The course scaffolding and original commits are retained, and the design submissions are organized under `docs/design/`.

This repository is a student implementation of the board game, prepared here as a software project portfolio entry.
