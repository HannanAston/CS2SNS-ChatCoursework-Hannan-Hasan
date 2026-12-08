package chat.client;
import java.net.*;
import java.io.*;

public class ServerListener extends Thread {
    private Socket ClientSocket;

    public ServerListener(Socket ClientSocket) {   
      this.ClientSocket = ClientSocket;
    }


    //Overwrites threads super class run function
    @Override 
    public void run() {
        try (
            final BufferedReader in = new BufferedReader(new InputStreamReader(ClientSocket.getInputStream()));

            //final PrintWriter out = new PrintWriter(ClientSocket.getOutputStream(), true);  
        ) {
            String incomingMessage;
            while ((incomingMessage = in.readLine()) != null) {
                System.out.println(incomingMessage);
            }

            System.out.println("Dissconnected!");
            System.exit(0);
   
        } catch (Exception e) {
            System.err.println(e);
            System.exit(1);
        }  
    }

}
