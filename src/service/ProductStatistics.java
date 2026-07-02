package service;

import java.util.List;
import model.Product;

public class ProductStatistics {
    
    public int count(List<Product> products) {
        return products == null ? 0 : products.size();
    }

    public double calculateAveragePrice(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return 0.0;
        }
        double sum = 0;
        for (Product p : products) {
            sum += p.getPrice();
        }
        return sum / products.size();
    }

    public double calculateAverageRating(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return 0.0;
        }
        double sum = 0;
        for (Product p : products) {
            sum += p.getRating();
        }
        return sum / products.size();
    }

    public Product getMostExpensiveProduct(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return null;
        }
        Product max = products.get(0);
        for (Product p : products) {
            if (p.getPrice() > max.getPrice()) {
                max = p;
            }
        }
        return max;
    }

    public Product getCheapestProduct(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return null;
        }
        Product min = products.get(0);
        for (Product p : products) {
            if (p.getPrice() < min.getPrice()) {
                min = p;
            }
        }
        return min;
    }
}