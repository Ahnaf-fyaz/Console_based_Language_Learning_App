import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class FileHandler {
    private static final String USERS_DIRECTORY = "users";
    
    static {
        // Create users directory if it doesn't exist
        File dir = new File(USERS_DIRECTORY);
        if (!dir.exists()) {
            dir.mkdir();
        }
    }
    
    public static boolean saveUser(Student student) {
        try {
            String filename = USERS_DIRECTORY + File.separator + student.getUsername() + ".dat";
            FileOutputStream fileOut = new FileOutputStream(filename);
            ObjectOutputStream out = new ObjectOutputStream(fileOut);
            out.writeObject(student);
            out.close();
            fileOut.close();
            return true;
        } catch (IOException e) {
            System.out.println("Error saving user: " + e.getMessage());
            return false;
        }
    }
    
    public static Student loadUser(String username) {
        try {
            String filename = USERS_DIRECTORY + File.separator + username + ".dat";
            FileInputStream fileIn = new FileInputStream(filename);
            ObjectInputStream in = new ObjectInputStream(fileIn);
            Student student = (Student) in.readObject();
            in.close();
            fileIn.close();
            return student;
        } catch (IOException | ClassNotFoundException e) {
            return null;
        }
    }
    
    public static boolean userExists(String username) {
        String filename = USERS_DIRECTORY + File.separator + username + ".dat";
        File file = new File(filename);
        return file.exists();
    }
}