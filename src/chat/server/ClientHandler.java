package chat.server;
import java.net.*;
import java.io.*;

public class ClientHandler extends Thread {
    private final Socket clientSocket;
    private PrintWriter out;
    private final ClientRegistry registry;
    private String username;
    private final Users users;


    //Constructor sets all variables.
    public ClientHandler(Socket clientSocket, ClientRegistry registry, Users users) {
        this.clientSocket = clientSocket;
        this.registry = registry;
        this.users = users;
    }

    
    @Override //Over writes inherited function from Threads super class.
    public void run() {
        try {
            out = new PrintWriter(clientSocket.getOutputStream(), true);                   
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            String inputLine;

            boolean joined = false;

            out.println("Enter a username:");

            while (!joined) { //Repeats login/register until user has logged in (joined)
                if ((inputLine = in.readLine()) != null) {

                    if (inputLine.equals("QUIT")) { //Allows user to aboart using QUIT commend. Disconnects client.
                        return;
                    }

                    //Username input checking
                    String name = inputLine.trim();
                    if (name.isEmpty()) {
                        out.println("Username cannot be empty! Enter username again!");
                        continue;
                    } else if (name.length() > 15) {
                        out.println("Username cannot be longer than 15 characters! Enter username again!");
                        continue;
                    } else if (name.contains(" ")) {
                        out.println("Username cannot contain a space! Enter username again!");
                        continue;
                    }  else if (name.contains(":")) {  
                        out.println("cannot contain ':'. Enter username again!"); //having a ':' in username would break users.txt file format as each field is seperated using ':'
                        continue;
                    }

                    //Asks for password if user with enterd username exists otherwise tells user to register by asking for password
                    if (users.exists(name)) {
                        out.println("Enter password: ");
                        String password = in.readLine();
                        if (password == null) {
                            return;
                        } else if (!users.login(name, password)) {
                            out.println("Incorrect password! Enter username again!");
                            continue;
                        }
                    } else { //Asks for password twice as confirmation and requires it to be 8 characters long
                        out.println("Enter password at least 8 characters long!");
                        String password1 = in.readLine();
                        if (password1 == null) {
                            return;
                        }

                        out.println("Confirm password");
                        String password2 = in.readLine();

                        if (password2 == null) {
                            return;
                        }

                        if (password1.equals(password2)) {
                            String password = password1;
                            if (password.length() < 8) {
                                out.println("Password must be at least 8 characters! Enter a username:");
                                continue;
                            }
                            if (!users.register(name, password)) {
                                out.println("Could not register. Try another username!");
                                continue;
                            }
                            out.println("Registered Successfully!");
                        } else {
                            out.println("Passwords do not match. Enter username again!");
                            continue;
                        }
                    }

                    //Below block only runs if a valid username and password are entered and adds user to registry declaring them logged in!
                    joined = registry.join(name, this);
                    if (!joined) { //However, if joined returns an error, tells user they are already logged in.
                        out.println(name + " already logged in!");
                    } else {
                        username = name;
                        out.println(username + " has joined the chat!");
                    }

                } else {
                    return;
                }
            }

            while ((inputLine = in.readLine()) != null) {

                //Skips empty messages (nothing to process)
                if (inputLine.trim().isEmpty()) {
                    continue;
                }

                //Checks for QUIT command and limits message length to 250 characters
                if (inputLine.equals("QUIT")) {
                    break;
                } else if (inputLine.length() > 250) {
                    out.println("Message limit (250 characters) reached!");
                    continue;
                }

                registry.broadcast(username + ": " + inputLine, this);
            }

        } catch (IOException e) {
            System.out.println("Client disconnected!");
            System.out.println(e.getMessage());
        } finally {
            //Clean up at the end. Removes logged in user from registery when they disconnect. (declares them logged off)
            if (username != null) {
                registry.remove(username, this);
            }

            //Trys to close client socket and catches any errors
            try {
                clientSocket.close(); 
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }

    public synchronized void send(String message) { //Synchronized only one thread writes to this client a time. So messeges sent at same time dont get mixed up
        out.println(message);
    } 

}
