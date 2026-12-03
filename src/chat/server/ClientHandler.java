package chat.server;
import java.net.*;
import java.io.*;

public class ClientHandler extends Thread {
    private final Socket ClientSocket;
    private PrintWriter out;
    private final ClientRegistry registry;
    private String username;

    public ClientHandler(Socket ClientSocket, ClientRegistry registry) {
        this.ClientSocket = ClientSocket;
        this.registry = registry;
    }

    @Override 
    public void run() {
        try {
            out = new PrintWriter(ClientSocket.getOutputStream(), true);                   
            BufferedReader in = new BufferedReader(new InputStreamReader(ClientSocket.getInputStream()));
            out.println("Welcome to the chat, please enter a username: ");
            String inputLine;

            boolean response = false;
            while (response == false) {
                if ((inputLine = in.readLine()) != null) {

                    if (inputLine.equals("QUIT")) {
                        return;
                    }

                    String TempHolder = inputLine.trim();
                    if (TempHolder.isEmpty()) {
                        out.println("Username cannot be empty! try again!");
                        continue;
                    } else if (TempHolder.length() > 15) {
                        out.println("Username cannot be longer than 15 characters! try again!");
                        continue;
                    } else if (TempHolder.contains(" ")) {
                        out.println("Username cannot contain a space! Please try again!");
                        continue;
                    }

                    response = registry.join(TempHolder, this);
                    if (response == false) {
                        out.println(TempHolder +  " is already taken, please try again!");
                    } else {
                        username = TempHolder;
                        out.println("Username accepted!");
                        out.println("Welcome " + username + "! :). To leave type: 'QUIT'");
                    }
                } else {
                    return;
                }
            }

            while ((inputLine = in.readLine()) != null) {

                if (inputLine.trim().isEmpty()) {
                    continue;
                }

                if (inputLine.equals("QUIT")) {
                	out.println(username + " has left the chat.");
                    break;
                } else if (inputLine.length() > 250) {
                    out.println("Message limit (250 characters) reached!");
                    continue;
                }

                registry.broadcast(username + ": " + inputLine, this);
            }

        } catch (Exception e) {
            System.out.println("Exception caught when trying to send or receive");
            System.out.println(e.getMessage());
        } finally {
            if (username != null) {
                registry.remove(username, this);
            }

            try {
                ClientSocket.close();
            } catch (Exception e) {
                System.out.println(e);
            }
        }
    }

    public synchronized void send(String message) { //Synchronized waits for 1 message to be sent out each
        out.println(message);
    }

}
