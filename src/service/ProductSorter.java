package service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import model.Product;

public class ProductSorter {

    public void mergeSort(List<Product> products) {
        mergeSort(products, this::compareByName);
    }

    public void mergeSort(List<Product> products, Comparator<Product> comparator) {
        if (products == null || products.size() < 2) {
            return;
        }

        if (comparator == null) {
            comparator = this::compareByName;
        }

        mergeSort(products, 0, products.size() - 1, comparator);
    }

    private void mergeSort(List<Product> products, int left, int right, Comparator<Product> comparator) {
        if (left >= right) {
            return;
        }

        int mid = left + (right - left) / 2;
        mergeSort(products, left, mid, comparator);
        mergeSort(products, mid + 1, right, comparator);
        merge(products, left, mid, right, comparator);
    }

    private void merge(List<Product> products, int left, int mid, int right, Comparator<Product> comparator) {
        List<Product> leftPart = new ArrayList<>(mid - left + 1);
        List<Product> rightPart = new ArrayList<>(right - mid);

        for (int i = left; i <= mid; i++) {
            leftPart.add(products.get(i));
        }
        for (int i = mid + 1; i <= right; i++) {
            rightPart.add(products.get(i));
        }

        int i = 0;
        int j = 0;
        int k = left;

        while (i < leftPart.size() && j < rightPart.size()) {
            if (comparator.compare(leftPart.get(i), rightPart.get(j)) <= 0) {
                products.set(k++, leftPart.get(i++));
            } else {
                products.set(k++, rightPart.get(j++));
            }
        }

        while (i < leftPart.size()) {
            products.set(k++, leftPart.get(i++));
        }

        while (j < rightPart.size()) {
            products.set(k++, rightPart.get(j++));
        }
    }

    private int compareByName(Product p1, Product p2) {
        if (p1 == p2) {
            return 0;
        }
        if (p1 == null) {
            return -1;
        }
        if (p2 == null) {
            return 1;
        }

        String name1 = p1.getName();
        String name2 = p2.getName();
        if (name1 == null && name2 == null) {
            return 0;
        }
        if (name1 == null) {
            return -1;
        }
        if (name2 == null) {
            return 1;
        }
        return name1.compareToIgnoreCase(name2);
    }
}
