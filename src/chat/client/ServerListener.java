package chat.client;
import java.net.*;
import java.io.*;

public class ServerListener extends Thread {
    private Socket clientSocket;

    public ServerListener(Socket clientSocket) {   
      this.clientSocket = clientSocket;
    }


    //Overwrites threads super class run function
    @Override 
    public void run() {
        try (
            final BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        ) {
            String incomingMessage;
            while ((incomingMessage = in.readLine()) != null) {
                System.out.println(incomingMessage);
            }

            System.out.println("Disconnected!");
            System.exit(0);
   
        } catch (Exception e) {
            System.err.println(e);
            System.exit(1);
        }  
    }

}
