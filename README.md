# Santorini Milestone 6a

## Starting a Game

To start the game, you need to launch both the Java backend server and the React frontend.

1. **Start the Backend Server**:
   Open a terminal in the root of the project (`s26-santorini-tcherian23`) and run:
   ```bash
   mvn clean compile exec:java -Dexec.mainClass="edu.cmu.santorini.App"
   ```
   This compiles the project and starts the NanoHTTPD server on `http://localhost:8080`. Leave this running.

2. **Start the Frontend UI**:
   Open a second terminal, navigate into the `frontend` directory, and start the Vite development server:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   This will start the React UI on `http://localhost:5173`. Open this URL in your web browser.

## How to Play

The user interface simplifies the interaction into simple point-and-click operations matching Santorini rules.

1. **Setup Phase**: 
   Player 1 begins by clicking 2 empty spaces to place their workers, followed by Player 2 placing their 2 workers.
2. **Select Worker Phase**:
   During your turn, click on the worker you want to move.
3. **Move Phase**:
   Click an adjacent cell that represents a valid move. The worker will move to that location.
4. **Build Phase**:
   Click an adjacent cell to build a block (or dome on level 3).

The turn indicator and the phase guide will tell you exactly what step is required!
