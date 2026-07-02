package ui;

import java.util.Scanner;
import service.ProductService;
import ui.helper.ProductCatalogHelper;

public class MenuUI {
    private final ProductService productService;
    private final ProductCatalogHelper productCatalogConsole;
    private final Scanner scanner;

    public MenuUI(ProductService productService, ProductCatalogHelper productCatalogConsole, Scanner scanner) {
        this.productService = productService;
        this.productCatalogConsole = productCatalogConsole;
        this.scanner = scanner;
    }

    public void show() {
        while (true) {
            printMenu();
            System.out.print("Choose option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    productService.addProduct();
                    break;
                case "2":
                    productService.deleteProduct();
                    break;
                case "3":
                    productService.updateProduct();
                    break;
                case "4":
                    productCatalogConsole.showProducts();
                    break;
                case "5":
                    productCatalogConsole.searchByName();
                    break;
                case "6":
                    productCatalogConsole.filterByPrice();
                    break;
                case "7":
                    productCatalogConsole.filterByRating();
                    break;
                case "8":
                    productCatalogConsole.combinedFilter();
                    break;
                case "9":
                    productCatalogConsole.sortByPrice();
                    break;
                case "10":
                    productCatalogConsole.sortByRating();
                    break;
                case "11":
                    productCatalogConsole.sortByName();
                    break;
                case "12":
                    productCatalogConsole.showStatistics();
                    break;
                case "13":
                    productCatalogConsole.saveToFile();
                    break;
                case "14":
                    productCatalogConsole.loadFromFile();
                    break;
                case "0":
                    System.out.println("Bye.");
                    return;
                default:
                    System.out.println(">>> Invalid option.");
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== PRODUCT CATALOG =====");
        System.out.println("1. Add product");
        System.out.println("2. Delete product");
        System.out.println("3. Update product");
        System.out.println("4. Display products");
        System.out.println("5. Search by name");
        System.out.println("6. Filter by price");
        System.out.println("7. Filter by rating");
        System.out.println("8. Combined filter");
        System.out.println("9. Sort By Price");
        System.out.println("10. Sort By Rating");
        System.out.println("11. Sort By Name");
        System.out.println("12. Statistics");
        System.out.println("13. Save File");
        System.out.println("14. Load File");
        System.out.println("0. Exit");
    }
}