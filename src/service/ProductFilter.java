package service;

import java.util.ArrayList;
import java.util.List;
import model.Product;
import repository.ProductCatalog;
import utils.SetIntersectionUtil;

public class ProductFilter {
    
    private final ProductCatalog catalog;

    public ProductFilter(ProductCatalog catalog) {
        this.catalog = catalog;
    }
    
    public List<Product> filterByName(String name) {
        List<Product> products = catalog.getProducts();

        if (name == null || name.trim().isEmpty()) {
            return new ArrayList<>(products);
        }
        
        List<Product> matchItem = new ArrayList<>();
        String lowerName = name.toLowerCase().trim();
        
        for (Product item : products) {
            if (item.getName() != null && item.getName().toLowerCase().contains(lowerName)) {
                matchItem.add(item);
            }
        }
        
        return matchItem;
    }

    public List<Product> filterByPriceRange(double min, double max) {
        List<Product> matchItem = new ArrayList<>();

        catalog.getPriceIndex().rangeQuery(min, max, matchItem);

        return matchItem;
    }

    public List<Product> filterByRating(double minRating) {
        List<Product> products = catalog.getProducts();
        
        List<Product> matchItem = new ArrayList<>();
        for (Product item : products) {
            if(item.getRating() >= minRating){
                matchItem.add(item);
            }
        }
        return matchItem;
    }

    public List<Product> filterByBrand(String brand) {
        List<Product> products = catalog.getProducts();

        if (brand == null || brand.trim().isEmpty()) {
            return new ArrayList<>(products);
        }

        List<Product> matchItem = new ArrayList<>();
        String lowerBrand = brand.toLowerCase().trim();

        for (Product item : products) {
            if (item.getBrand() != null && item.getBrand().toLowerCase().contains(lowerBrand)) {
                matchItem.add(item);
            }
        }

        return matchItem;
    }

    public List<Product> filterByBrandAndPriceRange(String brand, double min, double max) {
        List<Product> byBrand = filterByBrand(brand);
        List<Product> byPrice = filterByPriceRange(min, max);
        return SetIntersectionUtil.intersect(byBrand, byPrice);
    }
}
