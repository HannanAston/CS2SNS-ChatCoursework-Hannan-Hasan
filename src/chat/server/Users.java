package chat.server;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class Users {
    private final Path file;
    private final Map<String, String[]> accounts = new HashMap<>(); // username is the key and points to an array which holds salt and hash

    public Users(String fileName) { //Constructor which loads file using specifed file path.
        this.file = Path.of(fileName);
        load();
    }

    public synchronized boolean exists(String username) { //Uses username as key to check if username already exists in hash table
        return accounts.containsKey(username);
    }

    public synchronized boolean register(String username, String password) { 
        if (accounts.containsKey(username)) { //Dont allow user to register if username already exits (unique usernames!)
            return false;
        }
        byte[] salt = newSalt(); //Unqiue salt for each user so same passwords dont result in same hash!
        byte[] hash = hash(password, salt);
        accounts.put(username, new String[] { encode(salt), encode(hash) }); //Stores only hashed passwords never plain passwords!
        save();
        return true;
    }

    public synchronized boolean login(String username, String password) {
        String[] account = accounts.get(username);
        if (account == null) { // No account with that username exists so login is unsuccessfull.
            return false;
        }
        byte[] salt = decode(account[0]);
        byte[] expected = decode(account[1]); 
        byte[] attempt = hash(password, salt); //Generates has from the password user entered.
        return MessageDigest.isEqual(expected, attempt); //Returns true if hash is equal to stored hash. Allowing user to login.
    }

    private static byte[] newSalt() { //Unique salt means same passwords produce different hashes for different users!
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    private static byte[] hash(String password, byte[] salt) {
        PBEKeySpec PBEKeySpec = new PBEKeySpec(password.toCharArray(), salt, 600000, 256); //Options state to repeat hashe 600,000 times of 32 bytes using unique salt.
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256"); //Gets hashing alghortihm
            return factory.generateSecret(PBEKeySpec).getEncoded(); //Generates hash with options specified eairler.
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing unavailable", e);
        } finally {
            PBEKeySpec.clearPassword();
        }
    }

    private static String encode(byte[] bytes) { //Converts bytes to text before storing in file
        return Base64.getEncoder().encodeToString(bytes);
    }

    private static byte[] decode(String text) { //Converts to text to bytes after reading from file.
        return Base64.getDecoder().decode(text);
    }

    private void load() { //Loops thorough each line (record) and seperates and stores each field inside accounts hash table.
        if (!Files.exists(file)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(file)) {
                String[] parts = line.split(":");
                if (parts.length == 3) {
                    accounts.put(parts[0], new String[] { parts[1], parts[2] });
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + file, e);
        }
    }

    private void save() {
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, String[]> entry : accounts.entrySet()) {
            lines.add(entry.getKey() + ":" + entry.getValue()[0] + ":" + entry.getValue()[1]);
        }
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, lines);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + file, e);
        }
    }
}
