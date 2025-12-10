import java.io.*;
import java.util.ArrayList;

public class FileHandler {
    private static final String FILENAME = "inventory.dat";
    
    public static ArrayList<Product> loadInventory() {
        ArrayList<Product> data = new ArrayList<>();
        try {
            FileInputStream fis = new FileInputStream(FILENAME);
            ObjectInputStream ois = new ObjectInputStream(fis);
            data = (ArrayList<Product>) ois.readObject();
            ois.close();
            fis.close();
        } catch (FileNotFoundException e) {
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return data;
    }
    
    public static void saveInventory(ArrayList<Product> data) {
        try {
            FileOutputStream fos = new FileOutputStream(FILENAME);
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            oos.writeObject(data);
            oos.close();
            fos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}