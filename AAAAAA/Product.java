import java.io.Serializable;

public abstract class Product implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String name;
    private int quantity;
    private double price;
    
    public Product(String id, String name, int quantity, double price) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }
    
    public abstract String getProductType();
    
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { 
        if (quantity >= 0) {
            this.quantity = quantity; 
        }
    }
    
    public double getPrice() { return price; }
    public void setPrice(double price) { 
        if (price >= 0) {
            this.price = price; 
        }
    }
    
    public void sellOne() {
        if(quantity > 0) {
            quantity--;
        }
    }
    
    public void sellMultiple(int amount) {
        if(amount > 0 && quantity >= amount) {
            quantity -= amount;
        }
    }
    
    @Override
    public String toString() {
        return String.format("ID: %-10s Name: %-20s Qty: %-5d Price: $%.2f Type: %s", id, name, quantity, price, getProductType());
    }
}