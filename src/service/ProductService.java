package service;

import java.util.List;
import java.util.Scanner;
import model.Product;
import repository.ProductCatalog;
import ui.helper.ProductTablePrinter;

public class ProductService {
    private final ProductCatalog catalog;
    private final Scanner scanner;

    public ProductService(ProductCatalog catalog, Scanner scanner) {
        this.catalog = catalog;
        this.scanner = scanner;
    }

    public void addProduct() {
        System.out.println("\n--- ADD NEW PRODUCT ---");

        String id = null;
        for (int i = 1; i <= 3; i++) {
            System.out.print("Product ID (Format PDXXXXX, e.g. PD00123): ");
            String input = scanner.nextLine().trim();
            if (input.matches("^PD\\d{5}$")) {
                if (catalog.findById(input) != null) {
                    System.out.println(">>> Error: Product ID already exists.");
                    continue;
                }
                id = input;
                break;
            }
            System.out.println(">>> Error: Invalid format! Please enter exactly 'PD' followed by 5 digits.");
            if (i == 3) {
                System.out.println(">>> Exceeded 3 attempts. Returning to main menu.");
                return;
            }
        }
        if (id == null) {
            return;
        }

        String name;
        while (true) {
            System.out.print("Product Name (2-128 chars, cannot start with number): ");
            name = scanner.nextLine().trim();
            if (name.length() < 2) {
                System.out.println(">>> Error: Name must be at least 2 characters.");
            } else if (name.length() > 128) {
                System.out.println(">>> Error: Name cannot exceed 128 characters.");
            } else if (Character.isDigit(name.charAt(0))) {
                System.out.println(">>> Error: Name cannot start with a number.");
            } else {
                break;
            }
        }

        String brand;
        while (true) {
            System.out.print("Brand: ");
            brand = scanner.nextLine().trim();
            if (brand.isEmpty()) {
                System.out.println(">>> Error: Brand cannot be empty.");
            } else {
                break;
            }
        }

        double price = readPositiveDouble("Price: ", ">>> Error: Price must be a valid number (no letters or symbols).");
        double rating = readDoubleInRange("Rating (0.0 - 5.0): ", ">>> Error: Rating must be a valid number.", 0, 5);

        Product product = new Product(id, name, brand, price, rating);
        if (catalog.addProduct(product)) {
            System.out.println(">>> Product added successfully!");
            ProductTablePrinter.printSingle("Added product", product);
        } else {
            System.out.println(">>> Error: Could not add product.");
        }
    }

    public void deleteProduct() {
        System.out.println("\n--- DELETE PRODUCT ---");

        Product product = null;
        for (int i = 1; i <= 3; i++) {
            System.out.print("Enter Product ID to delete: ");
            String id = scanner.nextLine().trim();
            product = catalog.findById(id);
            if (product != null) {
                break;
            }
            System.out.println(">>> Error: Product with ID '" + id + "' not found.");
            if (i == 3) {
                System.out.println(">>> Exceeded 3 attempts. Returning to main menu.");
                return;
            }
        }

        ProductTablePrinter.printSingle("Product details to delete", product);
        System.out.print("\nConfirm deletion of " + product.getName() + "? (Y/N): ");
        String confirm = scanner.nextLine().trim();
        if (confirm.equalsIgnoreCase("Y")) {
            if (catalog.deleteProduct(product)) {
                System.out.println(">>> Product deleted successfully.");
            } else {
                System.out.println(">>> Error: Could not delete product.");
            }
        } else {
            System.out.println(">>> Deletion cancelled. Returning to main menu.");
        }
    }

    public void updateProduct() {
        System.out.println("\n--- UPDATE PRODUCT ---");

        String id = null;
        for (int i = 1; i <= 3; i++) {
            System.out.print("Product ID (Format PDXXXXX): ");
            String input = scanner.nextLine().trim();
            if (!input.matches("^PD\\d{5}$")) {
                System.out.println(">>> Error: Invalid ID format!");
            } else if (catalog.findById(input) == null) {
                System.out.println(">>> Error: Product with ID '" + input + "' was NOT FOUND in the system.");
            } else {
                id = input;
                break;
            }

            if (i == 3) {
                System.out.println(">>> Exceeded 3 attempts. Returning to main menu.");
                return;
            }
        }
        if (id == null) {
            return;
        }

        Product current = catalog.findById(id);
        if (current == null) {
            System.out.println(">>> Error: Product not found.");
            return;
        }

        String name = readOptionalName("New Name (press Enter to keep '" + current.getName() + "'): ", current.getName());
        String brand = readOptionalBrand("New Brand (press Enter to keep '" + current.getBrand() + "'): ", current.getBrand());
        Double price = readOptionalPositiveDouble("New Price (press Enter to keep " + current.getPrice() + "): ");
        Double rating = readOptionalDoubleInRange("New Rating (0.0 - 5.0, press Enter to keep " + current.getRating() + "): ", 0, 5);

        if (catalog.updateProduct(id, name, brand, price, rating)) {
            System.out.println(">>> Product updated successfully!");
            ProductTablePrinter.printSingle("Updated product", catalog.findById(id));
        } else {
            System.out.println(">>> Error: Could not update product.");
        }
    }

    public List<Product> getAllProducts() {
        return catalog.getAllProducts();
    }

    private double readPositiveDouble(String prompt, String errorMessage) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value <= 0) {
                    System.out.println(">>> Error: Value must be greater than 0.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println(errorMessage);
            }
        }
    }

    private double readDoubleInRange(String prompt, String errorMessage, double min, double max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value < min || value > max) {
                    System.out.println(">>> Error: Value must be between " + min + " and " + max + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println(errorMessage);
            }
        }
    }

    private String readOptionalName(String prompt, String currentValue) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return null;
            }
            if (input.length() < 2) {
                System.out.println(">>> Error: Name must be at least 2 characters.");
            } else if (input.length() > 128) {
                System.out.println(">>> Error: Name cannot exceed 128 characters.");
            } else if (Character.isDigit(input.charAt(0))) {
                System.out.println(">>> Error: Name cannot start with a number.");
            } else {
                return input;
            }
        }
    }

    private String readOptionalBrand(String prompt, String currentValue) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? null : input;
    }

    private Double readOptionalPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return null;
            }
            try {
                double value = Double.parseDouble(input);
                if (value <= 0) {
                    System.out.println(">>> Error: Value must be greater than 0.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println(">>> Error: Price must be a valid number.");
            }
        }
    }

    private Double readOptionalDoubleInRange(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return null;
            }
            try {
                double value = Double.parseDouble(input);
                if (value < min || value > max) {
                    System.out.println(">>> Error: Value must be between " + min + " and " + max + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println(">>> Error: Rating must be a valid number.");
            }
        }
    }

    public boolean addProductDirectly(Product product) {
        return catalog.addProduct(product);
    }
    
}
