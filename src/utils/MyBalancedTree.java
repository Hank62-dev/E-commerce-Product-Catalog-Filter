package utils;

import java.util.List;
import model.Product;

public class MyBalancedTree {
    private MyTreeNode<Product> root;

    public void insert(Product value) {
        if (value == null) {
            return;
        }
        root = insert(root, value);
    }

    public void remove(Product value) {
        if (value == null) {
            return;
        }
        root = remove(root, value);
    }

    public List<Product> rangeQuery(double min, double max, List<Product> products) {
        if (products == null) {
            return null;
        }
        if (min > max) {
            double tmp = min;
            min = max;
            max = tmp;
        }
        rangeQuery(root, min, max, products);
        return products;
    }

    private MyTreeNode<Product> insert(MyTreeNode<Product> node, Product value) {
        if (node == null) {
            return new MyTreeNode<>(value);
        }

        int cmp = compare(value, node.value);
        if (cmp < 0) {
            node.left = insert(node.left, value);
        } else if (cmp > 0) {
            node.right = insert(node.right, value);
        } else {
            node.value = value;
            return node;
        }

        updateHeight(node);
        return rebalance(node);
    }

    private MyTreeNode<Product> remove(MyTreeNode<Product> node, Product value) {
        if (node == null) {
            return null;
        }

        int cmp = compare(value, node.value);
        if (cmp < 0) {
            node.left = remove(node.left, value);
        } else if (cmp > 0) {
            node.right = remove(node.right, value);
        } else {
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
            } else {
                MyTreeNode<Product> successor = minValueNode(node.right);
                node.value = successor.value;
                node.right = remove(node.right, successor.value);
            }
        }

        if (node == null) {
            return null;
        }

        updateHeight(node);
        return rebalance(node);
    }

    private void rangeQuery(MyTreeNode<Product> node, double min, double max, List<Product> products) {
        if (node == null) {
            return;
        }

        double price = node.value.getPrice();
        if (price > min) {
            rangeQuery(node.left, min, max, products);
        }
        if (price >= min && price <= max) {
            products.add(node.value);
        }
        if (price < max) {
            rangeQuery(node.right, min, max, products);
        }
    }

    private int compare(Product first, Product second) {
        int priceCompare = Double.compare(first.getPrice(), second.getPrice());
        if (priceCompare != 0) {
            return priceCompare;
        }

        String firstId = first.getId();
        String secondId = second.getId();
        if (firstId == null && secondId == null) {
            return 0;
        }
        if (firstId == null) {
            return -1;
        }
        if (secondId == null) {
            return 1;
        }
        return firstId.compareTo(secondId);
    }

    private int height(MyTreeNode<Product> node) {
        return node == null ? 0 : node.height;
    }

    private void updateHeight(MyTreeNode<Product> node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private int balanceFactor(MyTreeNode<Product> node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    private MyTreeNode<Product> rebalance(MyTreeNode<Product> node) {
        int balance = balanceFactor(node);

        if (balance > 1) {
            if (balanceFactor(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }

        if (balance < -1) {
            if (balanceFactor(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }

        return node;
    }

    private MyTreeNode<Product> rotateRight(MyTreeNode<Product> y) {
        MyTreeNode<Product> x = y.left;
        MyTreeNode<Product> t2 = x.right;

        x.right = y;
        y.left = t2;

        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private MyTreeNode<Product> rotateLeft(MyTreeNode<Product> x) {
        MyTreeNode<Product> y = x.right;
        MyTreeNode<Product> t2 = y.left;

        y.left = x;
        x.right = t2;

        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private MyTreeNode<Product> minValueNode(MyTreeNode<Product> node) {
        MyTreeNode<Product> current = node;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }
}
