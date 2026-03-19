package edu.cmu.santorini;

public class App {
    public static void main(String[] args) {
        Game game = new Game();
        System.out.println("Santorini game initialized.");
        System.out.println("Current player: " + game.getCurrentPlayer().getId());
    }
}