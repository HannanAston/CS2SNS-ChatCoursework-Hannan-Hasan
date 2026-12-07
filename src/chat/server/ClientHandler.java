package chat.server;
import java.net.*;
import java.io.*;

public class ClientHandler extends Thread {
    private final Socket ClientSocket;
    private PrintWriter out;
    private final ClientRegistry registry;
    private String username;
    private Users users;

    public ClientHandler(Socket ClientSocket, ClientRegistry registry, Users users) {
        this.ClientSocket = ClientSocket;
        this.registry = registry;
        this.users = users;
    }

    @Override 
    public void run() {
        try {
            out = new PrintWriter(ClientSocket.getOutputStream(), true);                   
            BufferedReader in = new BufferedReader(new InputStreamReader(ClientSocket.getInputStream()));
            String inputLine;

            boolean response = false;

            out.println("Enter a username:");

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
                    }  else if (TempHolder.contains(":")) {  
                        out.println("cannot contain ':'. Enter username again!");
                        continue;
                    }

                    if (users.exists(TempHolder)) {
                        out.println("Enter password: ");
                        String password = in.readLine();
                        if (password == null) {
                            return;
                        } else if (!users.login(TempHolder, password)) {
                            out.println("Incorrect password! Enter username again!");
                            continue;
                        }
                    } else {
                        out.println("Enter password at least 8 characters long!");
                        String password1 = in.readLine();
                        out.println("Confirm password");
                        String password2 = in.readLine();

                        if (password1.equals(password2)) {
                            String password = password1;
                            if (password.length() < 8) {
                                out.println("Password must be at least 8 characters! Enter a username:");
                                continue;
                            }
                            if (!users.register(TempHolder, password)) {
                                out.println("Could not register. Try another username!");
                                continue;
                            }
                            out.println("Registerd Successfully!");
                        } else {
                            out.println("Passwords do not match. Enter username again!");
                            continue;
                        }
                    }

                    response = registry.join(TempHolder, this);
                    if (response == false) {
                        out.println(TempHolder + " already logged in!");
                    } else {
                        username = TempHolder;
                        out.println(username + " has joined the chat!");
                    }


                    // Commented out old authentication
                    /*response = registry.join(TempHolder, this);
                    if (response == false) {
                        out.println(TempHolder +  " is already taken, please try again!");
                    } else {
                        username = TempHolder;
                        out.println("Username accepted! You have joined the chat");
                    } */

                } else {
                    return;
                }
            }

            while ((inputLine = in.readLine()) != null) {

                if (inputLine.trim().isEmpty()) {
                    continue;
                }

                if (inputLine.equals("QUIT")) {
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
