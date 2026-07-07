package ui.helper;

import java.util.List;
import java.util.Comparator;
import java.util.Scanner;
import service.ProductFilter;
import service.ProductService;
import service.ProductSorter;
import service.ProductStatistics;
import service.ProductStorage;
import model.Product;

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
        ProductTablePrinter.print("Combined filter result", combinedFilter(brand, min, max));
    }

    public List<Product> combinedFilter(String brand, double min, double max) {
        return productFilter.filterByBrandAndPriceRange(brand, min, max);
    }

    public void sortByPrice() {
        List<Product> list = productService.getAllProducts();
        new ProductSorter().mergeSort(list, Comparator.comparingDouble(Product::getPrice));
        ProductTablePrinter.print("Products Sorted By Price (Low to High)", list);
    }

    public void sortByRating() {
        List<Product> list = productService.getAllProducts();
        new ProductSorter().mergeSort(list, (p1, p2) -> Double.compare(p2.getRating(), p1.getRating()));
        ProductTablePrinter.print("Products Sorted By Rating (High to Low)", list);
    }

    public void sortByName() {
        List<Product> list = productService.getAllProducts();
        new ProductSorter().mergeSort(list);
        ProductTablePrinter.print("Products Sorted Alphabetically By Name", list);
    }

    public void showStatistics() {
        List<Product> list = productService.getAllProducts();
        ProductStatistics stats = new ProductStatistics();

        System.out.println("\n=================================");
        System.out.println("       PRODUCT STATISTICS        ");
        System.out.println("=================================");
        System.out.printf("Total Count        : %d product(s)%n", stats.count(list));
        System.out.printf("Average Price      : $%.2f%n", stats.calculateAveragePrice(list));
        System.out.printf("Average Rating     : %.2f / 5.00%n", stats.calculateAverageRating(list));

        Product expensive = stats.getMostExpensiveProduct(list);
        Product cheapest = stats.getCheapestProduct(list);

        System.out.printf("Most Expensive     : %s ($%.2f)%n", 
            (expensive != null ? expensive.getName() : "N/A"), 
            (expensive != null ? expensive.getPrice() : 0.0));
        System.out.printf("Cheapest Product   : %s ($%.2f)%n", 
            (cheapest != null ? cheapest.getName() : "N/A"), 
            (cheapest != null ? cheapest.getPrice() : 0.0));
        System.out.println("=================================");
    }

    public void saveToFile() {
        System.out.print("Enter file path to save data (e.g., data.txt): ");
        String filePath = scanner.nextLine().trim();
        if (filePath.isEmpty()) {
            System.out.println(">>> Action cancelled.");
            return;
        }
        ProductStorage storage = new ProductStorage();
        storage.save(filePath, productService.getAllProducts());
        System.out.println(">>> System data saved successfully to '" + filePath + "'.");
    }

    public void loadFromFile() {
        System.out.print("Enter file path to load data from (e.g., data.txt): ");
        String filePath = scanner.nextLine().trim();
        if (filePath.isEmpty()) {
            System.out.println(">>> Action cancelled.");
            return;
        }

        ProductStorage storage = new ProductStorage();
        List<Product> loadedProducts = storage.load(filePath);
        if (loadedProducts.isEmpty()) {
            System.out.println(">>> Error: No valid products found or file could not be read.");
            return;
        }

        int successCount = 0;
        for (Product product : loadedProducts) {
            if (productService.addProductDirectly(product)) {
                successCount++;
            }
        }
        System.out.println(">>> Load complete! Added " + successCount + " new distinct product(s) into runtime environment.");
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
