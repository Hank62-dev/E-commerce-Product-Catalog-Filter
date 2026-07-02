# E-commerce Product Catalog Filter - Project Documentation

Tài liệu này mô tả project theo cách dễ đọc cho người mới, nhưng vẫn giữ đủ phần kỹ thuật để hiểu source code đang làm gì, vì sao làm như vậy, và từng file/từng hàm có vai trò gì.

## 1. Project này là gì?

Đây là một ứng dụng quản lý danh mục sản phẩm chạy trên console (CLI).

Mục tiêu của project:
- Lưu danh sách sản phẩm trong bộ nhớ
- Thêm, xóa, cập nhật sản phẩm
- Tìm kiếm theo tên
- Lọc theo giá, rating, và lọc kết hợp
- Sắp xếp theo giá, rating, tên
- Thống kê nhanh dữ liệu
- Lưu và tải dữ liệu từ file text

Project được viết theo hướng chia lớp rõ ràng:
- `model` giữ dữ liệu
- `repository` giữ kho dữ liệu và index
- `service` giữ logic xử lý
- `ui` giữ phần giao diện console
- `utils` giữ các cấu trúc dữ liệu/thuật toán tự viết

## 2. Ý tưởng tổng quan của hệ thống

Luồng hoạt động chính:

1. Khi chạy chương trình, hệ thống đọc dữ liệu mẫu từ file `mockdata.txt`
2. Dữ liệu được nạp vào `ProductCatalog`
3. `ProductCatalog` lưu:
   - danh sách tổng `ArrayList<Product>`
   - index theo ID bằng `HashMap<String, Product>`
   - index theo giá bằng `MyBalancedTree`
4. Người dùng thao tác qua menu console
5. Các service xử lý logic:
   - thêm/xóa/sửa
   - tìm kiếm/lọc/sắp xếp/thống kê
6. Kết quả được in ra bảng bằng `ProductTablePrinter`

## 3. Project đang dùng thuật toán/cấu trúc gì?

- `ArrayList`: lưu danh sách sản phẩm tổng
- `HashMap`: tra cứu theo ID nhanh
- `MyBalancedTree`: cây nhị phân tự cân bằng kiểu AVL, dùng cho lọc theo giá
- `Linear Search`: duyệt tuyến tính khi tìm theo tên, brand, rating
- `Range Query` trên cây AVL: lấy sản phẩm trong khoảng giá
- `Set Intersection`: lấy giao của 2 danh sách trong phần lọc kết hợp phiên bản cũ
- `QuickSort`:
  - trong README nói có, nhưng source hiện tại của `ProductSorter` thực tế đang dùng `List.sort(...)`
  - tức là đang dựa vào sort có sẵn của Java, không phải QuickSort tự cài

Ghi chú quan trọng:
- Project không dùng `TreeMap` trong source chính
- `TreeMap` chỉ xuất hiện trong file test cũ ở `test/mainTest/Main.java`
- Cây chính của project là `MyBalancedTree`, không phải B-Tree, cũng không phải `TreeMap`

## 4. Dữ liệu sản phẩm trông như thế nào?

Class `Product` có 5 thuộc tính:
- `id`
- `name`
- `brand`
- `price`
- `rating`

Ví dụ:

```text
PD00001 | Apple iPhone 15 | Apple | 999.99 | 4.80
```

File lưu dữ liệu cũng dùng format:

```text
ID|Name|Brand|Price|Rating
```

Ví dụ:

```text
PD00001|Apple iPhone 15|Apple|999.99|4.8
PD00002|Samsung Galaxy S24|Samsung|899.5|4.7
```

## 5. Cấu trúc thư mục source

```text
src/
  main/
  model/
  repository/
  service/
  ui/
  utils/

test/
  mainTest/
```

## 6. Mô tả từng file trong source

### 6.1 `src/main/Main.java`

Đây là điểm chạy chính của ứng dụng.

Nhiệm vụ:
- tạo `ProductCatalog`
- load dữ liệu mẫu
- tạo `Scanner`
- khởi tạo các service và UI
- mở menu console

#### Các hàm

##### `public static void main(String[] args)`

Làm các việc sau:
- tạo `ProductCatalog catalog`
- tạo `ProductStorage storage`
- gọi `seedMockData(catalog, storage)`
- tạo `Scanner scanner`
- tạo `ProductService`
- tạo `ProductFilter`
- tạo `ProductCatalogHelper`
- tạo `MenuUI`
- gọi `menuUI.show()`

Ý nghĩa:
- đây là nơi nối tất cả lớp lại với nhau
- giống như điểm khởi động của toàn hệ thống

##### `private static void seedMockData(ProductCatalog catalog, ProductStorage storage)`

Mục đích:
- nạp dữ liệu ban đầu vào catalog để khi mở app là có sản phẩm sẵn

Quy trình:
1. thử load từ `mockdata.txt`
2. nếu rỗng thì thử `src/mockdata.txt`
3. nếu vẫn rỗng thì dùng dữ liệu fallback
4. thêm từng sản phẩm vào `catalog`

##### `private static List<Product> buildFallbackMockData()`

Mục đích:
- tạo dữ liệu mẫu cứng trong code

Khi nào dùng:
- chỉ dùng khi file dữ liệu không đọc được

Ví dụ dữ liệu:
- Apple iPhone 15
- Samsung Galaxy S24
- Dell XPS 13

---

### 6.2 `src/model/Product.java`

Đây là class dữ liệu gốc của mỗi sản phẩm.

Nó chỉ giữ data, không xử lý logic nghiệp vụ.

#### Thuộc tính
- `id`
- `name`
- `brand`
- `price`
- `rating`

#### Các hàm

##### Constructor rỗng `Product()`

Dùng khi cần tạo object trước rồi set từng field sau.

##### Constructor có tham số `Product(String id, String name, String brand, double price, double rating)`

Dùng để tạo sản phẩm đầy đủ ngay từ đầu.

##### Getter/setter

- `getId`, `setId`
- `getName`, `setName`
- `getBrand`, `setBrand`
- `getPrice`, `setPrice`
- `getRating`, `setRating`

Mục đích:
- cho phép đọc và cập nhật dữ liệu sản phẩm

##### `equals(Object obj)`

So sánh 2 `Product` dựa trên `id`.

Ý nghĩa:
- nếu 2 sản phẩm có cùng ID thì được xem là cùng một sản phẩm

##### `hashCode()`

Phục vụ cho `HashMap`, `HashSet`, và các cấu trúc cần hash.

---

### 6.3 `src/repository/IndexStructure.java`

Đây là interface định nghĩa cấu trúc index.

Mục đích:
- chuẩn hóa các thao tác chính:
  - `insert`
  - `remove`
  - `search`

#### Các hàm

##### `void insert(Product product)`

Chèn sản phẩm vào cấu trúc index.

##### `void remove(Product product)`

Xóa sản phẩm khỏi cấu trúc index.

##### `List<Product> search(Object key)`

Tìm kiếm trong index theo khóa.

---

### 6.4 `src/repository/ProductCatalog.java`

Đây là kho dữ liệu trung tâm của hệ thống.

Nó lưu đồng thời:
- danh sách sản phẩm tổng
- map tra cứu theo ID
- cây index theo giá

#### Thuộc tính

##### `private final ArrayList<Product> products`

Danh sách tổng các sản phẩm.

##### `private final HashMap<String, Product> productById`

Dùng để tìm sản phẩm theo ID nhanh hơn `ArrayList`.

##### `private final MyBalancedTree priceIndex`

Cây tự cân bằng để truy vấn theo giá.

#### Các hàm

##### `public MyBalancedTree getPriceIndex()`

Trả về cây index theo giá.

##### `public List<Product> getProducts()`

Trả trực tiếp danh sách nội bộ.

Lưu ý:
- đây là list thật bên trong catalog, không phải bản copy

##### `public List<Product> getAllProducts()`

Trả về một `ArrayList` mới từ danh sách hiện tại.

Ý nghĩa:
- an toàn hơn vì không làm thay đổi list gốc

##### `public Product findById(String id)`

Tìm sản phẩm theo ID qua `HashMap`.

Độ phức tạp trung bình:
- `O(1)`

##### `public boolean addProduct(Product product)`

Thêm sản phẩm mới nếu:
- product không null
- ID không null
- ID chưa tồn tại

Nếu hợp lệ thì gọi `insert(product)`.

##### `public boolean deleteProduct(Product product)`

Xóa sản phẩm nếu:
- product không null
- ID không null
- ID đang tồn tại

Nếu hợp lệ thì gọi `remove(product)`.

##### `public boolean updateProduct(String id, String name, String brand, Double price, Double rating)`

Cập nhật thông tin sản phẩm theo ID.

Quy trình:
1. tìm sản phẩm hiện tại bằng ID
2. xóa nó khỏi map, list, và cây
3. sửa các field được truyền vào
4. chèn lại vào các cấu trúc dữ liệu

Ý nghĩa:
- nếu đổi `price`, cây index phải được cập nhật lại

##### `public void insert(Product product)`

Thêm sản phẩm vào toàn bộ cấu trúc:
- `productById`
- `products`
- `priceIndex`

Nếu ID đã tồn tại:
- xóa bản cũ khỏi list và cây
- thay bằng bản mới

##### `public void remove(Product product)`

Xóa sản phẩm khỏi:
- `productById`
- `products`
- `priceIndex`

##### `public List<Product> search(Object key)`

Hỗ trợ tìm theo ID khi `key` là `String`.

Nếu tìm thấy:
- trả về list chứa đúng 1 sản phẩm

Nếu không:
- trả về list rỗng

---

### 6.5 `src/service/ProductService.java`

Đây là lớp xử lý CRUD bằng console.

Nó chịu trách nhiệm:
- hỏi người dùng input
- validate
- gọi `ProductCatalog`
- in kết quả

#### Thuộc tính
- `catalog`: kho dữ liệu
- `scanner`: đọc input từ bàn phím

#### Các hàm

##### `public ProductService(ProductCatalog catalog, Scanner scanner)`

Khởi tạo service với catalog và input reader.

##### `public void addProduct()`

Luồng thêm sản phẩm:
1. nhập ID
2. kiểm tra format `PD\d{5}`
3. kiểm tra trùng ID
4. nhập tên
5. nhập brand
6. nhập price
7. nhập rating
8. tạo `Product`
9. gọi `catalog.addProduct(product)`

Kiểm tra dữ liệu:
- ID: phải đúng format
- name: 2 đến 128 ký tự, không bắt đầu bằng số
- brand: không rỗng
- price: số dương
- rating: từ 0 đến 5

##### `public void deleteProduct()`

Luồng xóa:
1. nhập ID
2. tìm sản phẩm trong catalog
3. hiển thị chi tiết
4. xác nhận `Y/N`
5. nếu `Y` thì xóa

##### `public void updateProduct()`

Luồng cập nhật:
1. nhập ID
2. kiểm tra tồn tại
3. nhập các field mới
4. field nào trống thì giữ nguyên
5. gọi `catalog.updateProduct(...)`

##### `public List<Product> getAllProducts()`

Trả về toàn bộ sản phẩm trong catalog.

##### `private double readPositiveDouble(String prompt, String errorMessage)`

Đọc số dương từ console.

##### `private double readDoubleInRange(String prompt, String errorMessage, double min, double max)`

Đọc số trong một khoảng cho trước.

##### `private String readOptionalName(String prompt, String currentValue)`

Đọc tên mới, nếu người dùng nhấn Enter thì giữ nguyên.

##### `private String readOptionalBrand(String prompt, String currentValue)`

Đọc brand mới, nếu rỗng thì giữ nguyên.

##### `private Double readOptionalPositiveDouble(String prompt)`

Đọc price mới hoặc trả về `null` nếu bỏ qua.

##### `private Double readOptionalDoubleInRange(String prompt, double min, double max)`

Đọc rating mới hoặc trả về `null` nếu bỏ qua.

##### `public boolean addProductDirectly(Product product)`

Thêm trực tiếp sản phẩm vào catalog, không cần nhập tay.

Dùng nhiều trong phần load file.

Lưu ý:
- hàm này trong source hiện tại bị thụt lề chưa đẹp, nhưng logic vẫn là `return catalog.addProduct(product);`

---

### 6.6 `src/service/ProductFilter.java`

Đây là lớp xử lý các kiểu lọc.

#### Các hàm

##### `public List<Product> filterByName(String name)`

Lọc theo tên bằng cách duyệt toàn bộ danh sách trong catalog.

Nếu `name` rỗng:
- trả toàn bộ danh sách

Nếu có `name`:
- chuyển cả 2 về lowercase
- kiểm tra `contains`

Độ phức tạp:
- `O(N)`

##### `public List<Product> filterByPriceRange(double min, double max)`

Lọc theo giá bằng cây `MyBalancedTree`.

Gọi:

```java
catalog.getPriceIndex().rangeQuery(min, max, matchItem);
```

Độ phức tạp:
- thường gần `O(log N + K)`
- `K` là số phần tử nằm trong khoảng giá

##### `public List<Product> filterByRating(double minRating)`

Duyệt toàn bộ danh sách và lấy sản phẩm có rating >= `minRating`.

##### `public List<Product> filterByBrand(String brand)`

Gọi overload private `filterByBrand(catalog.getProducts(), brand)`.

Mục đích:
- tái sử dụng logic lọc brand cho nhiều nguồn dữ liệu khác nhau

##### `public List<Product> filterByBrandAndPriceRange(String brand, double min, double max)`

Đây là hàm combined filter hiện tại.

Luồng:
1. gọi `filterByPriceRange(min, max)` để lấy tập con theo giá từ cây
2. gọi `filterByBrand(byPrice, brand)` để lọc tiếp theo brand trên tập con đó

Ý nghĩa:
- tối ưu hơn cách cũ
- vì không cần lọc brand trên toàn bộ catalog

##### `private List<Product> filterByBrand(List<Product> products, String brand)`

Lọc brand trên một danh sách bất kỳ.

Nếu `brand` rỗng:
- trả bản copy của list đầu vào

Nếu có brand:
- duyệt tuyến tính
- giữ những sản phẩm có brand chứa chuỗi tìm kiếm

---

### 6.7 `src/service/ProductSorter.java`

Lớp sắp xếp danh sách sản phẩm.

Lưu ý:
- tên hàm có nhắc `quickSort` và `mergeSort`
- nhưng source hiện tại thực tế đang dùng `List.sort(...)` của Java
- tức là phần này không phải QuickSort/merge sort tự cài hoàn toàn

#### Các hàm

##### `public void sortByPrice(List<Product> products)`

Sắp xếp tăng dần theo giá.

##### `public void sortByRating(List<Product> products)`

Sắp xếp giảm dần theo rating.

##### `public void sortByName(List<Product> products)`

Sắp xếp theo tên alphabet, không phân biệt hoa thường.

##### `public void quickSort(List<Product> products)`

Hiện tại chỉ gọi `sortByPrice(products)`.

Ý nghĩa:
- đây giống một wrapper/hàm thay thế tên gọi hơn là QuickSort thật

##### `public void mergeSort(List<Product> products)`

Hiện tại chỉ gọi `sortByName(products)`.

Ý nghĩa:
- cũng là wrapper tương tự

---

### 6.8 `src/service/ProductStatistics.java`

Lớp tính thống kê đơn giản.

#### Các hàm

##### `public int count(List<Product> products)`

Đếm số phần tử trong danh sách.

##### `public double calculateAveragePrice(List<Product> products)`

Tính giá trung bình.

##### `public double calculateAverageRating(List<Product> products)`

Tính rating trung bình.

##### `public Product getMostExpensiveProduct(List<Product> products)`

Tìm sản phẩm đắt nhất.

##### `public Product getCheapestProduct(List<Product> products)`

Tìm sản phẩm rẻ nhất.

---

### 6.9 `src/service/ProductStorage.java`

Lớp đọc/ghi dữ liệu từ file text.

#### Các hàm

##### `public List<Product> load(String filePath)`

Đọc file theo từng dòng.

Mỗi dòng phải có 5 phần ngăn bằng `|`:

```text
ID|Name|Brand|Price|Rating
```

Quy trình:
1. mở file
2. đọc từng dòng
3. split theo `|`
4. nếu không đủ 5 cột thì bỏ qua
5. parse `price` và `rating`
6. tạo `Product`
7. thêm vào list

Nếu file lỗi:
- trả về list đang có, thường là rỗng

##### `public void save(String filePath, List<Product> products)`

Ghi list sản phẩm ra file.

Quy trình:
1. mở file để ghi
2. duyệt từng product
3. ghi thành một dòng `|`-separated
4. xuống dòng

##### `private String safe(String value)`

Nếu value null:
- trả `""`

Nếu không:
- trả chính nó

---

### 6.10 `src/ui/MenuUI.java`

Đây là menu console chính.

#### Thuộc tính
- `productService`
- `productCatalogConsole`
- `scanner`

#### Các hàm

##### `public MenuUI(ProductService productService, ProductCatalogHelper productCatalogConsole, Scanner scanner)`

Khởi tạo UI.

##### `public void show()`

Vòng lặp menu vô hạn.

Luồng:
1. in menu
2. đọc lựa chọn
3. gọi đúng chức năng
4. nếu chọn `0` thì thoát

Map chức năng:
- `1`: add
- `2`: delete
- `3`: update
- `4`: display
- `5`: search by name
- `6`: filter by price
- `7`: filter by rating
- `8`: combined filter
- `9`: sort by price
- `10`: sort by rating
- `11`: sort by name
- `12`: statistics
- `13`: save file
- `14`: load file

##### `private void printMenu()`

In toàn bộ danh sách lựa chọn ra màn hình.

---

### 6.11 `src/ui/helper/ProductCatalogHelper.java`

Đây là lớp trung gian giữa menu và logic xử lý.

Nó giúp UI code gọn hơn.

#### Các hàm

##### `public void showProducts()`

Hiển thị toàn bộ sản phẩm.

##### `public void searchByName()`

Nhập keyword từ console rồi gọi `productFilter.filterByName(...)`.

##### `public void filterByPrice()`

Nhập min/max price rồi gọi `productFilter.filterByPriceRange(...)`.

##### `public void filterByRating()`

Nhập rating tối thiểu rồi lọc.

##### `public void combinedFilter()`

Luồng nhập từ console:
1. nhập brand keyword
2. nhập min price
3. nhập max price
4. gọi overload `combinedFilter(brand, min, max)`
5. in kết quả

##### `public List<Product> combinedFilter(String brand, double min, double max)`

Hàm tiện ích để gọi thẳng logic lọc kết hợp mà không cần input console.

Dùng cho:
- benchmark
- tái sử dụng logic

##### `public void sortByPrice()`

Lấy danh sách sản phẩm, sort tăng dần theo giá, rồi in.

##### `public void sortByRating()`

Lấy danh sách sản phẩm, sort giảm dần theo rating, rồi in.

##### `public void sortByName()`

Lấy danh sách sản phẩm, sort theo tên, rồi in.

##### `public void showStatistics()`

Tính và in:
- tổng số sản phẩm
- giá trung bình
- rating trung bình
- sản phẩm đắt nhất
- sản phẩm rẻ nhất

##### `public void saveToFile()`

Hỏi path file rồi gọi `ProductStorage.save(...)`.

##### `public void loadFromFile()`

Hỏi path file rồi:
1. load dữ liệu
2. thêm từng sản phẩm vào catalog
3. đếm số sản phẩm thêm thành công

##### `private double readDouble(String prompt, String errorMessage)`

Đọc một số double từ console, lặp cho tới khi hợp lệ.

---

### 6.12 `src/ui/helper/ProductTablePrinter.java`

Đây là class in bảng đẹp ra console.

#### Các hằng số
- `ID_WIDTH`
- `NAME_WIDTH`
- `BRAND_WIDTH`
- `PRICE_WIDTH`
- `RATING_WIDTH`

Mục đích:
- canh cột khi in bảng

#### Các hàm

##### `public static void print(String title, List<Product> products)`

In một bảng danh sách sản phẩm.

Nếu list rỗng:
- in dòng `No data`

Nếu có dữ liệu:
- in từng dòng sản phẩm
- in tổng số sản phẩm ở cuối

##### `public static void printSingle(String title, Product product)`

In bảng cho một sản phẩm duy nhất.

##### `private static void printHeader()`

In dòng tiêu đề cột.

##### `private static void printRow(Product product)`

In 1 dòng dữ liệu sản phẩm.

##### `private static void printEmptyRow()`

In dòng thay thế khi không có dữ liệu.

##### `private static void printDivider()`

In đường kẻ bảng.

##### `private static String safe(String value, int maxLength)`

Xử lý null và cắt chuỗi quá dài để không vỡ layout bảng.

---

### 6.13 `src/utils/MyTreeNode.java`

Đây là node của cây AVL tự viết.

#### Thuộc tính
- `value`
- `left`
- `right`
- `height`

#### Các hàm

##### `public MyTreeNode(T value)`

Khởi tạo node với:
- giá trị truyền vào
- `height = 1`

---

### 6.14 `src/utils/MyBalancedTree.java`

Đây là cấu trúc cây chính của project.

Nó là **AVL tree**:
- là balanced binary search tree
- mỗi node có tối đa 2 con
- cây tự cân bằng bằng xoay trái/phải

#### Thuộc tính
- `root`: node gốc

#### Các hàm public

##### `public void insert(Product value)`

Chèn một product vào cây.

Nếu value null:
- bỏ qua

##### `public void remove(Product value)`

Xóa một product khỏi cây.

##### `public List<Product> rangeQuery(double min, double max, List<Product> products)`

Truy vấn tất cả sản phẩm có giá nằm trong khoảng `[min, max]`.

Nếu `min > max`:
- tự đổi chỗ 2 giá trị

#### Các hàm private chính

##### `private MyTreeNode<Product> insert(MyTreeNode<Product> node, Product value)`

Chèn đệ quy vào cây rồi cân bằng lại.

##### `private MyTreeNode<Product> remove(MyTreeNode<Product> node, Product value)`

Xóa đệ quy khỏi cây rồi cân bằng lại.

##### `private void rangeQuery(MyTreeNode<Product> node, double min, double max, List<Product> products)`

Duyệt có điều kiện:
- chỉ đi trái nếu giá hiện tại còn có thể chứa phần tử trong range
- chỉ đi phải nếu còn khả năng có phần tử trong range

Đây là điểm giúp cây nhanh hơn duyệt toàn bộ.

##### `private int compare(Product first, Product second)`

So sánh 2 product:
1. so theo `price`
2. nếu trùng giá thì so theo `id`

Mục đích:
- tránh 2 sản phẩm cùng giá bị xem là trùng node

##### `private int height(MyTreeNode<Product> node)`

Trả về chiều cao node.

##### `private void updateHeight(MyTreeNode<Product> node)`

Cập nhật chiều cao node dựa trên 2 con.

##### `private int balanceFactor(MyTreeNode<Product> node)`

Tính hệ số cân bằng:
- `height(left) - height(right)`

##### `private MyTreeNode<Product> rebalance(MyTreeNode<Product> node)`

Kiểm tra cây có bị lệch không và xoay lại nếu cần.

##### `private MyTreeNode<Product> rotateRight(MyTreeNode<Product> y)`

Xoay phải.

##### `private MyTreeNode<Product> rotateLeft(MyTreeNode<Product> x)`

Xoay trái.

##### `private MyTreeNode<Product> minValueNode(MyTreeNode<Product> node)`

Tìm node nhỏ nhất trong cây con.

Dùng trong trường hợp xóa node có 2 con.

---

### 6.15 `src/utils/SetIntersectionUtil.java`

Đây là utility tìm giao giữa 2 list.

#### Các hàm

##### `public static <T> List<T> intersect(List<T> first, List<T> second)`

Ý tưởng:
- đếm phần tử trong list thứ nhất bằng `HashMap`
- duyệt list thứ hai
- phần tử nào còn count thì đưa vào kết quả

Mục đích:
- lấy giao hai tập hợp hiệu quả hơn so với so sánh lồng nhau

Trong phiên bản hiện tại của `ProductFilter`, hàm này không còn được dùng cho `combinedFilter()` nữa, nhưng vẫn là utility hữu ích.

---

## 7. Mô tả phần test

### 7.1 `test/mainTest/Main.java`

Đây là file benchmark cũ.

Nó không phải source chạy ứng dụng chính.

Mục đích:
- so sánh `ArrayList` linear scan với `TreeMap.subMap(...)`

#### Các phần chính

##### `static class Product`

Class product giả lập riêng cho benchmark, không phải `model.Product`.

##### `filterAlgorithmA(ArrayList<Product> allProducts, String brand, double minPrice, double maxPrice)`

Thuật toán tuyến tính:
- duyệt toàn bộ list
- check brand và price

##### `filterAlgorithmB(TreeMap<Double, ArrayList<Product>> priceMap, String brand, double minPrice, double maxPrice)`

Thuật toán dùng `TreeMap.subMap(...)`:
- lấy đúng đoạn giá trước
- rồi lọc brand trên tập con đó

##### `generateMockData(int size)`

Sinh dữ liệu ngẫu nhiên để benchmark.

##### `main(String[] args)`

Chạy benchmark:
- sinh data nhiều kích thước
- đo thời gian 2 thuật toán
- in bảng kết quả

Lưu ý:
- file này là benchmark cũ
- source chính hiện tại không dùng `TreeMap`

---

### 7.2 `test/mainTest/CombinedFilterBenchmark.java`

Đây là benchmark hiện tại dùng để đo `combinedFilter()` thật của project.

Mục tiêu:
- so sánh `combinedFilter(brand, min, max)` với bản `ArrayList` linear scan tương đương
- xem cây AVL có lợi thế ra sao

#### Các phần chính

##### `main(String[] args)`

Chạy benchmark theo nhiều kích thước dữ liệu:
- 1000
- 2000
- 5000
- 10000
- 20000
- 50000

In ra:
- thời gian trung bình của `combinedFilter`
- thời gian của `ArrayList`
- kết quả có khớp hay không

##### `warmUp(...)`

Chạy trước vài vòng để JVM JIT tối ưu code.

##### `measureCombinedFilter(...)`

Đo thời gian gọi trực tiếp:

```java
helper.combinedFilter(brandKeyword, minPrice, maxPrice)
```

##### `measureArrayList(...)`

Đo thời gian bản linear scan.

##### `buildHelper(...)`

Tạo `ProductCatalog`, nạp product, rồi tạo `ProductCatalogHelper` để benchmark có thể gọi đúng method của source.

##### `combinedFilterWithArrayList(...)`

Bản so sánh tuyến tính:
- duyệt từng product
- check brand
- check price
- add nếu đúng

##### `containsIgnoreCase(...)`

So khớp brand không phân biệt hoa thường.

##### `generateMockData(int size, long seed)`

Sinh dữ liệu giả lập có seed cố định để kết quả ổn định hơn.

##### `compareResults(...)`

So sánh 2 list kết quả xem có cùng tập phần tử không.

##### `BenchmarkResult`

Lưu:
- `averageMs`
- `result`

---

## 8. Flow hoạt động từ khi mở app đến khi lọc sản phẩm

Ví dụ người dùng chọn `Combined filter`:

1. `MenuUI.show()` nhận lựa chọn `8`
2. gọi `ProductCatalogHelper.combinedFilter()`
3. hàm này đọc:
   - brand
   - min price
   - max price
4. gọi `ProductFilter.filterByBrandAndPriceRange(...)`
5. `ProductFilter`:
   - gọi `filterByPriceRange(...)`
   - cây AVL trả ra các product nằm trong khoảng giá
   - tiếp tục lọc brand trên tập con này
6. `ProductTablePrinter` in kết quả ra console

## 9. Ví dụ dễ hiểu

Giả sử có 5 sản phẩm:

```text
1. Apple iPhone 15   - Apple   - 999.99
2. Samsung S24       - Samsung - 899.50
3. Sony WH-1000XM5   - Sony    - 349.00
4. Dell XPS 13       - Dell    - 1299.00
5. HP Pavilion 15    - HP      - 749.00
```

Nếu lọc:
- brand = `Dell`
- min = `500`
- max = `1500`

Thì kết quả là:
- Dell XPS 13

Vì:
- giá nằm trong khoảng
- brand chứa `Dell`

Nếu lọc:
- brand = `a`
- min = `500`
- max = `1500`

Thì kết quả là các sản phẩm có brand chứa chữ `a` và giá nằm trong khoảng đó.

## 10. Điểm cần nhớ khi đọc code

- `ProductCatalog` là nơi giữ dữ liệu thật
- `ProductFilter` là nơi có logic lọc
- `MyBalancedTree` là cấu trúc index theo giá
- `MenuUI` chỉ lo menu và điều phối
- `ProductCatalogHelper` là lớp tiện ích cho UI
- `ProductStorage` lo load/save file
- `ProductTablePrinter` chỉ lo format hiển thị

## 11. Kết luận ngắn

Project này là một hệ thống catalog sản phẩm chạy console, tổ chức theo mô hình nhiều lớp rõ ràng. Điểm kỹ thuật nổi bật là:
- lưu dữ liệu tổng bằng `ArrayList`
- tìm theo ID bằng `HashMap`
- lọc theo giá bằng `AVL tree`
- lọc kết hợp bằng cách tận dụng tập con từ cây rồi mới lọc brand

Nếu xem theo góc độ cấu trúc dữ liệu:
- đây không phải project dùng `TreeMap`
- cũng không phải B-Tree
- mà là hệ thống dùng **balanced binary search tree kiểu AVL** để tối ưu truy vấn giá

