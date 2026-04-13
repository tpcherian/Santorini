import { useState, useEffect } from 'react';
import './App.css';

const API_BASE = 'http://localhost:8080/api/game';

function App() {
  const [gameState, setGameState] = useState(null);
  const [error, setError] = useState(null);

  const fetchState = async () => {
    try {
        const res = await fetch(`${API_BASE}/state`);
        const data = await res.json();
        setGameState(data);
        setError(null);
    } catch (e) {
        setError('Failed to connect to backend.');
    }
  };

  useEffect(() => {
    fetchState();
    // Poll state every 2 seconds for multiplayer pseudo-sync
    const id = setInterval(fetchState, 2000);
    return () => clearInterval(id);
  }, []);

  const handleAction = async (endpoint, payload) => {
    try {
        const res = await fetch(`${API_BASE}/${endpoint}`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload || {})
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

  const onCellClick = (r, c) => {
      if (!gameState) return;
      const { phase, currentPlayer, selectedWorkerId } = gameState;

      if (phase === 'SETUP') {
          // Players alternate placing workers: A1, B1, A2, B2
          let placedCount = 0;
          for(let ro=0; ro<5; ro++){
              for(let co=0; co<5; co++){
                  if(gameState.board[ro][co].workerId) placedCount++;
              }
          }
          // Alternating order: 0=A1 (P1), 1=B1 (P2), 2=A2 (P1), 3=B2 (P2)
          const placementOrder = ['A1', 'B1', 'A2', 'B2'];
          const whoIsPlacingNow = placedCount < 2 ? 'PLAYER1 places' : 'PLAYER2 places';
          const workerToPlace = placementOrder[placedCount];
          if (workerToPlace) {
              handleAction('place', { workerId: workerToPlace, row: r, col: c });
          }
      } else if (phase === 'MUST_SELECT') {
          const cell = gameState.board[r][c];
          if (cell.workerId && cell.workerPlayerId === currentPlayer) {
              handleAction('select', { workerId: cell.workerId });
          }
      } else if (phase === 'MUST_MOVE') {
          handleAction('move', { row: r, col: c });
      } else if (phase === 'MUST_BUILD') {
          handleAction('build', { row: r, col: c });
      }
  };

  const startNewGame = () => handleAction('new');

  if (!gameState) return <div>Loading...</div>;

  return (
    <div className="app-container">
      <h1>Santorini</h1>
      
      {gameState.finished ? (
          <div className="status-panel win">
              <h2>Winner: {gameState.winner} 🎉</h2>
              <button onClick={startNewGame}>Play Again</button>
          </div>
      ) : (
          <div className="status-panel">
              {gameState.phase === 'SETUP' ? (() => {
                  let placedCount = 0;
                  for(let ro=0; ro<5; ro++) for(let co=0; co<5; co++) if(gameState.board[ro][co].workerId) placedCount++;
                  const placementOrder = ['A1','B1','A2','B2'];
                  const placingPlayer = [0,2].includes(placedCount) ? 'PLAYER1' : 'PLAYER2';
                  const nextWorker = placementOrder[placedCount];
                  return <>
                      <h2>Setup: {placingPlayer}'s turn</h2>
                      <h3>Click an empty square to place worker {nextWorker}</h3>
                  </>;
              })() : <>
                  <h2>Current Turn: {gameState.currentPlayer}</h2>
                  <h3>Phase: {gameState.phase.replace(/_/g, ' ')}</h3>
              </>}
              {error && <div className="error">{error}</div>}
              {gameState.phase === 'MUST_BUILD' && (
                  <p>Click an adjacent square to build.</p>
              )}
              {gameState.phase === 'MUST_SELECT' && (
                  <p>Click one of your workers to select it.</p>
              )}
              {gameState.phase === 'MUST_MOVE' && (
                  <p>Click an adjacent square to move your selected worker.</p>
              )}
          </div>
      )}

      <div className="board">
        {gameState.board.map((rowArr, rowIndex) => (
          <div className="board-row" key={rowIndex}>
            {rowArr.map((cell, colIndex) => {
                let cellClass = "cell";
                if (cell.height === 1) cellClass += " level-1";
                if (cell.height === 2) cellClass += " level-2";
                if (cell.height === 3) cellClass += " level-3";
                if (cell.hasDome) cellClass += " dome";
                
                return (
                    <div 
                        className={cellClass} 
                        key={`${rowIndex}-${colIndex}`}
                        onClick={() => onCellClick(rowIndex, colIndex)}
                    >
                        <span className="height-indicator">{cell.height > 0 ? cell.height : ''}</span>
                        {cell.hasDome && <div className="dome-symbol">🔵</div>}
                        {cell.workerId && (
                            <div className={`worker ${cell.workerPlayerId.toLowerCase()}`}>
                                {cell.workerId}
                            </div>
                        )}
                    </div>
                );
            })}
          </div>
        ))}
      </div>

      <div className="controls">
          <button onClick={startNewGame}>Restart Game</button>
      </div>
    </div>
  );
}

export default App;
