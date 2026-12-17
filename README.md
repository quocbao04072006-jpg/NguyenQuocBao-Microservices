# Football Store – Spring Boot Microservices

Đồ án quản lý bán hàng quần áo bóng đá bằng 5 Spring Boot Microservices, ReactJS, MySQL và RabbitMQ.

## Microservices

| Service | Port | Database logic | Nghiệp vụ |
|---|---:|---|---|
| Product Service | 8081 | football_product_db hoặc shopquanao gốc | Danh mục, thương hiệu, sản phẩm, ảnh, biến thể |
| Order Service | 8082 | football_order_db | Giỏ hàng, đơn hàng, chi tiết, thanh toán |
| Inventory Service | 8083 | football_inventory_db | Tồn kho, giữ chỗ, nhập/xuất kho |
| Customer Service | 8084 | football_customer_db | Khách hàng, tài khoản, liên hệ |
| Promotion Service | 8085 | football_promotion_db | Voucher và lịch sử sử dụng |

Frontend chạy tại `http://localhost:5173`.

## Công nghệ

- Java 17/21, Spring Boot 3.2
- Spring Web, Validation, Data JPA
- RestClient
- Spring AMQP và RabbitMQ
- ReactJS/Vite/React Router/Axios
- MySQL/MariaDB

## Database gốc

File SQL nguồn: `D:\shopquanao.sql`.

Database hiện tại đang có:

- `shopquanao`: dữ liệu sản phẩm gốc để hiển thị trang.
- `order_db`: bảng đơn hàng hiện tại.
- `football_*_db`: database logic riêng cho 5 Microservices.

Không thay đổi hoặc truy cập chéo bảng dữ liệu gốc. Các ID tham chiếu chỉ được trao đổi bằng DTO/API hoặc Message.

## Khởi động

1. Khởi động MySQL/MariaDB trên cổng 3306.
2. Khởi động RabbitMQ nếu cần test bất đồng bộ.
3. Chạy từng service bằng Maven Wrapper:

```powershell
cd D:\NguyenQuocBao-Microservices\product-service
.\mvnw.cmd spring-boot:run

cd D:\NguyenQuocBao-Microservices\order-service
.\mvnw.cmd spring-boot:run

cd D:\NguyenQuocBao-Microservices
.\product-service\mvnw.cmd -f backend\inventory-service\pom.xml spring-boot:run
.\product-service\mvnw.cmd -f backend\customer-service\pom.xml spring-boot:run
.\product-service\mvnw.cmd -f backend\promotion-service\pom.xml spring-boot:run
```

4. Chạy frontend:

```powershell
cd D:\NguyenQuocBao-Microservices\frontend
npm install
npm run dev
```

Truy cập `http://localhost:5173`.

## RabbitMQ

Cấu hình mặc định:

- Host: `localhost`
- Port: `5672`
- Username: `guest`
- Password: `guest`
- Management: `http://localhost:15672`

Exchange: `football.exchange`

- Queue: `inventory.order.created.queue`
- Routing key: `order.created`
- Queue: `inventory.order.cancelled.queue`
- Routing key: `order.cancelled`

Consumer sử dụng bảng `processed_events` để chống xử lý trùng event.

## Kiểm thử API

Postman collection:

- `Postman_NguyenQuocBao_Microservices.postman_collection.json`

Endpoint chính:

- `GET http://localhost:8081/api/products`
- `GET http://localhost:8081/api/products/search?name=Áo&page=0&size=10`
- `GET http://localhost:8082/api/orders`
- `POST http://localhost:8082/api/orders`
- `POST http://localhost:8082/api/orders/{id}/cancel`
- `GET http://localhost:8083/api/inventory`
- `POST http://localhost:8083/api/inventory/stock-in`
- `GET http://localhost:8084/api/customers`
- `POST http://localhost:8084/api/contacts`
- `GET http://localhost:8085/api/vouchers`
- `POST http://localhost:8085/api/vouchers/validate`

## Kiểm thử

- Maven test từng Spring Boot Service.
- Vitest test frontend.
- `npm run build`.
- Thủ công bằng Postman và RabbitMQ Management UI.

Lưu ý: MySQL và SQL Server không được dùng chung cho toàn bộ implementation. Trong hiện trạng, Order Service đã chuyển sang MySQL `order_db` để phù hợp môi trường XAMPP; SQL Server không bắt buộc nếu dùng MariaDB/MySQL cho đồ án.
