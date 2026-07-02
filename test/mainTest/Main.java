/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mainTest;

import java.util.ArrayList;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * @author Administrator
 */
public class Main {

    // --- 1. LỚP THỰC THỂ PRODUCT GIẢ LẬP ĐỂ PHỤC VỤ THÍ NGHIỆM ---
    static class Product {
        private String id;
        private String name;
        private String brand;
        private double price;
        private double rating;

        public Product(String id, String name, String brand, double price, double rating) {
            this.id = id;
            this.name = name;
            this.brand = brand;
            this.price = price;
            this.rating = rating;
        }

        public String getBrand() { return brand; }
        public double getPrice() { return price; }
    }

    // --- 2. ALGORITHM A: DUYỆT TUẦN TỰ TRÊN ARRAYLIST O(N) ---
    public static ArrayList<Product> filterAlgorithmA(ArrayList<Product> allProducts, String brand, double minPrice, double maxPrice) {
        ArrayList<Product> result = new ArrayList<>();
        for (Product p : allProducts) {
            if (p.getBrand().equalsIgnoreCase(brand) && p.getPrice() >= minPrice && p.getPrice() <= maxPrice) {
                result.add(p);
            }
        }
        return result;
    }

    // --- 3. ALGORITHM B: SỬ DỤNG TREEMAP ĐỂ THU HẸP PHẠM VI O(log N + K) ---
    public static ArrayList<Product> filterAlgorithmB(TreeMap<Double, ArrayList<Product>> priceMap, String brand, double minPrice, double maxPrice) {
        ArrayList<Product> result = new ArrayList<>();
        
        // Dùng subMap của TreeMap để lấy nhanh các sản phẩm trong tầm giá O(log N)
        NavigableMap<Double, ArrayList<Product>> priceSubset = priceMap.subMap(minPrice, true, maxPrice, true);
        
        // Chỉ duyệt tuần tự trên tập con nhỏ này để lọc theo Brand O(K)
        for (ArrayList<Product> list : priceSubset.values()) {
            for (Product p : list) {
                if (p.getBrand().equalsIgnoreCase(brand)) {
                    result.add(p);
                }
            }
        }
        return result;
    }

    // --- 4. HÀM TỰ ĐỘNG SINH DỮ LIỆU ĐỂ THỬ NGHIỆM ---
    private static ArrayList<Product> generateMockData(int size) {
        ArrayList<Product> list = new ArrayList<>();
        String[] brands = {"Apple", "Samsung", "Sony", "Dell", "Asus"};
        for (int i = 0; i < size; i++) {
            String id = "P" + i;
            String name = "Product " + i;
            String brand = brands[(int) (Math.random() * brands.length)];
            double price = 100.0 + (Math.random() * 2000.0); // Giá ngẫu nhiên từ 100 đến 2100
            double rating = 1.0 + (Math.random() * 4.0);
            list.add(new Product(id, name, brand, price, rating));
        }
        return list;
    }

    // --- 5. HÀM MAIN KHỞI CHẠY CUỘC ĐUA HIỆU NĂNG ---
    public static void main(String[] args) {
        // Các kích thước dữ liệu cần đo theo thiết kế Report 3
        int[] dataSizes = {1000, 2000, 3000, 5000, 10000}; 
        
        String searchBrand = "Apple";
        double minPrice = 500.0;
        double maxPrice = 1500.0;

        System.out.println("====================================================");
        System.out.println("   KẾT QUẢ THỰC NGHIỆM ĐO HIỆU NĂNG (BENCHMARK)    ");
        System.out.println("====================================================");
        System.out.printf("%-15s | %-20s | %-20s\n", "Input Size (n)", "Algorithm A (ms)", "Algorithm B (ms)");
        System.out.println("----------------------------------------------------");

        for (int size : dataSizes) {
            // Sinh dữ liệu thô
            ArrayList<Product> mockList = generateMockData(size);
            
            // Cấu trúc lại dữ liệu vào TreeMap phục vụ Algorithm B
            TreeMap<Double, ArrayList<Product>> priceMap = new TreeMap<>();
            for (Product p : mockList) {
                priceMap.putIfAbsent(p.getPrice(), new ArrayList<>());
                priceMap.get(p.getPrice()).add(p);
            }

            // Đo Algorithm A (ArrayList Linear)
            long startTimeA = System.nanoTime();
            filterAlgorithmA(mockList, searchBrand, minPrice, maxPrice);
            long endTimeA = System.nanoTime();
            double durationA = (endTimeA - startTimeA) / 1000000.0; // Quy đổi ra mili-giây (ms)

            // Đo Algorithm B (TreeMap SubMap)
            long startTimeB = System.nanoTime();
            filterAlgorithmB(priceMap, searchBrand, minPrice, maxPrice);
            long endTimeB = System.nanoTime();
            double durationB = (endTimeB - startTimeB) / 1000000.0; // Quy đổi ra mili-giây (ms)

            // In kết quả thô của từng vòng lặp ra màn hình
            System.out.printf("%-15d | %-20.4f | %-20.4f\n", size, durationA, durationB);
        }
        System.out.println("====================================================");
    }
}