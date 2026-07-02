package mainTest;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import model.Product;
import repository.ProductCatalog;
import service.ProductFilter;
import service.ProductService;
import ui.helper.ProductCatalogHelper;

public class CombinedFilterBenchmark {

    private static final String[] BRANDS = {
        "Apple", "Samsung", "Sony", "Dell", "Asus", "Xiaomi", "Lenovo", "HP"
    };

    private static final int WARMUP_ROUNDS = 5;
    private static final int MEASURE_ROUNDS = 20;

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);

        int[] dataSizes = {1_000, 2_000, 5_000, 10_000, 20_000, 50_000};
        String brandKeyword = "Apple";
        double minPrice = 500.0;
        double maxPrice = 1500.0;

        System.out.println("==============================================================");
        System.out.println(" Combined Filter Benchmark: direct Balanced BST vs Linear Search");
        System.out.println(" Brand keyword : " + brandKeyword);
        System.out.println(" Price range   : " + minPrice + " - " + maxPrice);
        System.out.println(" Warmup rounds  : " + WARMUP_ROUNDS);
        System.out.println(" Measure rounds : " + MEASURE_ROUNDS);
        System.out.println("==============================================================");
        System.out.printf("%-10s | %-18s | %-18s | %-12s%n", "n", "combinedFilter", "ArrayList ms", "Same result");
        System.out.println("--------------------------------------------------------------");

        for (int size : dataSizes) {
            ArrayList<Product> products = generateMockData(size, 20260702L + size);
            ProductCatalogHelper helper = buildHelper(products);

            warmUp(helper, products, brandKeyword, minPrice, maxPrice);

            BenchmarkResult treeMapResult = measureCombinedFilter(helper, brandKeyword, minPrice, maxPrice);
            BenchmarkResult arrayListResult = measureArrayList(products, brandKeyword, minPrice, maxPrice);

            boolean sameResult = compareResults(treeMapResult.result, arrayListResult.result);

            System.out.printf(
                "%-10d | %-18.4f | %-18.4f | %-12s%n",
                size,
                treeMapResult.averageMs,
                arrayListResult.averageMs,
                sameResult ? "YES" : "NO"
            );
        }

        System.out.println("==============================================================");
        System.out.println("Note: timing excludes dataset generation.");
        System.out.println("      It measures direct combinedFilter(brand, min, max) calls.");
    }

    private static void warmUp(ProductCatalogHelper helper, List<Product> products,
                               String brandKeyword, double minPrice, double maxPrice) {
        for (int i = 0; i < WARMUP_ROUNDS; i++) {
            helper.combinedFilter(brandKeyword, minPrice, maxPrice);
            combinedFilterWithArrayList(products, brandKeyword, minPrice, maxPrice);
        }
    }

    private static BenchmarkResult measureCombinedFilter(ProductCatalogHelper helper,
                                                         String brandKeyword, double minPrice, double maxPrice) {
        long totalNanos = 0L;
        List<Product> lastResult = new ArrayList<>();

        for (int i = 0; i < MEASURE_ROUNDS; i++) {
            long start = System.nanoTime();
            lastResult = helper.combinedFilter(brandKeyword, minPrice, maxPrice);
            long end = System.nanoTime();
            totalNanos += (end - start);
        }

        return new BenchmarkResult(totalNanos / 1_000_000.0 / MEASURE_ROUNDS, lastResult);
    }

    private static BenchmarkResult measureArrayList(List<Product> products,
                                                    String brandKeyword, double minPrice, double maxPrice) {
        long totalNanos = 0L;
        List<Product> lastResult = new ArrayList<>();

        for (int i = 0; i < MEASURE_ROUNDS; i++) {
            long start = System.nanoTime();
            lastResult = combinedFilterWithArrayList(products, brandKeyword, minPrice, maxPrice);
            long end = System.nanoTime();
            totalNanos += (end - start);
        }

        return new BenchmarkResult(totalNanos / 1_000_000.0 / MEASURE_ROUNDS, lastResult);
    }

    private static ProductCatalogHelper buildHelper(List<Product> products) {
        ProductCatalog catalog = new ProductCatalog();
        for (Product product : products) {
            catalog.addProduct(product);
        }
        ProductFilter productFilter = new ProductFilter(catalog);
        ProductService productService = new ProductService(catalog, new java.util.Scanner(""));
        return new ProductCatalogHelper(productService, productFilter, new java.util.Scanner(""));
    }

    private static ArrayList<Product> combinedFilterWithArrayList(List<Product> products,
                                                                  String brandKeyword, double minPrice, double maxPrice) {
        ArrayList<Product> result = new ArrayList<>();
        for (Product product : products) {
            if (containsIgnoreCase(product.getBrand(), brandKeyword)
                    && product.getPrice() >= minPrice
                    && product.getPrice() <= maxPrice) {
                result.add(product);
            }
        }
        return result;
    }

    private static boolean containsIgnoreCase(String value, String keyword) {
        if (value == null || keyword == null || keyword.trim().isEmpty()) {
            return true;
        }
        return value.toLowerCase().contains(keyword.toLowerCase().trim());
    }

    private static ArrayList<Product> generateMockData(int size, long seed) {
        ArrayList<Product> list = new ArrayList<>(size);
        Random random = new Random(seed);

        for (int i = 0; i < size; i++) {
            String id = "PD" + String.format("%05d", i);
            String name = "Product " + i;
            String brand = BRANDS[random.nextInt(BRANDS.length)];
            double price = 100.0 + random.nextDouble() * 2000.0;
            double rating = 1.0 + random.nextDouble() * 4.0;
            list.add(new Product(id, name, brand, price, rating));
        }

        return list;
    }

    private static boolean compareResults(List<Product> first, List<Product> second) {
        if (first.size() != second.size()) {
            return false;
        }

        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Product product : first) {
            counts.put(product.getId(), counts.getOrDefault(product.getId(), 0) + 1);
        }

        for (Product product : second) {
            Integer count = counts.get(product.getId());
            if (count == null || count == 0) {
                return false;
            }
            counts.put(product.getId(), count - 1);
        }

        return true;
    }

    private static final class BenchmarkResult {
        private final double averageMs;
        private final List<Product> result;

        private BenchmarkResult(double averageMs, List<Product> result) {
            this.averageMs = averageMs;
            this.result = result;
        }
    }

}
