-- Database quan ly quan ao bong da
-- Import this file in phpMyAdmin: http://localhost/phpmyadmin

CREATE DATABASE IF NOT EXISTS product_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE product_db;

DROP TABLE IF EXISTS product_images;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS brands;
DROP TABLE IF EXISTS categories;

CREATE TABLE categories (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  description VARCHAR(500),
  PRIMARY KEY (id),
  UNIQUE KEY uk_category_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE brands (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  description VARCHAR(500),
  PRIMARY KEY (id),
  UNIQUE KEY uk_brand_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE products (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name VARCHAR(150) NOT NULL,
  price DECIMAL(12,2) NOT NULL,
  quantity INT NOT NULL,
  description VARCHAR(2000),
  active BOOLEAN NOT NULL DEFAULT TRUE,
  category_id BIGINT UNSIGNED,
  brand_id BIGINT UNSIGNED,
  PRIMARY KEY (id),
  CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES categories(id),
  CONSTRAINT fk_product_brand FOREIGN KEY (brand_id) REFERENCES brands(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE product_images (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  product_id BIGINT UNSIGNED NOT NULL,
  image_url VARCHAR(1000) NOT NULL,
  is_primary BOOLEAN NOT NULL DEFAULT FALSE,
  PRIMARY KEY (id),
  CONSTRAINT fk_image_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO categories (name, description) VALUES
('Áo đấu câu lạc bộ', 'Áo thi đấu chính thức của các câu lạc bộ bóng đá'),
('Áo đấu đội tuyển', 'Áo thi đấu của các đội tuyển quốc gia'),
('Áo tập luyện', 'Trang phục tập luyện, warming-up và thể thao'),
('Quần thi đấu', 'Quần thi đấu, quần tập và quần thể thao'),
('Phụ kiện thể thao', 'Balo, tất, găng tay và phụ kiện bóng đá');

INSERT INTO brands (name, description) VALUES
('Nike', 'Thương hiệu thể thao toàn cầu'),
('Adidas', 'Thương hiệu thể thao đến từ Đức'),
('Puma', 'Thương hiệu thể thao đến từ Đức'),
('New Balance', 'Thương hiệu trang phục và giày thể thao'),
('Mizuno', 'Thương hiệu thể thao đến từ Nhật Bản');

INSERT INTO products (name, price, quantity, description, active, category_id, brand_id) VALUES
('Áo đấu Manchester United sân nhà 2025/26', 1890000, 25, 'Áo đỏ sân nhà, form slim fit, chất liệu thấm hút', TRUE, 1, 1),
('Áo đấu Arsenal sân nhà 2025/26', 1790000, 18, 'Áo đỏ trắng truyền thống, phù hợp thi đấu và mặc hằng ngày', TRUE, 1, 2),
('Áo đấu Real Madrid sân nhà 2025/26', 1950000, 20, 'Áo trắng sang trọng, công nghệ DryFit', TRUE, 1, 2),
('Áo đấu PSG sân nhà 2025/26', 1850000, 16, 'Áo xanh than phối đỏ, họa tiết hiện đại', TRUE, 1, 1),
('Áo đấu Liverpool sân nhà 2025/26', 1750000, 22, 'Áo đỏ Liverpool, chất liệu nhẹ và thoáng khí', TRUE, 1, 1),
('Áo đội tuyển Việt Nam đỏ 2025', 1490000, 30, 'Áo đấu đỏ đội tuyển Việt Nam, cổ tròn thể thao', TRUE, 2, 3),
('Áo đội tuyển Đức sân nhà 2025', 1690000, 14, 'Áo trắng thêu biểu tượng, chất liệu mềm', TRUE, 2, 2),
('Áo đội tuyển Brazil vàng 2025', 1690000, 12, 'Áo vàng nổi bật, thiết kế năng động', TRUE, 2, 1),
('Áo đội tuyển Argentina sân nhà 2025', 1750000, 17, 'Áo sọc xanh-trắng nổi tiếng', TRUE, 2, 2),
('Áo training Nike Academy', 790000, 35, 'Áo tập luyện co giãn tốt, thoáng khí', TRUE, 3, 1),
('Áo tập Adidas Tiro 25', 850000, 28, 'Áo tập luyện Tiro phong cách chuyên nghiệp', TRUE, 3, 2),
('Quần thi đấu Nike Elite', 650000, 40, 'Quần thi đấu cao cấp, đàn hồi 4 chiều', TRUE, 4, 1),
('Quần bóng đá Adidas Entrada 22', 590000, 45, 'Quần tập và thi đấu, đường may chắc chắn', TRUE, 4, 2),
('Tất bóng đá Nike Grip', 220000, 60, 'Tất cổ cao chống trượt, hỗ trợ giữ đôi chân', TRUE, 5, 1),
('Găng tay thủ môn Puma Ultra', 890000, 20, 'Găng tay thủ môn đệm chống sốc, bám bóng tốt', TRUE, 5, 3);

INSERT INTO product_images (product_id, image_url, is_primary) VALUES
(1, 'https://images.unsplash.com/photo-1579952363873-27f3bade9f55?auto=format&fit=crop&w=900&q=80', TRUE),
(2, 'https://images.unsplash.com/photo-1522778119026-d647f0596c20?auto=format&fit=crop&w=900&q=80', TRUE),
(3, 'https://images.unsplash.com/photo-1577223625816-7546f13df25d?auto=format&fit=crop&w=900&q=80', TRUE),
(4, 'https://images.unsplash.com/photo-1574629810360-7efbbe195018?auto=format&fit=crop&w=900&q=80', TRUE),
(5, 'https://images.unsplash.com/photo-1553778263-73a83bab9b0c?auto=format&fit=crop&w=900&q=80', TRUE),
(6, 'https://images.unsplash.com/photo-1517466787929-bc90951d0974?auto=format&fit=crop&w=900&q=80', TRUE),
(7, 'https://images.unsplash.com/photo-1560272564-c83b66b1ad12?auto=format&fit=crop&w=900&q=80', TRUE),
(8, 'https://images.unsplash.com/photo-1562077772-3bd90403f7f0?auto=format&fit=crop&w=900&q=80', TRUE),
(9, 'https://images.unsplash.com/photo-1552667466-07770ae110d0?auto=format&fit=crop&w=900&q=80', TRUE),
(10, 'https://images.unsplash.com/photo-1547347298-4074fc3086f0?auto=format&fit=crop&w=900&q=80', TRUE),
(11, 'https://images.unsplash.com/photo-1587385789097-0197a7fbd7b4?auto=format&fit=crop&w=900&q=80', TRUE),
(12, 'https://images.unsplash.com/photo-1575361204480-aadea25e6e68?auto=format&fit=crop&w=900&q=80', TRUE),
(13, 'https://images.unsplash.com/photo-1550819815-7ad5c58bc7fe?auto=format&fit=crop&w=900&q=80', TRUE),
(14, 'https://images.unsplash.com/photo-1589487391730-58f20eb2c308?auto=format&fit=crop&w=900&q=80', TRUE),
(15, 'https://images.unsplash.com/photo-1518605366792-8b6d1f3b2a0b?auto=format&fit=crop&w=900&q=80', TRUE);

SELECT 'categories' AS bang, COUNT(*) AS so_ban_ghi FROM categories
UNION ALL SELECT 'brands', COUNT(*) FROM brands
UNION ALL SELECT 'products', COUNT(*) FROM products
UNION ALL SELECT 'product_images', COUNT(*) FROM product_images;
