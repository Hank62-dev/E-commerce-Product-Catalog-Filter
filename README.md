# E-commerce Product Catalog Filter System

Hệ thống lưu trữ, tìm kiếm, sắp xếp và lọc đa tiêu chí cho danh mục sản phẩm thương mại điện tử với tập dữ liệu lớn (`N > 100.000` sản phẩm).  
Dự án được thực hiện nhằm giải quyết bài toán tối ưu hóa thời gian thực thi theo hướng **Space-Time Trade-off**, dựa trên kiến trúc **chỉ mục thứ cấp** cho môn học **Cấu trúc dữ liệu và Giải thuật (CSD201)** tại FPT University.

## Thành viên nhóm - Lớp IS2103

- **Đỗ Thành Vinh** - Leader - SE184670
- **Võ Gia Huy** - SE200956
- **Phan Minh Khoa** - SE184484
- **Giảng viên hướng dẫn:** Thầy Nguyễn Hoàng Linh
- **Học kỳ:** SU2026

---

## Ràng buộc kỹ thuật của đồ án

Theo yêu cầu nghiêm ngặt từ giảng viên môn học, nhóm **tuyệt đối không được phép sử dụng bất kỳ thư viện giải thuật hoặc cấu trúc dữ liệu dựng sẵn nào của Java ngoài `ArrayList` và `HashMap`**.

- Không sử dụng các cấu trúc cây có sẵn như `java.util.TreeMap`, `java.util.TreeSet`.
- Không sử dụng các hàm sắp xếp tối ưu sẵn như `Collections.sort()` hay `Arrays.sort()`.
- Toàn bộ cấu trúc dữ liệu cây cân bằng (Balanced Tree), thuật toán sắp xếp chia để trị (QuickSort), và thuật toán tìm giao tập hợp đa tiêu chí (Set Intersection) đều phải **tự lập trình thủ công hoàn toàn từ con số 0**.

---

## Cấu trúc thư mục dự án

```text
src/
├── main/
│   └── Main.java                     # Điểm khởi chạy chương trình (Entry Point)
│
├── model/
│   └── Product.java                  # Lớp khuôn mẫu dữ liệu thực thể (ID, Name, Brand, Price, Rating)
│
├── repository/
│   └── ProductCatalog.java           # Kho lưu trữ tổng (ArrayList) và quản lý các bộ chỉ mục (Indexes)
│
├── service/
│   ├── ProductFilter.java            # Bộ máy xử lý logic các thuật toán tìm kiếm và lọc (Brand, Price, Rating)
│   ├── ProductSorter.java            # Triển khai thuật toán QuickSort tự viết (sắp xếp theo Price, Rating, Name)
│   ├── ProductStorage.java           # Xử lý đọc/ghi file text (.txt) và phân tách chuỗi (Parsing)
│   └── ProductStatistics.java        # Xử lý thuật toán thống kê số liệu tổng quan
│
├── ui/
│   └── MenuUI.java                   # Giao diện điều khiển Console (CLI), nhận input qua Scanner và hiển thị dạng bảng
│
└── util/                             # Nơi chứa cấu trúc dữ liệu và thuật toán tự code 100%
    ├── MyTreeNode.java               # Lớp thực thể nút của cây tự cân bằng
    ├── MyBalancedTree.java           # Cây AVL / Đỏ-đen tự viết để đánh chỉ mục khoảng giá O(log N)
    └── SetIntersectionUtil.java      # Thuật toán tối ưu tìm giao của 2 tập hợp phục vụ lọc kết hợp
```

---

## Chi tiết 14 chức năng và cách thức triển khai giải thuật

### 1. Quản lý danh mục sản phẩm (Inventory Management)

1. **Add Product:** Thêm sản phẩm mới vào `ArrayList` tổng của `ProductCatalog`. Đồng thời, tự động nạp đối tượng vào `HashMap brandIndex` (`O(1)`) và chèn vào cây tự cân bằng `MyBalancedTree` (`O(log N)`) để cập nhật chỉ mục tức thời.
2. **Delete Product:** Xóa sản phẩm khỏi danh sách gốc dựa trên ID, đồng thời loại bỏ tham chiếu liên quan trong `HashMap` hãng và thực hiện thuật toán xóa nút kết hợp cân bằng lại cấu trúc cây `MyBalancedTree`.
3. **Update Product:** Tìm kiếm phần tử theo ID. Nếu thông tin thay đổi liên quan đến `Brand` hoặc `Price`, hệ thống sẽ thực hiện cơ chế xóa index cũ và tái cấu trúc vào vị trí index mới nhằm bảo toàn tính toàn vẹn dữ liệu cho các bộ lọc.
4. **Display Products:** Duyệt xuất và in toàn bộ danh sách sản phẩm hiện tại ra giao diện Console theo định dạng bảng chuẩn hóa trực quan.

### 2. Bộ máy tìm kiếm và lọc nâng cao (Query & Filter Engine)

5. **Search By Name:** Thuật toán tìm kiếm tuyến tính (Linear Search) kết hợp với các phương thức tiền xử lý chuỗi `.contains()` và `.toLowerCase()` để tìm kiếm sản phẩm theo từ khóa gần đúng từ người dùng (`O(N)`).
6. **Filter By Price:** Gọi hàm `rangeQuery(min, max)` trên cấu trúc cây tự cân bằng `MyBalancedTree` nằm ở tầng `util`. Thuật toán duyệt cây có điều kiện (bounded in-order traversal) giúp bốc nhanh tập con thỏa mãn mà không cần quét qua toàn bộ danh sách, đạt độ phức tạp tối ưu `O(log N + K)` với `K` là số phần tử thỏa mãn.
7. **Filter By Rating:** Do thuộc tính Rating không được đánh chỉ mục cây, hệ thống thực hiện quét tuyến tính `O(N)` qua danh sách tổng nhằm thu thập toàn bộ các sản phẩm có số sao lớn hơn hoặc bằng mức tối thiểu được yêu cầu.
8. **Combined Filter (Lọc kết hợp):** Giải quyết câu hỏi nghiên cứu về tối ưu hiệu năng khi lọc đồng thời cả hãng và khoảng giá trên tập dữ liệu lớn:
   - Truy vấn nhanh danh sách thỏa mãn khoảng giá từ cây chỉ mục tự viết để thu hẹp không gian tìm kiếm dữ liệu (`O(log N + K)`).
   - Áp dụng logic lọc tuyến tính theo hãng trên chính tập con thu nhỏ vừa thu được.
   - Phối hợp với lớp công cụ `SetIntersectionUtil` để tìm phần giao bằng `HashMap` phụ trợ, giảm độ phức tạp từ mức lặp lồng nhau `O(N^2)` xuống còn `O(M + N)`.

### 3. Bộ máy sắp xếp dữ liệu (Custom Sorting Engine)

9. **Sort By Price**
10. **Sort By Rating**
11. **Sort By Name**

- Toàn bộ 3 chức năng được xử lý tập trung trong `ProductSorter.java` sử dụng giải thuật **QuickSort** (chia để trị) tự lập trình thủ công.
- Hệ thống triển khai hàm so sánh động `shouldSwap` dựa trên tham số lựa chọn (`criteria`: Price, Rating, Name) và cờ hướng (`ascending`: tăng/giảm dần).
- Đối với sắp xếp theo chuỗi ký tự (Name), hệ thống áp dụng hàm `.compareToIgnoreCase()`.

### 4. Hệ thống thống kê và lưu trữ (Statistics & Storage)

12. **Statistics:** Quét toàn bộ kho dữ liệu hiện hành trên RAM để tính toán và xuất báo cáo nhanh: tổng số lượng mặt hàng, giá trị trung bình (`Average Price`), sản phẩm có giá cao nhất/thấp nhất, và phân bổ tỷ lệ rating sản phẩm.
13. **Save File:** Sử dụng luồng ghi `BufferedWriter` để thực hiện tuần tự hóa dữ liệu thô (`Serialization`). Chuyển đổi mỗi đối tượng `Product` thành một dòng văn bản chuẩn hóa, phân tách thuộc tính bằng ký tự đặc biệt theo format `ID|Name|Brand|Price|Rating`, rồi lưu xuống ổ cứng.
14. **Load File:** Sử dụng `BufferedReader` đọc dữ liệu thô từ file, thực hiện giải tuần tự hóa (`Deserialization`) bằng phương thức tách chuỗi thủ công `.split("\\|")`, kiểm tra lỗi định dạng, ép kiểu dữ liệu tương ứng và nạp ngược lại vào kho lưu trữ tổng cùng hệ thống cây chỉ mục trên RAM.

---

## Hướng dẫn khởi chạy ứng dụng

1. Đảm bảo máy tính đã cài đặt **Java Development Kit (JDK 8 hoặc mới hơn)**.
2. Sao chép thư mục mã nguồn này về máy cục bộ.
3. Mở `Terminal` hoặc `Command Prompt`, di chuyển vào thư mục chứa mã nguồn và thực hiện lệnh biên dịch:

```bash
javac main/Main.java model/Product.java repository/ProductCatalog.java service/*.java ui/MenuUI.java util/*.java
```

4. Sau khi biên dịch thành công, chạy chương trình:

```bash
java main.Main
```

---

**Bản quyền dự án thuộc về Nhóm 9 - Lớp IS2103 - Khoa Kỹ thuật Phần mềm - Đại học FPT TP.HCM.**
