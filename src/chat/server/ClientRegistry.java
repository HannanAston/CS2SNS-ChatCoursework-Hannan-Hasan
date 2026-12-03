package chat.server;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientRegistry {
    private final Map<String, ClientHandler> clients = new ConcurrentHashMap<>();

    public boolean join(String username, ClientHandler cHandler) {
        ClientHandler response = clients.putIfAbsent(username, cHandler);
        if (response != null) {
            return false;
        }
        
        broadcast(username + " has joined the chat!", cHandler);
        return true;
    }

    public boolean remove(String username, ClientHandler cHandler) {
        boolean response = clients.remove(username, cHandler); // Also takes cHandler as a security mesure. So that not just anyone can remove users.
        if (response) {
            broadcast(username + " has left the chat!", cHandler);
        }
        return response;
    }

    public void broadcast(String message, ClientHandler sender) {
        for (ClientHandler cHandler : clients.values()) {
            if (cHandler != sender) {
                cHandler.send(message);
            }
        }
    }
    
    public void broadcast(String message) {
        for (ClientHandler cHandler : clients.values()) {
            cHandler.send(message);
        }
    }
}