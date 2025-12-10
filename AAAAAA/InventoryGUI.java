import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class InventoryGUI extends JFrame {
    
    private InventoryManager manager;
    
    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> productTypeCombo;
    private JLabel totalItemsLabel;
    private JLabel totalValueLabel;
    
    private final Color PRIMARY_COLOR = new Color(0, 102, 204); 
    private final Color LIGHT_BG = new Color(230, 242, 255);    
    private final Color DARK_TEXT = Color.BLACK;                

    public InventoryGUI() {
        manager = new InventoryManager();

        setTitle("Inventory Management System");
        setSize(800, 600);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(Color.WHITE); 

        add(createTopPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        setupWindowListener();
        refreshDisplay();
        setVisible(true);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, PRIMARY_COLOR));
        
        JLabel filterLabel = new JLabel("Filter by Type:");
        filterLabel.setFont(new Font("Arial", Font.BOLD, 12));
        filterLabel.setForeground(PRIMARY_COLOR); 
        
        panel.add(filterLabel);
        
        String[] types = {"All Products", "Electronics", "Groceries"};
        productTypeCombo = new JComboBox<>(types);
        productTypeCombo.addActionListener(e -> refreshDisplay());
        productTypeCombo.setBackground(Color.WHITE);
        productTypeCombo.setForeground(Color.BLACK); 
        panel.add(productTypeCombo);
        
        return panel;
    }

    private JScrollPane createTablePanel() {
        String[] columnNames = {"ID", "Name", "Type", "Quantity", "Price ($)"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        
        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        table.setRowHeight(25);
        table.setSelectionBackground(LIGHT_BG);
        table.setSelectionForeground(Color.BLACK);
        table.setGridColor(Color.LIGHT_GRAY);
        
        JTableHeader header = table.getTableHeader();
        header.setBackground(PRIMARY_COLOR);
        header.setForeground(Color.BLACK);   
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setReorderingAllowed(false);
        
        return new JScrollPane(table);
    }

    private JPanel createBottomPanel() {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.WHITE);
        
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        summaryPanel.setBackground(LIGHT_BG);
        summaryPanel.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, PRIMARY_COLOR));
        
        totalItemsLabel = new JLabel("Total Items: 0");
        totalItemsLabel.setFont(new Font("Arial", Font.BOLD, 12));
        totalItemsLabel.setForeground(Color.BLACK); 
        
        totalValueLabel = new JLabel("Total Value: $0.00");
        totalValueLabel.setForeground(new Color(0, 100, 0)); 
        totalValueLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        summaryPanel.add(totalItemsLabel);
        summaryPanel.add(totalValueLabel);

        JPanel buttonPanel = new JPanel(new GridLayout(0, 3, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JButton btnAddElec = createStyledButton("Add Electronic");
        JButton btnAddGroc = createStyledButton("Add Grocery");
        JButton btnDecrease = createStyledButton("Decrease Quantity");
        JButton btnUpdate = createStyledButton("Update Product");
        JButton btnDelete = new JButton("Delete Product");
        JButton btnSave = createStyledButton("Save");
        JButton btnLoad = createStyledButton("Load");
        
        btnDelete.setForeground(Color.RED);
        btnDelete.setFont(new Font("Arial", Font.BOLD, 12));

        btnAddElec.addActionListener(e -> addProduct("Electronic"));
        btnAddGroc.addActionListener(e -> addProduct("Grocery"));
        btnDecrease.addActionListener(e -> decreaseQuantity());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        
        btnSave.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to save?", "Confirm Save", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                manager.saveData();
                JOptionPane.showMessageDialog(this, "Saved successfully!");
            }
        });
        
        btnLoad.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Load file? Unsaved changes will be lost!", "Confirm Load", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                manager = new InventoryManager(); 
                refreshDisplay();
                JOptionPane.showMessageDialog(this, "Loaded successfully!");
            }
        });

        buttonPanel.add(btnAddElec);
        buttonPanel.add(btnAddGroc);
        buttonPanel.add(btnDecrease);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnSave);
        buttonPanel.add(btnLoad);

        container.add(summaryPanel, BorderLayout.NORTH);
        container.add(buttonPanel, BorderLayout.SOUTH);
        return container;
    }
    
    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setForeground(PRIMARY_COLOR);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        return btn;
    }

    private void refreshDisplay() {
        tableModel.setRowCount(0);
        String selectedType = (String) productTypeCombo.getSelectedItem();
        int count = 0;
        double filteredValue = 0.0;
        
        for (Product p : manager.getList()) {
            if (selectedType.equals("All Products") || 
               (selectedType.equals("Electronics") && p instanceof ElectronicProduct) ||
               (selectedType.equals("Groceries") && p instanceof GroceryProduct)) {
                
                tableModel.addRow(new Object[]{
                    p.getId(), p.getName(), p.getProductType(), 
                    p.getQuantity(), String.format("%.2f", p.getPrice())
                });
                count++;
                filteredValue += (p.getPrice() * p.getQuantity());
            }
        }
        totalItemsLabel.setText("Displayed Items: " + count);
        totalValueLabel.setText(String.format("Total Value: $%.2f", filteredValue));
    }

    private void addProduct(String type) {
        try {
            String name = JOptionPane.showInputDialog("Enter " + type + " Name:");
            if (name == null || name.trim().isEmpty()) return;

            String qtyStr = JOptionPane.showInputDialog("Enter Quantity:");
            if (qtyStr == null) return;
            int qty = Integer.parseInt(qtyStr);
            if (qty < 0) throw new NumberFormatException();

            String priceStr = JOptionPane.showInputDialog("Enter Price:");
            if (priceStr == null) return;
            double price = Double.parseDouble(priceStr);
            if (price < 0) throw new NumberFormatException();

            String id = manager.generateNextId(); 

            Product p;
            if (type.equals("Electronic")) p = new ElectronicProduct(id, name, qty, price);
            else p = new GroceryProduct(id, name, qty, price);

            manager.addProduct(p);
            refreshDisplay();
            JOptionPane.showMessageDialog(this, "Added with ID: " + id);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid Input! Please check numbers.");
        }
    }

    private void decreaseQuantity() {
        String id = JOptionPane.showInputDialog("Enter ID to decrease stock:");
        if (id == null) return;
        
        Product p = manager.findProduct(id);
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Not Found!");
            return;
        }

        String[] options = {"Decrease One", "Decrease Multiple"};
        int choice = JOptionPane.showOptionDialog(this, "Choose Option", "Decrease Quantity", 
            0, 3, null, options, options[0]);
            
        if (choice == 0) {
            if (p.getQuantity() > 0) {
                p.sellOne();
                JOptionPane.showMessageDialog(this, "Quantity decreased by 1.");
            } else {
                JOptionPane.showMessageDialog(this, "Error: Out of Stock!");
            }
        } else if (choice == 1) {
            try {
                String amtStr = JOptionPane.showInputDialog("Enter amount to remove:");
                if (amtStr == null) return;
                int amt = Integer.parseInt(amtStr);
                
                if (amt > p.getQuantity()) {
                    JOptionPane.showMessageDialog(this, "Error: Cannot remove more than available stock!\nAvailable: " + p.getQuantity());
                    return;
                }
                
                if (amt > 0) {
                    p.sellMultiple(amt);
                    JOptionPane.showMessageDialog(this, "Quantity decreased by " + amt + ".");
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Amount!");
                }
            } catch (Exception e) { 
                JOptionPane.showMessageDialog(this, "Invalid Amount!"); 
            }
        }
        refreshDisplay();
    }

    private void updateProduct() {
        String id = JOptionPane.showInputDialog("Enter ID to update:");
        if (id == null) return;
        
        Product p = manager.findProduct(id);
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Not Found!");
            return;
        }
        
        String[] options = {"Update Qty", "Update Price"};
        int choice = JOptionPane.showOptionDialog(this, "Update What?", "Update", 
            0, 3, null, options, options[0]);

        try {
            if (choice == 0) {
                String str = JOptionPane.showInputDialog("New Qty:");
                if (str != null) p.setQuantity(Integer.parseInt(str));
            }
            else if (choice == 1) {
                String str = JOptionPane.showInputDialog("New Price:");
                if (str != null) p.setPrice(Double.parseDouble(str));
            }
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Invalid Input"); }
        refreshDisplay();
    }

    private void deleteProduct() {
        String id = JOptionPane.showInputDialog("Delete ID:");
        if (id == null) return;
        
        if (manager.deleteProduct(id)) {
            refreshDisplay();
            JOptionPane.showMessageDialog(this, "Deleted!");
        } else {
            JOptionPane.showMessageDialog(this, "Not Found!");
        }
    }

    private void setupWindowListener() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (JOptionPane.showConfirmDialog(InventoryGUI.this, "Save before exit?", "Exit", 
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    manager.saveData();
                }
                System.exit(0);
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new InventoryGUI());
    }
}