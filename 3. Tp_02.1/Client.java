import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {

    private static final String HOST = "localhost";
    private static final int PORT = 5000;

    public static void main(String[] args) {

        Socket socket = null;
        BufferedReader in = null;
        PrintWriter out = null;
        Scanner sc = null;

        try {
            socket = new Socket(HOST, PORT);

            System.out.println("Connected to server!");

            in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            out = new PrintWriter(socket.getOutputStream(), true);

            sc = new Scanner(System.in);

            System.out.print("Enter first number: ");
            double a = sc.nextDouble();

            System.out.print("Enter operator (+ - * /): ");
            String operator = sc.next();

            System.out.print("Enter second number: ");
            double b = sc.nextDouble();

            out.println(a);
            out.println(operator);
            out.println(b);

            String response = in.readLine();

            System.out.println("Server response: " + response);

        } catch (IOException | NumberFormatException e) {

            System.out.println("Client Error: " + e.getMessage());

        } finally {

            try {
                if (in != null) in.close();
                if (out != null) out.close();
                if (socket != null) socket.close();
                if (sc != null) sc.close();

            } catch (IOException e) {
                System.out.println("Closing Error: " + e.getMessage());
            }

            System.out.println("Client closed.");
        }
    }
}
