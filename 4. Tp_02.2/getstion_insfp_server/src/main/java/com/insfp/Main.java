package com.insfp;

import com.insfp.network.TCPServer;

import java.io.IOException;

public class Main {

    public static void main(String[] args) {
        TCPServer server = new TCPServer();

        Runtime.getRuntime().addShutdownHook(
                new Thread(server::stop, "insfp-server-shutdown"));

        try {
            server.start();
        } catch (IOException e) {
            System.err.println("Failed to start TCP server: " + e.getMessage());
            server.stop();
            System.exit(1);
        }
    }
}
