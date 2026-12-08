package chat.server;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientRegistry {
    private final Map<String, ClientHandler> clients = new ConcurrentHashMap<>();

    public boolean join(String username, ClientHandler cHandler) { //Join function adds user to hasmap declaring them logged in. If they are already logged in returns false.
        ClientHandler response = clients.putIfAbsent(username, cHandler); 
        if (response != null) {
            return false;
        }
        broadcast(username + " has joined the chat!", cHandler);
        return true;
    }

    public boolean remove(String username, ClientHandler cHandler) {
        boolean response = clients.remove(username, cHandler); // Removes name if it belongs to this handler.
        if (response) {
            broadcast(username + " has left the chat!", cHandler);
        }
        return response;
    }

    public void broadcast(String message, ClientHandler sender) { // Used to send a message to all connected clients by looping through logged in users in clients hash map.
        for (ClientHandler cHandler : clients.values()) {
            if (cHandler != sender) {
                cHandler.send(message);
            }
        }
    }
}