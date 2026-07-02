package service;

import java.util.Comparator;
import java.util.List;
import model.Product;

public class ProductSorter {
    
    public void sortByPrice(List<Product> products) {
        if (products != null) {
            products.sort(Comparator.comparingDouble(Product::getPrice));
        }
    }

    public void sortByRating(List<Product> products) {
        if (products != null) {
            // Sort from highest rating to lowest rating
            products.sort((p1, p2) -> Double.compare(p2.getRating(), p1.getRating()));
        }
    }

    public void sortByName(List<Product> products) {
        if (products != null) {
            products.sort((p1, p2) -> {
                if (p1.getName() == null && p2.getName() == null) return 0;
                if (p1.getName() == null) return -1;
                if (p2.getName() == null) return 1;
                return p1.getName().compareToIgnoreCase(p2.getName());
            });
        }
    }

    public void quickSort(List<Product> products) {
        sortByPrice(products);
    }

    public void mergeSort(List<Product> products) {
        sortByName(products);
    }
}