public class GroceryProduct extends Product {
    private static final long serialVersionUID = 1L;
    
    public GroceryProduct(String id, String name, int quantity, double price) {
        super(id, name, quantity, price);
    }
    
    @Override
    public String getProductType() {
        return "Grocery";
    }
}