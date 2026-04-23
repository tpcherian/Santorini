package edu.cmu.santorini;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fi.iki.elonen.NanoHTTPD;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * HTTP server that exposes the Santorini game over a JSON REST API.
 *
 * All game state reads are done through public Game methods (no reflection).
 * This class is intentionally thin: it only handles HTTP plumbing and delegates
 * all game logic to the Game / GodCard layer.
 *
 * Endpoints (all under /api/game/):
 *   GET  state        — returns the full serialized game state
 *   POST new          — resets the game
 *   POST set_god_card — assigns a god card to a player before the game starts
 *   POST place        — places a worker during setup
 *   POST select       — selects a worker for the current turn
 *   POST move         — moves the selected worker
 *   POST build        — performs the first build of the turn
 *   POST build_second — performs the optional second build (Demeter / Hephaestus)
 *   POST pass         — skips the optional second build and ends the turn
 */
public class Server extends NanoHTTPD {

    private Game game;
    private final Gson gson;

    public Server() throws IOException {
        super(8080);
        this.game = new Game();
        this.gson = new Gson();
        start(NanoHTTPD.SOCKET_READ_TIMEOUT, false);
        System.out.println("\nSantorini server running at http://localhost:8080/\n");
        System.out.println("Press Ctrl+C to stop.\n");
    }

    // ── HTTP dispatch ──────────────────────────────────────────────────────────

    @Override
    public Response serve(IHTTPSession session) {
        String uri = session.getUri();
        Method method = session.getMethod();

        // CORS preflight — required so the browser's React app can call us
        if (Method.OPTIONS.equals(method)) {
            return withCors(newFixedLengthResponse(Response.Status.OK, MIME_PLAINTEXT, ""));
        }

        try {
            if ("/api/game/state".equals(uri) && Method.GET.equals(method)) {
                return serveGameState();
            }
            if ("/api/game/new".equals(uri) && Method.POST.equals(method)) {
                this.game = new Game();
                return serveGameState();
            }
            if (Method.POST.equals(method)) {
                return handlePost(session, uri);
            }
            return withCors(newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "Not Found"));
        } catch (Exception e) {
            e.printStackTrace();
            return withCors(newFixedLengthResponse(
                    Response.Status.INTERNAL_ERROR, MIME_PLAINTEXT, e.getMessage()));
        }
    }

    // ── POST command handler ───────────────────────────────────────────────────

    private Response handlePost(IHTTPSession session, String uri) throws Exception {
        JsonObject json = parseBody(session);

        try {
            switch (uri) {
                case "/api/game/set_god_card": {
                    String playerId = json.get("playerId").getAsString();
                    String cardName = json.get("card").getAsString();
                    game.setGodCard(playerId, resolveGodCard(cardName));
                    break;
                }
                case "/api/game/place": {
                    String workerId = json.get("workerId").getAsString();
                    int row = json.get("row").getAsInt();
                    int col = json.get("col").getAsInt();
                    game.placeWorker(workerId, row, col);
                    break;
                }
                case "/api/game/select": {
                    String workerId = json.get("workerId").getAsString();
                    game.selectWorker(workerId);
                    break;
                }
                case "/api/game/move": {
                    int row = json.get("row").getAsInt();
                    int col = json.get("col").getAsInt();
                    game.move(row, col);
                    break;
                }
                case "/api/game/build": {
                    int row = json.get("row").getAsInt();
                    int col = json.get("col").getAsInt();
                    game.build(row, col);
                    break;
                }
                case "/api/game/build_second": {
                    int row = json.get("row").getAsInt();
                    int col = json.get("col").getAsInt();
                    game.buildSecond(row, col);
                    break;
                }
                case "/api/game/pass": {
                    game.pass();
                    break;
                }
                default:
                    return withCors(newFixedLengthResponse(
                            Response.Status.NOT_FOUND, MIME_PLAINTEXT, "Unknown API endpoint: " + uri));
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            // Game logic errors (e.g. invalid move) — return 400 with an error message
            System.err.println("Game action error [" + uri + "]: " + e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return withCors(newFixedLengthResponse(
                    Response.Status.BAD_REQUEST, "application/json", gson.toJson(error)));
        }

        return serveGameState();
    }

    // ── Game state serialisation ───────────────────────────────────────────────

    private Response serveGameState() {
        Map<String, Object> state = new HashMap<>();

        state.put("phase", game.getPhase().name());
        state.put("finished", game.isFinished());

        Player currentPlayer = game.getCurrentPlayer();
        state.put("currentPlayer", currentPlayer != null ? currentPlayer.getId() : null);

        if (game.getWinner() != null) {
            state.put("winner", game.getWinner().getId());
        }

        Worker selected = game.getSelectedWorker();
        if (selected != null) {
            state.put("selectedWorkerId", selected.getId());
        }

        // Include the first-build cell for the frontend to show second-build hints
        Cell firstBuild = game.getFirstBuildCell();
        if (firstBuild != null) {
            Map<String, Integer> fbc = new HashMap<>();
            fbc.put("row", firstBuild.getRow());
            fbc.put("col", firstBuild.getCol());
            state.put("firstBuildCell", fbc);
        }

        // Board
        state.put("board", serialiseBoard());

        return withCors(newFixedLengthResponse(Response.Status.OK, "application/json", gson.toJson(state)));
    }

    /**
     * Converts the 5×5 board into a nested list of cell-info maps.
     */
    private List<List<Map<String, Object>>> serialiseBoard() {
        Board board = game.getBoard();
        List<List<Map<String, Object>>> rows = new ArrayList<>();
        for (int r = 0; r < Board.SIZE; r++) {
            List<Map<String, Object>> row = new ArrayList<>();
            for (int c = 0; c < Board.SIZE; c++) {
                Cell cell = board.getCell(r, c);
                Map<String, Object> cellData = new HashMap<>();
                cellData.put("row", r);
                cellData.put("col", c);
                cellData.put("height", cell.getHeight());
                cellData.put("hasDome", cell.hasDome());
                Worker occupant = cell.getOccupant();
                cellData.put("workerId", occupant != null ? occupant.getId() : null);
                cellData.put("workerPlayerId", occupant != null ? occupant.getOwner().getId() : null);
                row.add(cellData);
            }
            rows.add(row);
        }
        return rows;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Maps a god card name string (sent by the frontend) to the appropriate
     * GodCard implementation. Returns null for "NONE" or unrecognised cards.
     */
    private GodCard resolveGodCard(String name) {
        if (name == null) return null;
        switch (name.toUpperCase()) {
            case "DEMETER":    return new DemeterCard();
            case "HEPHAESTUS": return new HephaestusCard();
            case "MINOTAUR":   return new MinotaurCard();
            case "PAN":        return new PanCard();
            case "NONE":       return null;
            default:
                throw new IllegalArgumentException("Unknown god card: " + name);
        }
    }

    /** Reads and parses the JSON request body. Returns an empty object if none. */
    private JsonObject parseBody(IHTTPSession session) throws Exception {
        Map<String, String> body = new HashMap<>();
        session.parseBody(body);
        String postData = body.get("postData");
        return (postData != null && !postData.isEmpty())
                ? JsonParser.parseString(postData).getAsJsonObject()
                : new JsonObject();
    }

    /** Adds CORS headers to a response so the React frontend can call the server. */
    private Response withCors(Response response) {
        response.addHeader("Access-Control-Allow-Origin", "*");
        response.addHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        response.addHeader("Access-Control-Allow-Headers", "Content-Type");
        return response;
    }
}
