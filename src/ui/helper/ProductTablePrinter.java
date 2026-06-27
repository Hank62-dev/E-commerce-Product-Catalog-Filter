package ui.helper;

import java.util.List;
import model.Product;

public final class ProductTablePrinter {
    private static final int ID_WIDTH = 10;
    private static final int NAME_WIDTH = 32;
    private static final int BRAND_WIDTH = 20;
    private static final int PRICE_WIDTH = 12;
    private static final int RATING_WIDTH = 8;

    private ProductTablePrinter() {
    }

    public static void print(String title, List<Product> products) {
        System.out.println();
        System.out.println(title);
        printDivider();
        printHeader();
        printDivider();

        if (products == null || products.isEmpty()) {
            printEmptyRow();
            printDivider();
            return;
        }

        for (Product product : products) {
            printRow(product);
        }
        printDivider();
        System.out.println("Total: " + products.size() + " product(s)");
    }

    public static void printSingle(String title, Product product) {
        System.out.println();
        System.out.println(title);
        printDivider();
        printHeader();
        printDivider();

        if (product == null) {
            printEmptyRow();
        } else {
            printRow(product);
        }
        printDivider();
    }

    private static void printHeader() {
        System.out.printf("| %-10s | %-32s | %-20s | %-12s | %-8s |%n",
            "ID", "Name", "Brand", "Price", "Rating");
    }

    private static void printRow(Product product) {
        System.out.printf("| %-10s | %-32s | %-20s | %12.2f | %8.2f |%n",
            safe(product.getId(), ID_WIDTH),
            safe(product.getName(), NAME_WIDTH),
            safe(product.getBrand(), BRAND_WIDTH),
            product.getPrice(),
            product.getRating());
    }

    private static void printEmptyRow() {
        System.out.printf("| %-10s | %-32s | %-20s | %-12s | %-8s |%n",
            "-", "No data", "-", "-", "-");
    }

    private static void printDivider() {
        System.out.println("+------------+----------------------------------+----------------------+--------------+----------+");
    }

    private static String safe(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        String normalized = value.trim();
        if (normalized.length() <= maxLength) {
            return normalized;
        }
        if (maxLength <= 3) {
            return normalized.substring(0, maxLength);
        }
        return normalized.substring(0, maxLength - 3) + "...";
    }
}
