package com.insfp.network;

import com.insfp.config.ServerConfig;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TCPServer {

    private static final Logger LOGGER = Logger.getLogger(TCPServer.class.getName());

    private final String host;
    private final int port;
    private final int threads;
    private final RequestDispatcher dispatcher;
    private final ExecutorService executor;
    private final AtomicBoolean stopped = new AtomicBoolean(false);

    private volatile ServerSocket serverSocket;

    public TCPServer() {
        this(ServerConfig.getHost(), ServerConfig.getPort(), ServerConfig.getThreads());
    }

    public TCPServer(String host, int port, int threads) {
        this.host = host;
        this.port = port;
        this.threads = threads;
        this.dispatcher = new RequestDispatcher();
        this.executor = Executors.newFixedThreadPool(threads);
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket();
        serverSocket.setReuseAddress(true);

        try {
            serverSocket.bind(new InetSocketAddress(InetAddress.getByName(host), port));
        } catch (IOException e) {
            stop();
            throw e;
        }

        LOGGER.info("INSFP TCP server listening on " + host + ":" + port
                + " with " + threads + " worker threads");

        try {
            while (!serverSocket.isClosed()) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    LOGGER.info("Client connected: " + clientSocket.getRemoteSocketAddress());
                    executor.execute(new ClientHandler(clientSocket, dispatcher));
                } catch (SocketException e) {
                    if (serverSocket.isClosed()) {
                        break;
                    }
                    throw e;
                }
            }
        } finally {
            stop();
        }
    }

    public void stop() {
        if (!stopped.compareAndSet(false, true)) {
            return;
        }

        ServerSocket current = serverSocket;
        if (current != null && !current.isClosed()) {
            try {
                current.close();
            } catch (IOException e) {
                LOGGER.log(Level.WARNING, "Error while closing server socket", e);
            }
        }

        if (!executor.isShutdown()) {
            executor.shutdownNow();
        }

        LOGGER.info("INSFP TCP server stopped");
    }
}
