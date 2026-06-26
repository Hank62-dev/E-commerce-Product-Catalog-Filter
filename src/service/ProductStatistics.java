package service;

import java.util.List;
import model.Product;

public class ProductStatistics {
    public int count(List<Product> products) {
        return products == null ? 0 : products.size();
    }
}
