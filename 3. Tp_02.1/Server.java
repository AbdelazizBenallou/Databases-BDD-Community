import java.io.*;
import java.net.*;

public class Serveur {

    private static final int PORT = 5000;

    public static void main(String[] args) {

        ServerSocket server = null;
        Socket socket = null;
        BufferedReader in = null;
        PrintWriter out = null;

        try {
            server = new ServerSocket(PORT);

            System.out.println("Server started on port " + PORT);
            System.out.println("Waiting for client...");

            socket = server.accept();

            System.out.println("Client connected: "
                    + socket.getInetAddress().getHostAddress());

            in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            out = new PrintWriter(socket.getOutputStream(), true);

            double a = Double.parseDouble(in.readLine());
            String operator = in.readLine();
            double b = Double.parseDouble(in.readLine());

            double result;

            switch (operator) {

                case "+":
                    result = a + b;
                    break;

                case "-":
                    result = a - b;
                    break;

                case "*":
                    result = a * b;
                    break;

                case "/":
                    if (b == 0) {
                        out.println("ERROR: Division by zero");
                        return;
                    }
                    result = a / b;
                    break;

                default:
                    out.println("ERROR: Invalid operator");
                    return;
            }

            out.println(result);

            System.out.println("Calculation: "
                    + a + " " + operator + " " + b);

            System.out.println("Result: " + result);

        } catch (IOException | NumberFormatException e) {

            System.out.println("Server Error: " + e.getMessage());

        } finally {

            try {
                if (in != null) in.close();
                if (out != null) out.close();
                if (socket != null) socket.close();
                if (server != null) server.close();

            } catch (IOException e) {
                System.out.println("Closing Error: " + e.getMessage());
            }

            System.out.println("Server closed.");
        }
    }
}
