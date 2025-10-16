
# Mini Java ORM & MVC Framework (Servlet-based)

Framework ORM + MVC lightweight tự phát triển trên nền **Java Servlet**, hoạt động tương tự **Spring MVC + Hibernate** nhưng tinh gọn hơn, thích hợp cho microservice, e-commerce backend hoặc ứng dụng nội bộ.

---

## Môi trường sử dụng

| Thành phần | Phiên bản / Công nghệ |
|-------------|------------------------|
| Java JDK | 17 |
| Apache Tomcat | 8.0.16 |
| CSDL chính | MySQL (JDBC) |
| CSDL phụ | MongoDB (Document Store) |
| ORM Layer | Custom Reflection-Based ORM |
| View Layer | JSP / JSON Response |

Ghi chú:  
- Thông tin tên database được định nghĩa bên trong 2 lớp:
  - `MySqlHelper` → chứa URL và DB name cho MySQL.
  - `MongoDBHelper` → chứa URL và DB name cho MongoDB.  
  Người dùng có thể mở trực tiếp hai lớp này để xem chi tiết cấu hình kết nối.

---

## Mục lục
1. Tổng quan kiến trúc
2. Luồng hoạt động tổng thể
3. Cấu trúc module ORM
4. Thành phần ORM chi tiết
5. Annotation định nghĩa entity
6. Annotation Definitions (ORM + MVC)
7. Hệ thống Routing & MVC Servlet
8. Các nguyên lý thiết kế áp dụng
9. Gợi ý mở rộng Enterprise
10. Mã nguồn đính kèm

---

## Tổng quan kiến trúc

Framework gồm 2 tầng chính:

### ORM Lightweight Engine
- Tự động sinh câu lệnh SQL (Insert/Update/Delete/Select) từ metadata.  
- Cache reflection để giảm chi phí CPU.  
- Ánh xạ dữ liệu ResultSet → entity bằng `EntityMapper`.  
- Không phụ thuộc framework bên ngoài.

### MVC Dispatcher Framework
- Hoạt động theo mô hình Front Controller Pattern.  
- Annotation-based routing: `@GetMapping`, `@PostMapping`, ...  
- Hỗ trợ Dependency Injection thông qua `@Autowired`.  
- Có thể render view qua JSP hoặc trả JSON response.

---

## Luồng hoạt động tổng thể

Từ khi khởi động Tomcat đến khi trả về Response:

```
[1] Tomcat khởi chạy ứng dụng web
     ↓
[2] MiniContextLoaderListener được gọi
     → Quét package -> phát hiện @Controller, @Service, @Component
     → Tạo bean singleton và tiêm dependency (@Autowired)
     → Xây dựng RouterRegistry (ánh xạ URL → method Controller)
     → Lưu RouterRegistry vào ServletContext

[3] FrontServlet.init()
     → Lấy RouterRegistry từ ServletContext
     → Chuẩn bị sẵn cho request dispatching

[4] Khi có request (VD: GET /nft/detail?id=5)
     → FrontServlet.service() được kích hoạt
     → Tìm Route phù hợp trong RouterRegistry
     → Tạo HandlerInvoker gọi method controller qua reflection
     → Mapping tham số (HttpServletRequest, @RequestParam, @PathVariable, ...)

[5] Controller gọi xuống Repository
     → Repository sử dụng MetadataCache → SqlBuilder → PreparedStatement
     → Query DB qua MySQL (hoặc MongoDB nếu module NoSQL)

[6] EntityMapper ánh xạ ResultSet → Entity Java

[7] Kết quả trả về Controller
     → Nếu @RestController → serialize JSON
     → Nếu @Controller → forward JSP View

[8] Tomcat gửi Response đến client
```

Tổng thể tương đương pipeline của Spring MVC + Spring Data:
```
Tomcat → ContextLoaderListener → FrontServlet → RouterRegistry → Controller
         ↓
       Repository → SqlBuilder / QueryBuilder → JDBC / MongoDB → EntityMapper
         ↓
       Response (JSP / JSON)
```

---

## Cấu trúc module ORM

```
com.t2404e.nftservlet.repository
├── BaseRepository.java
├── builder/
│   ├── SqlBuilder.java
│   ├── QueryBuilder.java
├── mapper/
│   └── EntityMapper.java
├── metadata/
│   ├── EntityMetadata.java
│   ├── EntityMetadataFactory.java
│   └── MetadataCache.java
```

---

## Thành phần ORM chi tiết

### EntityMetadata & MetadataCache
- `EntityMetadata` là record immutable, lưu table name, cột, field insertable/updatable.  
- Sinh tự động bằng `EntityMetadataFactory` (dùng reflection & annotation).  
- Cache trong `MetadataCache` (ConcurrentHashMap).  

### SqlBuilder (CRUD)
- Sinh câu lệnh SQL tự động: INSERT, UPDATE, DELETE, SELECT.  
- Dựa hoàn toàn trên metadata, tránh hard-code tên bảng/cột.  
- Có thể mở rộng với Dialect (MySQL, PostgreSQL...).  

### QueryBuilder (Dynamic Query)
- Hỗ trợ eq(), like(), between(), gt(), orderBy(), limit()...
- Sinh mệnh đề WHERE an toàn với SQL injection (PreparedStatement).  
- Dùng trong Repository để build query động.

### EntityMapper
- Chuyển đổi ResultSet → Entity qua reflection.  
- Kiểm tra null trước khi set giá trị.  
- Cache Field ↔ Column mapping để tối ưu tốc độ.

### BaseRepository
- Lớp CRUD tổng hợp: save(), update(), findById(), find(QueryBuilder).  
- Kết hợp SqlBuilder + EntityMapper + MetadataCache.  
- Có thể mở rộng thành Repository interface kiểu Spring Data.

---

## Annotation định nghĩa entity

```java
@Table(name = "nft")
public class Nft {
    @Id
    @Column(name = "id")
    private long id;

    @Column(name = "name", updatable = true)
    private String name;

    @Column(name = "price", insertable = true)
    private BigDecimal price;
}
```

Cho phép kiểm soát chi tiết insertable/updatable như Hibernate.  
Mặc định: nếu không có annotation, framework tự động dùng field name làm tên cột.

---

## Annotation Definitions (ORM + MVC)

### ORM Annotations

| Annotation | Mục đích | Ví dụ sử dụng |
|-------------|-----------|---------------|
| `@Table(name="...")` | Gán tên bảng cho entity trong DB. | `@Table(name="users")` |
| `@Column(name="...", insertable=true, updatable=true)` | Gán tên cột trong DB và quyền ghi/chỉnh sửa. | `@Column(name="email", updatable=false)` |
| `@Id` | Đánh dấu khóa chính (Primary Key). | `@Id private long id;` |

Ví dụ:
```java
@Table(name="product")
public class Product {
    @Id
    @Column(name="id")
    private Long id;

    @Column(name="name")
    private String name;

    @Column(name="price")
    private BigDecimal price;
}
```

### MVC Annotations

| Annotation | Mục đích | Ví dụ |
|-------------|----------|--------|
| `@Controller` | Đánh dấu class xử lý request và trả về view (JSP). | `@Controller public class HomeController {}` |
| `@RestController` | Controller trả JSON thay vì JSP. | `@RestController public class ApiController {}` |
| `@RequestMapping("/path")` | Ánh xạ URL chung cho class hoặc method. | `@RequestMapping("/api")` |
| `@GetMapping("/path")` | Xử lý request GET. | `@GetMapping("/users")` |
| `@PostMapping("/path")` | Xử lý request POST. | `@PostMapping("/save")` |
| `@PutMapping("/path")` | Xử lý request PUT (update). | `@PutMapping("/update/{id}")` |
| `@DeleteMapping("/path")` | Xử lý request DELETE. | `@DeleteMapping("/remove/{id}")` |

Ví dụ controller:
```java
@RestController
@RequestMapping("/nft")
public class NftController {
    @GetMapping("/all")
    public List<Nft> getAll() { ... }

    @PostMapping("/add")
    public String addNft(@RequestBody Nft nft) { ... }
}
```

Khi khởi động ứng dụng, `MiniContextLoaderListener` quét toàn bộ package, phát hiện các annotation này, đăng ký route vào `RouterRegistry`, và inject các dependency tự động.

---

## Hệ thống Routing & MVC Servlet

### MiniContextLoaderListener
- Quét tất cả class có annotation: @Controller, @Service, @Component.  
- Tạo instance, inject dependency (@Autowired).  
- Đăng ký route vào RouterRegistry.  
- Gắn RouterRegistry vào ServletContext.

### FrontServlet
- Là điểm vào duy nhất của toàn bộ request.  
- Tìm route, gọi controller qua reflection.  
- Render view hoặc JSON response.

Luồng hoạt động chi tiết:
```
[Client Request]
   ↓
Tomcat → FrontServlet → RouterRegistry.match() → HandlerInvoker.invoke()
   ↓
Controller → Service → Repository → Database (MySQL/MongoDB)
   ↓
EntityMapper → Entity → Response (JSP / JSON)
```

---

## Các nguyên lý thiết kế áp dụng

| Nguyên lý | Ứng dụng |
|------------|-----------|
| SOLID | Tách Repository, Builder, Mapper rõ ràng |
| Front Controller Pattern | Tất cả request qua FrontServlet |
| Dependency Injection | Qua @Autowired trong Listener |
| Reflection Cache | MetadataCache tránh tốn CPU |
| Thread Safety | ConcurrentHashMap cache metadata |
| Convention over Configuration | Table/column map tự động |
| Separation of Concerns | Controller - Service - Repository độc lập |

---

## Gợi ý mở rộng Enterprise

- Thêm RepositoryException, SqlBuildException, MappingException.  
- Logging bằng SLF4J thay System.out.  
- Hỗ trợ BatchInsert, SoftDelete, AuditLog.  
- Tích hợp JUnit5 + H2 test ORM tự động.  
- Hỗ trợ đa cơ sở dữ liệu (MySQL, PostgreSQL, MongoDB).  
- Bổ sung caching lớp EntityMapper hoặc constructor metadata.  

---

## Mã nguồn đính kèm

### ORM Core
- EntityMetadata.java
- EntityMetadataFactory.java
- MetadataCache.java
- EntityMapper.java
- SqlBuilder.java
- QueryBuilder.java
- BaseRepository.java

### MVC Dispatcher
- MiniContextLoaderListener.java
- FrontServlet.java

Sử dụng:  
Triển khai project trên Tomcat 8.0.16, biên dịch bằng JDK 17,  
kết nối MySQL qua JDBC và MongoDB cho NoSQL collection.  
Các chi tiết database (URL, tên DB, credentials) nằm trong:
- MySqlHelper.java
- MongoDBHelper.java
