# Kiến trúc hệ thống

## Business Microservices

| Microservice | Port | Database | Chức năng |
|---|---:|---|---|
| Product Service | 8081 | MySQL product_db | Danh mục, thương hiệu, sản phẩm, ảnh và tồn kho |
| Order Service | 8082 | SQL Server order_db | Giỏ hàng, đơn hàng, chi tiết đơn và hủy đơn |

Frontend chạy tại port 5173 và không truy cập trực tiếp database.

## Giao tiếp

- Đồng bộ: Order Service -> RestClient -> Product Service.
- Bất đồng bộ: Order Service -> Direct Exchange `football.exchange` -> queue `order.created.queue` -> Product Service.
- Hủy đơn: Order Service -> `order.cancelled.queue` -> Product Service hoàn kho.
- RabbitMQ AMQP port: 5672; Management UI: 15672.

## Quy trình đặt hàng

1. Frontend gửi `CreateOrderRequest`.
2. Order Service gọi Product Service kiểm tra từng sản phẩm, giá và tồn kho.
3. Order Service tính tổng tiền, lưu đơn và đơn hàng chi tiết.
4. Order Service phát `OrderCreatedEvent`.
5. Product Service cập nhật tồn kho.

## Quy trình hủy đơn

1. Order Service kiểm tra trạng thái đơn.
2. Order Service cập nhật trạng thái `CANCELLED`.
3. Order Service phát `OrderCancelledEvent`.
4. Product Service hoàn lại số lượng đã đặt.
