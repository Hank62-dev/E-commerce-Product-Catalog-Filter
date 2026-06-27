package ui.helper;

import java.util.Scanner;
import service.ProductFilter;
import service.ProductService;

public class ProductCatalogHelper {
    private final ProductService productService;
    private final ProductFilter productFilter;
    private final Scanner scanner;

    public ProductCatalogHelper(ProductService productService, ProductFilter productFilter, Scanner scanner) {
        this.productService = productService;
        this.productFilter = productFilter;
        this.scanner = scanner;
    }

    public void showProducts() {
        ProductTablePrinter.print("All products", productService.getAllProducts());
    }

    public void searchByName() {
        System.out.print("Enter name keyword: ");
        String keyword = scanner.nextLine().trim();
        ProductTablePrinter.print("Search result", productFilter.filterByName(keyword));
    }

    public void filterByPrice() {
        double min = readDouble("Min price: ", ">>> Error: Invalid number.");
        double max = readDouble("Max price: ", ">>> Error: Invalid number.");
        ProductTablePrinter.print("Price filter result", productFilter.filterByPriceRange(min, max));
    }

    public void filterByRating() {
        double minRating = readDouble("Minimum rating (0.0 - 5.0): ", ">>> Error: Invalid number.");
        ProductTablePrinter.print("Rating filter result", productFilter.filterByRating(minRating));
    }

    public void combinedFilter() {
        System.out.print("Enter brand keyword: ");
        String brand = scanner.nextLine().trim();
        double min = readDouble("Min price: ", ">>> Error: Invalid number.");
        double max = readDouble("Max price: ", ">>> Error: Invalid number.");
        ProductTablePrinter.print("Combined filter result", productFilter.filterByBrandAndPriceRange(brand, min, max));
    }

    private double readDouble(String prompt, String errorMessage) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println(errorMessage);
            }
        }
    }
}
