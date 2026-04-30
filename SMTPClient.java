

import java.io.*;
import java.util.Base64;
import java.nio.file.Files;
import java.nio.file.Paths;
import javax.net.ssl.*;

public class SMTPClient {

    private SSLSocket socket;
    private BufferedReader in;
    private BufferedWriter out;

    public SMTPClient(String server, int port) throws Exception {
        socket = (SSLSocket) SSLSocketFactory.getDefault().createSocket(server, port);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

        readResponse(); // 220 greeting
    }

    private void sendCommand(String cmd) throws Exception {
        System.out.println("C: " + cmd);
        out.write(cmd + "\r\n");
        out.flush();
    }

    private String readResponse() throws Exception {
        String line = in.readLine();
        System.out.println("S: " + line);
        
        // Read continuation lines (lines ending with -)
        while (line != null && line.length() > 3 && line.charAt(3) == '-') {
            line = in.readLine();
            System.out.println("S: " + line);
        }
        
        return line;
    }

    private String getFileName(String filePath) {
        return new File(filePath).getName();
    }

    public void sendEmail(String from, String password, String to, String cc, String bcc, String attachmentPath) throws Exception {

        // RFC 5321 Section 4.1.1 — EHLO
        sendCommand("EHLO client.example.com");
        readResponse();

        // RFC 4954 — SMTP Authentication
        sendCommand("AUTH LOGIN");
        readResponse();

        sendCommand(Base64.getEncoder().encodeToString(from.getBytes()));
        readResponse();

        sendCommand(Base64.getEncoder().encodeToString(password.getBytes()));
        readResponse();

        // RFC 5321 Section 3.3 — MAIL FROM
        sendCommand("MAIL FROM:<" + from + ">");
        readResponse();

        // RFC 5321 Section 3.3 — RCPT TO
        sendCommand("RCPT TO:<" + to + ">");
        readResponse();

        // Add CC recipients
        if (cc != null && !cc.isEmpty()) {
            String[] ccArray = cc.split(",");
            for (String ccAddress : ccArray) {
                sendCommand("RCPT TO:<" + ccAddress.trim() + ">");
                readResponse();
            }
        }

        // Add BCC recipients
        if (bcc != null && !bcc.isEmpty()) {
            String[] bccArray = bcc.split(",");
            for (String bccAddress : bccArray) {
                sendCommand("RCPT TO:<" + bccAddress.trim() + ">");
                readResponse();
            }
        }

        // RFC 5321 Section 4.1.1.4 — DATA
        sendCommand("DATA");
        readResponse();

        // RFC 5322 — Email headers with MIME support for attachments
        String boundary = "boundary_" + System.currentTimeMillis();
        sendCommand("From: " + from);
        sendCommand("To: " + to);
        if (cc != null && !cc.isEmpty()) {
            sendCommand("Cc: " + cc);
        }
        if (bcc != null && !bcc.isEmpty()) {
            sendCommand("Bcc: " + bcc);
        }
        sendCommand("Subject: SMTP Protocol Test");
        sendCommand("MIME-Version: 1.0");
        
        if (attachmentPath != null && !attachmentPath.isEmpty()) {
            sendCommand("Content-Type: multipart/mixed; boundary=\"" + boundary + "\"");
        } else {
            sendCommand("Content-Type: text/plain; charset=UTF-8");
        }
        
        sendCommand("");

        // Email body
        if (attachmentPath != null && !attachmentPath.isEmpty()) {
            sendCommand("--" + boundary);
            sendCommand("Content-Type: text/plain; charset=UTF-8");
            sendCommand("");
        }
        
        sendCommand("Hello, this email was sent using a raw SMTP client.");

        // Add file attachment
        if (attachmentPath != null && !attachmentPath.isEmpty()) {
            sendCommand("");
            sendCommand("--" + boundary);
            String fileName = getFileName(attachmentPath);
            sendCommand("Content-Type: application/octet-stream; name=\"" + fileName + "\"");
            sendCommand("Content-Transfer-Encoding: base64");
            sendCommand("Content-Disposition: attachment; filename=\"" + fileName + "\"");
            sendCommand("");
            
            // Read file and encode to base64
            try {
                byte[] fileContent = Files.readAllBytes(Paths.get(attachmentPath));
                String encodedFile = Base64.getEncoder().encodeToString(fileContent);
                
                // Split encoded content into 76-character lines (RFC 2045 standard)
                int index = 0;
                while (index < encodedFile.length()) {
                    int endIndex = Math.min(index + 76, encodedFile.length());
                    sendCommand(encodedFile.substring(index, endIndex));
                    index = endIndex;
                }
            } catch (IOException e) {
                System.err.println("Error reading file: " + e.getMessage());
            }
            
            sendCommand("");
            sendCommand("--" + boundary + "--");
        }

        // RFC 5321 Section 4.5.2 — End of message
        sendCommand(".");
        readResponse();

        // Close connection
        sendCommand("QUIT");
        readResponse();

        socket.close();
        System.out.println("\nEmail sent successfully!");
    }

    public static void main(String[] args) throws Exception {

        String smtpServer = "smtp.gmail.com";
        int port = 465;

        String from = "fayedhasan1000@gmail.com";
        String password = "xkti tgje ygyr qotb";
        String to = "fayedhasan10000@gmail.com";
        String cc = "cc@example.com";
        String bcc = "bcc@example.com";
        String attachmentPath = ""; // Set file path here (e.g., "document.pdf" or "C:\\path\\to\\file.txt")

        SMTPClient client = new SMTPClient(smtpServer, port);
        client.sendEmail(from, password, to, cc, bcc, attachmentPath);
    }
}

