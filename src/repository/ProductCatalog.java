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

    public Product findById(String id) {
        return productById.get(id);
    }

    @Override
    public void insert(Product product) {
        if (product == null) {
            return;
        }
        products.add(product);
        productById.put(product.getId(), product);
        
        priceIndex.insert(product.getPrice(), product); 
    }

    @Override
    public void remove(Product product) {
        if (product == null) {
            return;
        }
        products.remove(product);
        productById.remove(product.getId());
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