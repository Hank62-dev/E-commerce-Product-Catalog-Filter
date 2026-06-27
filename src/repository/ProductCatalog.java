package repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import model.Product;
import utils.MyBalancedTree;

public class ProductCatalog implements IndexStructure {
    private final ArrayList<Product> products = new ArrayList<>();
    private final HashMap<String, Product> productById = new HashMap<>();
    
    private final MyBalancedTree priceIndex = new MyBalancedTree();

    public MyBalancedTree getPriceIndex() {
        return priceIndex;
    }

    public List<Product> getProducts() {
        return products;
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(products);
    }

    public Product findById(String id) {
        return productById.get(id);
    }

    public boolean addProduct(Product product) {
        if (product == null || product.getId() == null || productById.containsKey(product.getId())) {
            return false;
        }
        insert(product);
        return true;
    }

    public boolean deleteProduct(Product product) {
        if (product == null || product.getId() == null || !productById.containsKey(product.getId())) {
            return false;
        }
        remove(product);
        return true;
    }

    public boolean updateProduct(String id, String name, String brand, Double price, Double rating) {
        Product existing = findById(id);
        if (existing == null) {
            return false;
        }

        remove(existing);
        if (name != null) {
            existing.setName(name);
        }
        if (brand != null) {
            existing.setBrand(brand);
        }
        if (price != null) {
            existing.setPrice(price);
        }
        if (rating != null) {
            existing.setRating(rating);
        }
        insert(existing);
        return true;
    }

    @Override
    public void insert(Product product) {
        if (product == null) {
            return;
        }

        String id = product.getId();
        if (id != null) {
            Product existing = productById.put(id, product);
            if (existing != null) {
                products.remove(existing);
                priceIndex.remove(existing);
            }
        }

        products.add(product);
        priceIndex.insert(product);
    }

    @Override
    public void remove(Product product) {
        if (product == null) {
            return;
        }

        Product stored = product.getId() == null ? null : productById.remove(product.getId());
        if (stored == null) {
            stored = product;
        }

        products.remove(stored);
        priceIndex.remove(stored);
    }

    @Override
    public List<Product> search(Object key) {
        ArrayList<Product> result = new ArrayList<>();
        if (key instanceof String) {
            Product product = productById.get((String) key);
            if (product != null) {
                result.add(product);
            }
        }
        return result;
    }
}
