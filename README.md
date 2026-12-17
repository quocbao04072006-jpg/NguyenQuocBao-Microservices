# NguyenQuocBao Microservices

## Thành viên và đề tài

- Đề tài: Quản lý bán hàng trang phục bóng đá.
- Microservices: Product Service, Order Service.

## Port và database

| Service | Port | Database |
|---|---:|---|
| Product Service | 8081 | MySQL `product_db` |
| Order Service | 8082 | SQL Server `order_db` |
| Frontend | 5173 | Không sử dụng database trực tiếp |
| RabbitMQ | 5672 | RabbitMQ Management: 15672 |

## Công nghệ

- Java 17, Spring Boot 3.2
- Spring Data JPA, Jakarta Validation
- RestClient, Spring AMQP/RabbitMQ
- ReactJS/Vite
- MySQL và SQL Server

## Chức năng

- CRUD danh mục, thương hiệu, sản phẩm, ảnh sản phẩm và đơn hàng.
- DTO, Validation và xử lý lỗi tập trung.
- CORS tập trung.
- Giao tiếp đồng bộ: Order Service gọi Product Service.
- Giao tiếp bất đồng bộ: Order Service phát `order.created`, Product Service tiêu thụ để cập nhật tồn kho.
- Giao diện React danh sách sản phẩm, giỏ hàng và tạo đơn hàng.

## Khởi động

```powershell
cd product-service
.\mvnw.cmd spring-boot:run

cd ..\order-service
.\mvnw.cmd spring-boot:run

cd ..\frontend
npm install
npm run dev
```

## Quy trình nghiệp vụ chính

1. Đặt hàng: frontend gọi Order Service -> RestClient gọi Product Service lấy giá và tồn kho.
2. Order Service lưu đơn hàng và phát JSON event `order.created` qua RabbitMQ.
3. Product Service consumer cập nhật tồn kho.
4. Hủy đơn: Order Service phát `order.cancelled`; Product Service consumer hoàn lại tồn kho.
5. Scheduler quét sản phẩm tồn kho thấp mỗi 3 giờ và ghi cảnh báo log.
