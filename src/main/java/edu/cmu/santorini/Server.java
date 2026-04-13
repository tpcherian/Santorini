package edu.cmu.santorini;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fi.iki.elonen.NanoHTTPD;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class Server extends NanoHTTPD {
    private Game game;
    private final Gson gson;

    public Server() throws IOException {
        super(8080);
        this.game = new Game();
        this.gson = new Gson();
        start(NanoHTTPD.SOCKET_READ_TIMEOUT, false);
        System.out.println("\nRunning! Point your browsers to http://localhost:8080/ \n");
    }

    @Override
    public Response serve(IHTTPSession session) {
        String uri = session.getUri();
        Method method = session.getMethod();

        // Handle CORS preflight
        if (Method.OPTIONS.equals(method)) {
            return setCorsHeaders(newFixedLengthResponse(Response.Status.OK, MIME_PLAINTEXT, ""));
        }

        try {
            if ("/api/game/state".equals(uri)) {
                return serveGameState();
            } else if ("/api/game/new".equals(uri) && Method.POST.equals(method)) {
                this.game = new Game();
                return serveGameState();
            } else if (Method.POST.equals(method)) {
                return handlePostCommands(session, uri);
            }
            return setCorsHeaders(newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "Not Found"));
        } catch (Exception e) {
            e.printStackTrace();
            return setCorsHeaders(
                    newFixedLengthResponse(Response.Status.INTERNAL_ERROR, MIME_PLAINTEXT, e.getMessage()));
        }
    }

    private Response handlePostCommands(IHTTPSession session, String uri) throws Exception {
        Map<String, String> body = new HashMap<>();
        session.parseBody(body);
        String postData = body.get("postData");
        JsonObject json = postData != null && !postData.isEmpty() ? JsonParser.parseString(postData).getAsJsonObject()
                : new JsonObject();

        try {
            if ("/api/game/place".equals(uri)) {
                String workerId = json.get("workerId").getAsString();
                int row = json.get("row").getAsInt();
                int col = json.get("col").getAsInt();
                game.placeWorker(workerId, row, col);
            } else if ("/api/game/select".equals(uri)) {
                String workerId = json.get("workerId").getAsString();
                game.selectWorker(workerId);
            } else if ("/api/game/move".equals(uri)) {
                int row = json.get("row").getAsInt();
                int col = json.get("col").getAsInt();
                game.move(row, col);
            } else if ("/api/game/build".equals(uri)) {
                int row = json.get("row").getAsInt();
                int col = json.get("col").getAsInt();
                game.build(row, col);
            } else {
                return setCorsHeaders(
                        newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "API endpoint not found."));
            }
        } catch (Exception e) {
            System.err.println("Error processing game action: " + e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return setCorsHeaders(newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json",
                    gson.toJson(errorResponse)));
        }
        return serveGameState();
    }

    private Response serveGameState() {
        Map<String, Object> state = new HashMap<>();
        state.put("finished", game.isFinished());
        if (game.getWinner() != null) {
            state.put("winner", game.getWinner().getId());
        }
        state.put("currentPlayer", game.getCurrentPlayer() != null ? game.getCurrentPlayer().getId() : null);

        // Extracting workers of players
        Map<String, Object> p1 = new HashMap<>();
        p1.put("id", "PLAYER1"); // from constructor
        state.put("player1", p1);

        Map<String, Object> p2 = new HashMap<>();
        p2.put("id", "PLAYER2"); // from constructor
        state.put("player2", p2);

        // Serialize the board
        Board board = game.getBoard();
        java.util.List<java.util.List<Map<String, Object>>> boardState = new java.util.ArrayList<>();
        for (int r = 0; r < Board.SIZE; r++) {
            java.util.List<Map<String, Object>> rowList = new java.util.ArrayList<>();
            for (int c = 0; c < Board.SIZE; c++) {
                Cell cell = board.getCell(r, c);
                Map<String, Object> cellData = new HashMap<>();
                cellData.put("row", r);
                cellData.put("col", c);
                cellData.put("height", cell.getHeight());
                cellData.put("hasDome", cell.hasDome());
                Worker occupant = cell.getOccupant();
                if (occupant != null) {
                    cellData.put("workerId", occupant.getId());
                    cellData.put("workerPlayerId", occupant.getOwner().getId());
                } else {
                    cellData.put("workerId", null);
                }
                rowList.add(cellData);
            }
            boardState.add(rowList);
        }
        state.put("board", boardState);

        // Current UI Phase info might be useful (SETUP, MUST_SELECT, MUST_MOVE,
        // MUST_BUILD, FINISHED)
        // Since enum is private in Game, we can infer it via a trick or reflection,
        // but let's check `Game.java` again. Phase is private enum. We can't access
        // `phase`.
        // We'll have to use reflection here to expose phase, or modify Game.java to
        // make getter.
        String phaseStr = "UNKNOWN";
        try {
            java.lang.reflect.Field phaseField = Game.class.getDeclaredField("phase");
            phaseField.setAccessible(true);
            Object phaseObj = phaseField.get(game);
            phaseStr = phaseObj.toString();
        } catch (Exception e) {
        }
        state.put("phase", phaseStr);

        try {
            java.lang.reflect.Field selWorkerField = Game.class.getDeclaredField("selectedWorker");
            selWorkerField.setAccessible(true);
            Worker sel = (Worker) selWorkerField.get(game);
            if (sel != null)
                state.put("selectedWorkerId", sel.getId());
        } catch (Exception e) {
        }

        String json = gson.toJson(state);
        return setCorsHeaders(newFixedLengthResponse(Response.Status.OK, "application/json", json));
    }

    private Response setCorsHeaders(Response response) {
        response.addHeader("Access-Control-Allow-Origin", "*");
        response.addHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.addHeader("Access-Control-Allow-Headers", "Content-Type");
        return response;
    }
}
