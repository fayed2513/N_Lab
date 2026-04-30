import java.io.*;
import java.net.*;

public class Client {
    public static void main(String[] args) {
        String serverAddress = "localhost"; // Change to server's IP if on a different PC
        int    port          = 5000;

        System.out.println("Connecting to server at " + serverAddress + ":" + port);

        try (Socket socket = new Socket(serverAddress, port)) {
            System.out.println("Connected to server.\n");

            PrintWriter    out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // Predefined messages to send
            String[] requests = {"Hi", "Date", "Time", "IP"};

            for (String request : requests) {
                System.out.println("Client  -> " + request);
                out.println(request);

                String response = in.readLine();
                System.out.println("Server  -> " + response);
                System.out.println();
            }

            // Gracefully terminate the connection
            System.out.println("Client  -> bye");
            out.println("bye");
            String farewell = in.readLine();
            System.out.println("Server  -> " + farewell);

        } catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
        }
    }
}

