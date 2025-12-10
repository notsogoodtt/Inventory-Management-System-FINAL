public class ElectronicProduct extends Product {
    private static final long serialVersionUID = 1L;
    
    public ElectronicProduct(String id, String name, int quantity, double price) {
        super(id, name, quantity, price);
    }
    
    @Override
    public String getProductType() {
        return "Electronic";
    }
}