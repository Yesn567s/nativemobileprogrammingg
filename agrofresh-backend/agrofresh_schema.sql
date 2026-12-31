-- Referensi Skema MySQL AgroFresh (Otomatis dibuat oleh Sequelize saat `npm start`)
CREATE DATABASE IF NOT EXISTS `agrofresh_db` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `agrofresh_db`;

-- Catatan: Saat Anda menjalankan `npm start` di folder `agrofresh-backend`,
-- Sequelize (`sequelize.sync()`) otomatis membuat seluruh tabel (`users`, `products`,
-- `cart_items`, `orders`, `order_items`) beserta 10 data panen awal Bahasa Indonesia!
