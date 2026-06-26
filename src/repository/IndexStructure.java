package repository;

import java.util.List;
import model.Product;

public interface IndexStructure {
    void insert(Product product);

    void remove(Product product);

    List<Product> search(Object key);
}
