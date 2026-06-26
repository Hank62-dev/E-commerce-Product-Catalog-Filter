package service;

import java.util.ArrayList;
import java.util.List;
import model.Product;

public class ProductFilter {
    public List<Product> filterByBrand(List<Product> products, String brand) {
        return new ArrayList<>();
    }

    public List<Product> filterByPriceRange(List<Product> products, double min, double max) {
        return new ArrayList<>();
    }

    public List<Product> filterByRating(List<Product> products, double minRating) {
        return new ArrayList<>();
    }
}
