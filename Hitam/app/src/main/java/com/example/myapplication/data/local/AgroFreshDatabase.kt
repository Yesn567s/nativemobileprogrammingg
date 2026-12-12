package com.example.myapplication.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        ProductEntity::class,
        CartItemEntity::class,
        OrderEntity::class,
        OrderItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AgroFreshDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: AgroFreshDatabase? = null
        private val dbScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun getInstance(context: Context): AgroFreshDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AgroFreshDatabase::class.java,
                    "agrofresh_indomaret_tani.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                dbScope.launch {
                    seedIfNeeded(instance)
                }
                instance
            }
        }

        suspend fun seedIfNeeded(db: AgroFreshDatabase) {
            val userDao = db.userDao()
            if (userDao.countUsers() > 0) return

            // 1. Seed Akun Demo (Pembeli, Petani, Pengrajin)
            val buyerId = userDao.insertUser(
                UserEntity(
                    name = "Sari Wulandari",
                    emailOrPhone = "sari@agrofresh.id",
                    password = "password123",
                    role = UserRole.BUYER.name,
                    farmOrStoreName = "",
                    location = "Kebayoran Baru, Jakarta Selatan",
                    hubName = "Jakarta Selatan • Farm Hub 1",
                    isVerified = true,
                    badgeTitle = "Pelanggan Setia"
                )
            )

            val pakBambangId = userDao.insertUser(
                UserEntity(
                    name = "Pak Bambang Sutrisno",
                    emailOrPhone = "petani@agrofresh.id",
                    password = "password123",
                    role = UserRole.FARMER.name,
                    farmOrStoreName = "Kebun Pak Bambang",
                    location = "Lembang, Bandung • 142 km",
                    hubName = "Hub Kebun Barat • Lembang",
                    isVerified = true,
                    badgeTitle = "Sertifikasi IndoGAP",
                    rating = 4.9,
                    completedOrders = 1240
                )
            )

            val sukabumiFarmerId = userDao.insertUser(
                UserEntity(
                    name = "Bu Ratna Hidayat",
                    emailOrPhone = "ratna@agrofresh.id",
                    password = "password123",
                    role = UserRole.FARMER.name,
                    farmOrStoreName = "Kebun Hidroponik Sukabumi",
                    location = "Dataran Tinggi Sukabumi • 110 km",
                    hubName = "Hub Kebun Selatan • Sukabumi",
                    isVerified = true,
                    badgeTitle = "Sertifikasi IndoGAP",
                    rating = 4.8,
                    completedOrders = 890
                )
            )

            val artisanBeeId = userDao.insertUser(
                UserEntity(
                    name = "Nusantara Bee",
                    emailOrPhone = "artisan@agrofresh.id",
                    password = "password123",
                    role = UserRole.ARTISAN.name,
                    farmOrStoreName = "Nusantara Bee & Kriya Agro",
                    location = "Subang, Jawa Barat • 128 km",
                    hubName = "Hub Artisan Nusantara",
                    isVerified = true,
                    badgeTitle = "Artisan Tersertifikasi",
                    rating = 4.9,
                    completedOrders = 760
                )
            )

            // 2. Seed Produk Panen Segar & Olahan Artisan (100% Bahasa Indonesia)
            val products = listOf(
                ProductEntity(
                    sellerId = pakBambangId,
                    sellerName = "Kebun Pak Bambang",
                    sellerLocation = "Lembang, Bandung",
                    name = "Tomat Ceri Segar",
                    category = "PANEN_SEGAR",
                    badgeLabel = "Langsung Kebun",
                    harvestInfo = "Hari ini 05:30",
                    unitWeight = "500g",
                    price = 14500,
                    originalPrice = 18000,
                    stock = 42,
                    isFlashDeal = true,
                    description = "Tomat ceri merah manis yang dipetik subuh pukul 05:30 langsung dari kebun dataran tinggi Lembang. Bebas residu pestisida kimia dan dikirim dengan rantai dingin ke pintu rumah Anda.",
                    imageUrl = "https://images.unsplash.com/photo-1546094096-0df4bcaaa337?auto=format&fit=crop&w=600&q=80",
                    emojiIcon = "🍅"
                ),
                ProductEntity(
                    sellerId = artisanBeeId,
                    sellerName = "Nusantara Bee",
                    sellerLocation = "Lembah Subang",
                    name = "Madu Hutan Murni",
                    category = "OLAHAN_ARTISAN",
                    badgeLabel = "Artisan",
                    harvestInfo = "Ekstraksi Dingin",
                    unitWeight = "350ml",
                    price = 68000,
                    originalPrice = 80000,
                    stock = 28,
                    isFlashDeal = true,
                    description = "Madu hutan liar asli yang diekstraksi dingin tanpa pemanasan sehingga enzim alami, serbuk sari, dan antioksidan tetap utuh. Panen lestari bersama kelompok tani hutan.",
                    imageUrl = "https://images.unsplash.com/photo-1587049352847-4a222e784d38?auto=format&fit=crop&w=600&q=80",
                    emojiIcon = "🍯"
                ),
                ProductEntity(
                    sellerId = sukabumiFarmerId,
                    sellerName = "Kebun Hidroponik Sukabumi",
                    sellerLocation = "Dataran Tinggi Sukabumi",
                    name = "Sayur Hidroponik Renyah",
                    category = "PANEN_SEGAR",
                    badgeLabel = "Langsung Kebun",
                    harvestInfo = "Dipetik 05:00 WIB",
                    unitWeight = "250g",
                    price = 12000,
                    originalPrice = 15000,
                    stock = 50,
                    isFlashDeal = true,
                    description = "Paket pakcoy dan selada hidroponik bebas tanah yang dipetik pukul 05:00 pagi dari Dataran Tinggi Sukabumi. Daun ekstra renyah, bersih, dan siap masak atau lalapan.",
                    imageUrl = "https://images.unsplash.com/photo-1540420773420-3366772f4999?auto=format&fit=crop&w=600&q=80",
                    emojiIcon = "🥬"
                ),
                ProductEntity(
                    sellerId = pakBambangId,
                    sellerName = "Kebun Pak Bambang",
                    sellerLocation = "Lembang, Bandung",
                    name = "Jagung Manis Panen Pagi",
                    category = "PANEN_SEGAR",
                    badgeLabel = "Langsung Kebun",
                    harvestInfo = "Panen Krat • Siap Kirim",
                    unitWeight = "1 kg (3-4 tongkol)",
                    price = 16500,
                    originalPrice = 20000,
                    stock = 60,
                    isFlashDeal = false,
                    description = "Jagung manis bulir penuh dari Lembang yang sedang panen raya pagi ini. Sangat cocok untuk sayur asem, sup krim jagung, bakwan jagung, atau jagung bakar keluarga.",
                    imageUrl = "https://images.unsplash.com/photo-1551754655-cd27e38d2076?auto=format&fit=crop&w=600&q=80",
                    emojiIcon = "🌽"
                ),
                ProductEntity(
                    sellerId = pakBambangId,
                    sellerName = "Kebun Pak Bambang",
                    sellerLocation = "Lembang, Bandung",
                    name = "Stroberi Lembang Grade A",
                    category = "PANEN_SEGAR",
                    badgeLabel = "Langsung Kebun",
                    harvestInfo = "Grade A • Baru Dipetik",
                    unitWeight = "250g",
                    price = 29500,
                    originalPrice = 35000,
                    stock = 24,
                    isFlashDeal = true,
                    description = "Stroberi varietas Mencir Grade A ukuran besar dengan perpaduan rasa manis-segar alami. Dipetik saat tingkat kematangan optimal pagi ini.",
                    imageUrl = "https://images.unsplash.com/photo-1464965911861-746a04b4bca6?auto=format&fit=crop&w=600&q=80",
                    emojiIcon = "🍓"
                ),
                ProductEntity(
                    sellerId = sukabumiFarmerId,
                    sellerName = "Kebun Hidroponik Sukabumi",
                    sellerLocation = "Dataran Tinggi Sukabumi",
                    name = "Bayam Hijau Organik",
                    category = "PANEN_SEGAR",
                    badgeLabel = "Organik",
                    harvestInfo = "Hari ini 06:00",
                    unitWeight = "250g",
                    price = 8500,
                    originalPrice = null,
                    stock = 75,
                    isFlashDeal = false,
                    description = "Bayam hijau organik kaya zat besi dan serat, ditanam menggunakan kompos alami tanpa pupuk sintetis. Lembut untuk sayur bening maupun MPASI.",
                    imageUrl = "https://images.unsplash.com/photo-1576045057995-568f588f82fb?auto=format&fit=crop&w=600&q=80",
                    emojiIcon = "🌿"
                ),
                ProductEntity(
                    sellerId = artisanBeeId,
                    sellerName = "Bali Agro-Craft",
                    sellerLocation = "Tabanan, Bali",
                    name = "Minyak Kelapa Murni (VCO)",
                    category = "OLAHAN_ARTISAN",
                    badgeLabel = "Olahan",
                    harvestInfo = "Tanpa Rafinasi",
                    unitWeight = "250ml",
                    price = 42000,
                    originalPrice = null,
                    stock = 35,
                    isFlashDeal = false,
                    description = "Extra Virgin Coconut Oil perasan dingin pertama dari kelapa organik Bali. Aroma kelapa segar lembut, kaya asam laurat untuk tumisan sehat atau konsumsi langsung.",
                    imageUrl = "https://images.unsplash.com/photo-1526947425960-945c6e72858f?auto=format&fit=crop&w=600&q=80",
                    emojiIcon = "🥥"
                ),
                ProductEntity(
                    sellerId = artisanBeeId,
                    sellerName = "Koperasi Kopi Gayo",
                    sellerLocation = "Takengon, Aceh",
                    name = "Kopi Arabika Gayo Sangrai",
                    category = "OLAHAN_ARTISAN",
                    badgeLabel = "Artisan",
                    harvestInfo = "Sangrai Medium",
                    unitWeight = "200g",
                    price = 75000,
                    originalPrice = 85000,
                    stock = 30,
                    isFlashDeal = false,
                    description = "Biji kopi pilihan single-origin dataran tinggi Gayo 1.500 mdpl. Profil rasa gula aren, cokelat hitam, dan rempah lembut dengan tingkat keasaman seimbang.",
                    imageUrl = "https://images.unsplash.com/photo-1559056199-641a0ac8b55e?auto=format&fit=crop&w=600&q=80",
                    emojiIcon = "☕"
                ),
                ProductEntity(
                    sellerId = artisanBeeId,
                    sellerName = "Lampung Treats",
                    sellerLocation = "Pesawaran, Lampung",
                    name = "Keripik Pisang Garam Laut",
                    category = "OLAHAN_ARTISAN",
                    badgeLabel = "Camilan",
                    harvestInfo = "Minyak Kelapa Alami",
                    unitWeight = "150g",
                    price = 19500,
                    originalPrice = null,
                    stock = 55,
                    isFlashDeal = false,
                    description = "Irisan tipis pisang kepok matang pohon dari petani Lampung, digoreng renyah menggunakan minyak kelapa dan ditaburi garam laut Bali tanpa pengawet.",
                    imageUrl = "https://images.unsplash.com/photo-1621447504864-d8686e12698c?auto=format&fit=crop&w=600&q=80",
                    emojiIcon = "🍌"
                ),
                ProductEntity(
                    sellerId = artisanBeeId,
                    sellerName = "Solo Botanica",
                    sellerLocation = "Karanganyar, Solo",
                    name = "Teh Herbal Serai & Jahe",
                    category = "OLAHAN_ARTISAN",
                    badgeLabel = "Herbal",
                    harvestInfo = "Bebas Kafein",
                    unitWeight = "100g",
                    price = 28000,
                    originalPrice = null,
                    stock = 40,
                    isFlashDeal = false,
                    description = "Racikan serai wangi kering, jahe merah lereng Lawu, dan irisan jeruk nipis. Menghangatkan tubuh, menenangkan pencernaan, dan 100% bebas kafein.",
                    imageUrl = "https://images.unsplash.com/photo-1597481499750-3e6b22637e12?auto=format&fit=crop&w=600&q=80",
                    emojiIcon = "🍵"
                )
            )
            val productDao = db.productDao()
            productDao.insertProducts(products)

            // 3. Seed 1 contoh transaksi awal agar Pembeli & Petani langsung melihat fitur pelacakan pesanan
            val orderDao = db.orderDao()
            val sampleOrderId = orderDao.insertOrder(
                OrderEntity(
                    invoiceNumber = "INV/AF/20261202/101",
                    buyerId = buyerId,
                    buyerName = "Sari Wulandari",
                    deliveryMethod = "KURIR_KILAT",
                    deliveryAddress = "Jl. Senopati No. 18, Kebayoran Baru, Jakarta Selatan",
                    paymentMethod = "QRIS",
                    voucherCode = "PANENPAGI",
                    subtotal = 45500,
                    deliveryFee = 8000,
                    discountAmount = 9100,
                    totalAmount = 44400,
                    status = "DIPROSES",
                    createdAt = System.currentTimeMillis() - 1800_000L
                )
            )
            orderDao.insertOrderItems(
                listOf(
                    OrderItemEntity(
                        orderId = sampleOrderId,
                        productId = 1,
                        sellerId = pakBambangId,
                        sellerName = "Kebun Pak Bambang",
                        productName = "Tomat Ceri Segar",
                        unitWeight = "500g",
                        price = 14500,
                        quantity = 2,
                        emojiIcon = "🍅"
                    ),
                    OrderItemEntity(
                        orderId = sampleOrderId,
                        productId = 4,
                        sellerId = pakBambangId,
                        sellerName = "Kebun Pak Bambang",
                        productName = "Jagung Manis Panen Pagi",
                        unitWeight = "1 kg (3-4 tongkol)",
                        price = 16500,
                        quantity = 1,
                        emojiIcon = "🌽"
                    )
                )
            )

            // Seed 3 item awal di keranjang pembeli & tamu agar badge keranjang sesuai tampilan Indomaret/AgroFresh
            val cartDao = db.cartDao()
            cartDao.insertCartItem(CartItemEntity(userId = buyerId, productId = 1, quantity = 1))
            cartDao.insertCartItem(CartItemEntity(userId = buyerId, productId = 2, quantity = 1))
            cartDao.insertCartItem(CartItemEntity(userId = buyerId, productId = 7, quantity = 1))

            cartDao.insertCartItem(CartItemEntity(userId = 0L, productId = 1, quantity = 1))
            cartDao.insertCartItem(CartItemEntity(userId = 0L, productId = 3, quantity = 2))
        }
    }
}
