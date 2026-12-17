# Database mapping

| Microservice | Database logic | Bang thong qua file SQL goc |
|---|---|---|
| Product Service | football_product_db | categories, brands, products, product_images, product_variants |
| Order Service | football_order_db | carts, cart_items, orders, order_details, payments |
| Inventory Service | football_inventory_db | inventories, inventory_transactions |
| Customer Service | football_customer_db | users, contacts |
| Promotion Service | football_promotion_db | vouchers, voucher_redemptions |

Nguon du lieu ban dau la `shopquanao.sql`. Khi tach database:

- Khong tao khoa ngoai truc tiep giua cac database.
- Luu cac ID tham chieu (userId, variantId, productId, voucherId) ma khong tao FK sang service khac.
- Neu can thong tin tham chieu thi goi RestClient hoac RabbitMQ.
- Cac bang infra (`migrations`, `cache`, `cache_locks`, `sessions`, `jobs`, `job_batches`, `failed_jobs`, `password_reset_tokens`) khong thuoc nghiep vu cac 5 Business Service.
