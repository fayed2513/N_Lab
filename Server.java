import java.io.*;
import java.net.*;
import java.time.*;
import java.time.format.*;

public class Server {
    public static void main(String[] args) {
        int port = 5000;

        System.out.println("Server is starting...");

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server is listening on port " + port);

            // Accept one client connection
            Socket socket = serverSocket.accept();
            System.out.println("Client connected: " + socket.getInetAddress());

            BufferedReader in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter    out = new PrintWriter(socket.getOutputStream(), true);

            String message;
            while ((message = in.readLine()) != null) {
                System.out.println("Received from client: " + message);
                message = message.trim();

                if (message.equalsIgnoreCase("Hi")) {
                    out.println("Hello");

                } else if (message.equalsIgnoreCase("Date")) {
                    String date = LocalDate.now()
                                          .format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
                    out.println("Server's Current Date: " + date);

                } else if (message.equalsIgnoreCase("Time")) {
                    String time = LocalTime.now()
                                          .format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                    out.println("Server's Current Time: " + time);

                } else if (message.equalsIgnoreCase("IP")) {
                    String ip = InetAddress.getLocalHost().getHostAddress();
                    out.println("Server's IP Address: " + ip);

                } else if (message.equalsIgnoreCase("bye")) {
                    System.out.println("Client requested termination. Closing connection.");
                    out.println("Connection closed. Goodbye!");
                    break;

                } else {
                    out.println("Unknown request: " + message);
                }
            }

            socket.close();
            System.out.println("Connection terminated.");

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }
}
