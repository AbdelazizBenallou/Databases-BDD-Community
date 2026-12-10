package com.insfp.network;

import com.insfp.controller.ResponseFormatter;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ClientHandler implements Runnable {

    private static final Logger LOGGER = Logger.getLogger(ClientHandler.class.getName());
    private static final int MAX_REQUEST_LENGTH = 8192;

    private final Socket socket;
    private final RequestDispatcher dispatcher;

    public ClientHandler(Socket socket, RequestDispatcher dispatcher) {
        this.socket = socket;
        this.dispatcher = dispatcher;
    }

    @Override
    public void run() {
        String remote = String.valueOf(socket.getRemoteSocketAddress());

        try (Socket client = socket;
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter writer = new BufferedWriter(
                     new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8))) {

            String request;
            while ((request = reader.readLine()) != null) {
                String response = process(request);
                writer.write(response);
                writer.newLine();
                writer.flush();
            }
        } catch (SocketException e) {
            LOGGER.info("Client disconnected: " + remote);
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Connection error with client " + remote, e);
        } finally {
            LOGGER.info("Client handler finished: " + remote);
        }
    }

    private String process(String request) {
        if (request.length() > MAX_REQUEST_LENGTH) {
            return ResponseFormatter.error(
                    "REQUEST_TOO_LONG",
                    "Request exceeds " + MAX_REQUEST_LENGTH + " characters");
        }

        try {
            return dispatcher.dispatch(request);
        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE, "Unexpected error while handling request", e);
            return ResponseFormatter.error(
                    "INTERNAL_ERROR", "Unexpected server error");
        }
    }
}
