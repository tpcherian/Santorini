# Santorini frontend

The React interface for the [Santorini game](../README.md). It provides God Card selection, a 5×5 board, turn instructions, and game actions through the Java backend's JSON API.

Start the Java backend from the repository root first:

```bash
mvn compile exec:java -Dexec.mainClass="edu.cmu.santorini.App"
```

Then, from this `frontend/` folder:

```bash
npm ci
npm run dev
```

The default development URL is **http://localhost:5173**. The API address is defined in `src/App.jsx` and currently points to **http://localhost:8080/api/game**.

```bash
npm run lint
npm run build
```

The build writes generated files to `dist/`, which is excluded from Git.
