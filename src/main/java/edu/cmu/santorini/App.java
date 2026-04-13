package edu.cmu.santorini;

import java.io.IOException;

public class App {
    public static void main(String[] args) {
        try {
            new Server();
            System.out.println("Santorini server initialized. Press Ctrl+C to stop.");
        } catch (IOException e) {
            System.err.println("Couldn't start server:\n" + e);
        }
    }
}