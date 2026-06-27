package service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import model.Product;

public class ProductStorage {
    public List<Product> load(String filePath) {
        List<Product> products = new ArrayList<>();
        if (filePath == null || filePath.trim().isEmpty()) {
            return products;
        }

        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length != 5) {
                    continue;
                }

                try {
                    Product product = new Product(
                        parts[0].trim(),
                        parts[1].trim(),
                        parts[2].trim(),
                        Double.parseDouble(parts[3].trim()),
                        Double.parseDouble(parts[4].trim())
                    );
                    products.add(product);
                } catch (NumberFormatException ex) {
                    // Skip invalid rows.
                }
            }
        } catch (IOException ex) {
            return products;
        }

        return products;
    }

    public void save(String filePath, List<Product> products) {
        if (filePath == null || filePath.trim().isEmpty() || products == null) {
            return;
        }

        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(filePath), StandardCharsets.UTF_8)) {
            for (Product product : products) {
                if (product == null) {
                    continue;
                }
                writer.write(String.format(
                    "%s|%s|%s|%s|%s",
                    safe(product.getId()),
                    safe(product.getName()),
                    safe(product.getBrand()),
                    product.getPrice(),
                    product.getRating()
                ));
                writer.newLine();
            }
        } catch (IOException ex) {
            // Ignore write errors for now.
        }
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
