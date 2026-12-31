# AgroFresh Backend (Express + Sequelize + MySQL)

Backend REST API untuk aplikasi Android **AgroFresh Pasar Tani** (`Hitam/`).

## Cara Menjalankan (XAMPP / Laragon)

1. Nyalakan **MySQL** di **XAMPP** atau **Laragon** (default port `3306`, user `root`, password kosong).
2. Buka terminal di folder `agrofresh-backend`:
   ```bash
   npm install
   npm start
   ```
3. Saat `npm start` dijalankan, server akan **otomatis**:
   - Membuat database MySQL `agrofresh_db` jika belum ada (bisa langsung dicek di `http://localhost/phpmyadmin`).
   - Membuat tabel `users`, `products`, `cart_items`, `orders`, dan `order_items` menggunakan **Sequelize ORM**.
   - Mengisi data awal Bahasa Indonesia (akun demo Pembeli/Petani/Artisan & 10 produk panen/artisan).
4. Aplikasi Android di Emulator otomatis terhubung ke `http://10.0.2.2:3000/` (atau ubah IP Server dari menu Profil di dalam aplikasi jika memakai HP fisik).

## Daftar Endpoint Utama
- `GET /api/health` — Cek koneksi server & MySQL
- `GET /api/bootstrap?userId=1` — Sinkronisasi data awal ke Android
- `POST /api/auth/login` & `POST /api/auth/register` — Autentikasi & Registrasi 3 peran
- `GET /api/products`, `POST /api/products`, `PUT /api/products/:id`, `DELETE /api/products/:id` — Katalog & CRUD Dashboard Penjual (Petani/Artisan)
- `GET /api/cart/:userId`, `POST /api/cart/adjust`, `DELETE /api/cart/item/:cartId` — Keranjang Belanja
- `GET /api/orders/buyer/:buyerId`, `GET /api/orders/seller/:sellerId`, `POST /api/orders`, `PATCH /api/orders/:id/status` — Checkout & Pelacakan Pesanan
