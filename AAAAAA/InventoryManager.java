import java.util.ArrayList;

public class InventoryManager {
    private ArrayList<Product> inventory;

    public InventoryManager() {
        this.inventory = FileHandler.loadInventory();
    }

    public ArrayList<Product> getList() {
        return inventory;
    }

    public void saveData() {
        FileHandler.saveInventory(inventory);
    }
    
    public Product findProduct(String id) {
        for (Product p : inventory) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        return null;
    }

    public boolean isIdTaken(String id) {
        return findProduct(id) != null;
    }

    public String generateNextId() {
        int idCounter = 1;
        while (true) {
            String candidateId = String.valueOf(idCounter);
            if (!isIdTaken(candidateId)) {
                return candidateId;
            }
            idCounter++;
        }
    }

    public void addProduct(Product p) {
        inventory.add(p);
    }

    public boolean deleteProduct(String id) {
        Product p = findProduct(id);
        if (p != null) {
            inventory.remove(p);
            return true;
        }
        return false;
    }
    
    public double calculateTotalValue() {
        double total = 0;
        for (Product p : inventory) {
            total += (p.getPrice() * p.getQuantity());
        }
        return total;
    }
}