# Kế hoạch kiểm thử Stage 7

## CRUD

- Category, Brand, Product, Product Image, Variant.
- Inventory và Inventory Transaction.
- Customer và Contact.
- Order và Order Detail.
- Payment.
- Voucher và Voucher Redemption.

## Technical

1. Khởi động 5 Microservices.
2. Kết nối MySQL từng database logic.
3. Frontend kết nối 8081–8085.
4. Order Service gọi RestClient.
5. RabbitMQ producer và inventory consumer.
6. Consumer tạm dừng và khôi phục.
7. Gửi nhiều message và kiểm tra processed_events.
8. Kiểm tra validation và exception response.

## Business

1. Đặt hàng thành công.
2. Sản phẩm không hoạt động.
3. Vượt tồn kho.
4. Voucher hợp lệ.
5. Voucher hết hạn.
6. Voucher hết lượt.
7. Hủy đơn hợp lệ.
8. Không hoàn kho trùng lặp.
9. Tổng tiền sau giảm giá.
10. Trạng thái thanh toán không được cập nhật sau hủy.
