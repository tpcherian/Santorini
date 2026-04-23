import { useState, useEffect } from 'react';
import './App.css';

const API = 'http://localhost:8080/api/game';

// The four available god cards plus the option for none
const GOD_CARDS = ['NONE', 'DEMETER', 'HEPHAESTUS', 'MINOTAUR', 'PAN'];

// Friendly descriptions shown during card selection
const CARD_DESCRIPTIONS = {
  NONE:        'No special powers.',
  DEMETER:     'May build one additional time, but not on the same space.',
  HEPHAESTUS:  'May build one additional block (not a dome) on the same space.',
  MINOTAUR:    'May move into an opponent\'s space if the opponent can be pushed straight back.',
  PAN:         'Also wins by moving down two or more levels.',
};

function App() {
  // ── Local state ──────────────────────────────────────────────────────────────
  // 'selecting'   = pre-game card selection screen
  // 'playing'     = main game loop
  const [screen, setScreen] = useState('selecting');

  const [p1Card, setP1Card] = useState('NONE');
  const [p2Card, setP2Card] = useState('NONE');

  const [gameState, setGameState] = useState(null);
  const [error, setError]         = useState(null);

  // ── API helpers ──────────────────────────────────────────────────────────────

  const fetchState = async () => {
    try {
      const res  = await fetch(`${API}/state`);
      const data = await res.json();
      setGameState(data);
      setError(null);
    } catch {
      setError('Cannot reach backend. Is the Java server running?');
    }
  };

  /**
   * Sends a POST action and updates game state from the response.
   * @param {string} endpoint - e.g. 'move', 'build_second'
   * @param {object} payload  - JSON body
   */
  const doAction = async (endpoint, payload = {}) => {
    try {
      const res  = await fetch(`${API}/${endpoint}`, {
        method:  'POST',
        headers: { 'Content-Type': 'application/json' },
        body:    JSON.stringify(payload),
      });
      const data = await res.json();
      if (data.error) {
        setError(data.error);
      } else {
        setGameState(data);
        setError(null);
      }
    } catch (e) {
      setError(e.message);
    }
  };

  // Poll the backend every 2 s when the game is active
  useEffect(() => {
    if (screen !== 'playing') return;
    fetchState();
    const id = setInterval(fetchState, 2000);
    return () => clearInterval(id);
  }, [screen]);

  // ── Card selection ────────────────────────────────────────────────────────────

  /**
   * Confirms card choices, sends them to the backend, then starts the game.
   */
  const startGame = async () => {
    // Reset the game first so any previous state is cleared
    await fetch(`${API}/new`, { method: 'POST' });

    if (p1Card !== 'NONE') {
      await fetch(`${API}/set_god_card`, {
        method:  'POST',
        headers: { 'Content-Type': 'application/json' },
        body:    JSON.stringify({ playerId: 'PLAYER1', card: p1Card }),
      });
    }
    if (p2Card !== 'NONE') {
      await fetch(`${API}/set_god_card`, {
        method:  'POST',
        headers: { 'Content-Type': 'application/json' },
        body:    JSON.stringify({ playerId: 'PLAYER2', card: p2Card }),
      });
    }

    setScreen('playing');
  };

  // ── Restart ───────────────────────────────────────────────────────────────────

  const restart = () => {
    setP1Card('NONE');
    setP2Card('NONE');
    setGameState(null);
    setError(null);
    setScreen('selecting');
  };

  // ── Board click handler ───────────────────────────────────────────────────────

  const onCellClick = (r, c) => {
    if (!gameState) return;
    const { phase, currentPlayer, selectedWorkerId } = gameState;

    switch (phase) {
      case 'SETUP': {
        // Count placed workers to decide which worker ID to place next.
        // Placement order: P1→A1, P2→B1, P1→A2, P2→B2 (alternating)
        let placed = 0;
        for (const row of gameState.board)
          for (const cell of row)
            if (cell.workerId) placed++;

        const order = ['A1', 'B1', 'A2', 'B2'];
        const nextId = order[placed];
        if (nextId) doAction('place', { workerId: nextId, row: r, col: c });
        break;
      }
      case 'MUST_SELECT': {
        const cell = gameState.board[r][c];
        if (cell.workerId && cell.workerPlayerId === currentPlayer) {
          doAction('select', { workerId: cell.workerId });
        }
        break;
      }
      case 'MUST_MOVE':
        doAction('move', { row: r, col: c });
        break;

      case 'MUST_BUILD':
        doAction('build', { row: r, col: c });
        break;

      case 'OPTIONAL_ACTION':
        // Second optional build (Demeter / Hephaestus)
        doAction('build_second', { row: r, col: c });
        break;

      default:
        break;
    }
  };

  // ── Status text helpers ───────────────────────────────────────────────────────

  /**
   * Returns the player-facing status message and instruction for the current phase.
   */
  const getStatusInfo = () => {
    if (!gameState) return { heading: 'Loading…', instruction: '' };
    const { phase, currentPlayer } = gameState;

    switch (phase) {
      case 'SETUP': {
        let placed = 0;
        for (const row of gameState.board)
          for (const cell of row)
            if (cell.workerId) placed++;
        const order    = ['A1', 'B1', 'A2', 'B2'];
        const placing  = [0, 2].includes(placed) ? 'PLAYER1' : 'PLAYER2';
        const workerId = order[placed] ?? '—';
        return {
          heading:     `Setup – ${placing}`,
          instruction: `Click an empty square to place worker ${workerId}.`,
        };
      }
      case 'MUST_SELECT':
        return {
          heading:     `${currentPlayer}'s turn`,
          instruction: 'Click one of your workers to select it.',
        };
      case 'MUST_MOVE':
        return {
          heading:     `${currentPlayer}'s turn`,
          instruction: 'Click an adjacent square to move your worker.',
        };
      case 'MUST_BUILD':
        return {
          heading:     `${currentPlayer}'s turn`,
          instruction: 'Click an adjacent square to build.',
        };
      case 'OPTIONAL_ACTION':
        return {
          heading:     `${currentPlayer}'s turn – Optional build`,
          instruction: 'Click a square to build again, or press Skip to end your turn.',
        };
      case 'FINISHED':
        return { heading: `Game over!`, instruction: '' };
      default:
        return { heading: phase, instruction: '' };
    }
  };

  // ── Render: card selection screen ─────────────────────────────────────────────

  if (screen === 'selecting') {
    return (
      <div className="app-container">
        <h1>Santorini</h1>
        <div className="card-selection">
          <h2>Choose God Cards</h2>
          <p className="subtitle">Select a card for each player, or choose <em>None</em> for the standard game.</p>

          <div className="card-pickers">
            {[
              { label: 'Player 1', card: p1Card, setCard: setP1Card },
              { label: 'Player 2', card: p2Card, setCard: setP2Card },
            ].map(({ label, card, setCard }) => (
              <div key={label} className="card-picker">
                <h3>{label}</h3>
                <div className="card-options">
                  {GOD_CARDS.map(name => (
                    <button
                      key={name}
                      className={`card-btn ${card === name ? 'selected' : ''}`}
                      onClick={() => setCard(name)}
                    >
                      {name}
                    </button>
                  ))}
                </div>
                <p className="card-desc">{CARD_DESCRIPTIONS[card]}</p>
              </div>
            ))}
          </div>

          <button className="start-btn" onClick={startGame}>Start Game</button>
        </div>
      </div>
    );
  }

  // ── Render: loading ───────────────────────────────────────────────────────────

  if (!gameState) {
    return <div className="app-container"><p>Connecting to server…</p></div>;
  }

  // ── Render: main game ─────────────────────────────────────────────────────────

  const { heading, instruction } = getStatusInfo();
  const { phase, selectedWorkerId, finished, winner } = gameState;

  return (
    <div className="app-container">
      <h1>Santorini</h1>

      {/* Status panel */}
      {finished ? (
        <div className="status-panel win">
          <h2>🏆 Winner: {winner}!</h2>
          <button onClick={restart}>New Game</button>
        </div>
      ) : (
        <div className="status-panel">
          <h2>{heading}</h2>
          <p className="instruction">{instruction}</p>
          {error && <div className="error">{error}</div>}

          {/* Skip button for optional second build */}
          {phase === 'OPTIONAL_ACTION' && (
            <button className="pass-btn" onClick={() => doAction('pass')}>
              Skip (end turn)
            </button>
          )}
        </div>
      )}

      {/* 5×5 game board */}
      <div className="board">
        {gameState.board.map((rowArr, rowIdx) => (
          <div className="board-row" key={rowIdx}>
            {rowArr.map((cell, colIdx) => {
              const isSelected = cell.workerId && cell.workerId === selectedWorkerId;
              let cls = 'cell';
              if (cell.height > 0)    cls += ` level-${cell.height}`;
              if (cell.hasDome)       cls += ' dome';
              if (isSelected)         cls += ' selected-worker';

              return (
                <div
                  key={`${rowIdx}-${colIdx}`}
                  className={cls}
                  onClick={() => onCellClick(rowIdx, colIdx)}
                >
                  <span className="height-indicator">
                    {cell.height > 0 ? cell.height : ''}
                  </span>
                  {cell.hasDome && <div className="dome-symbol">🔵</div>}
                  {cell.workerId && (
                    <div className={`worker ${cell.workerPlayerId?.toLowerCase()}`}>
                      {cell.workerId}
                    </div>
                  )}
                </div>
              );
            })}
          </div>
        ))}
      </div>

      {/* Controls */}
      <div className="controls">
        <button onClick={restart}>Restart Game</button>
      </div>
    </div>
  );
}

export default App;
