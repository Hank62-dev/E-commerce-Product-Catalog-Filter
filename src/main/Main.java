package main;

import java.util.ArrayList;
import java.util.Scanner;
import java.util.List;
import model.Product;
import repository.ProductCatalog;
import service.ProductFilter;
import service.ProductStorage;
import service.ProductService;
import ui.MenuUI;
import ui.helper.ProductCatalogHelper;

public class Main {
    public static void main(String[] args) {
        ProductCatalog catalog = new ProductCatalog();
        ProductStorage storage = new ProductStorage();
        seedMockData(catalog, storage);

        Scanner scanner = new Scanner(System.in);
        ProductService productService = new ProductService(catalog, scanner);
        ProductFilter productFilter = new ProductFilter(catalog);
        ProductCatalogHelper productCatalogConsole = new ProductCatalogHelper(productService, productFilter, scanner);
        MenuUI menuUI = new MenuUI(productService, productCatalogConsole, scanner);

        menuUI.show();
    }

    private static void seedMockData(ProductCatalog catalog, ProductStorage storage) {
        List<Product> mockProducts = storage.load("mockdata.txt");
        if (mockProducts.isEmpty()) {
            mockProducts = storage.load("src/mockdata.txt");
        }
        if (mockProducts.isEmpty()) {
            mockProducts = buildFallbackMockData();
        }

        for (Product product : mockProducts) {
            catalog.addProduct(product);
                    
        }
    }

    private static List<Product> buildFallbackMockData() {
        List<Product> products = new ArrayList<>();
        products.add(new Product("PD00001", "Apple iPhone 15", "Apple", 999.99, 4.80));
        products.add(new Product("PD00002", "Samsung Galaxy S24", "Samsung", 899.50, 4.70));
        products.add(new Product("PD00003", "Sony WH-1000XM5", "Sony", 349.00, 4.90));
        products.add(new Product("PD00004", "Dell XPS 13", "Dell", 1299.00, 4.60));
        products.add(new Product("PD00005", "HP Pavilion 15", "HP", 749.00, 4.20));
        products.add(new Product("PD00006", "Asus ROG Strix G16", "Asus", 1599.00, 4.50));
        products.add(new Product("PD00007", "Lenovo ThinkPad X1", "Lenovo", 1399.00, 4.80));
        products.add(new Product("PD00008", "Nike Air Zoom Pegasus", "Nike", 129.99, 4.40));
        products.add(new Product("PD00009", "Adidas Ultraboost", "Adidas", 179.99, 4.30));
        products.add(new Product("PD00010", "Canon EOS R50", "Canon", 679.00, 4.70));
        return products;
    }
}
