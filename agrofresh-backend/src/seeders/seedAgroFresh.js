const { User, Product, CartItem, Order, OrderItem } = require("../models");

async function seedAgroFreshIfNeeded() {
  const existingCount = await User.count();
  if (existingCount > 0) return;

  console.log("🌱 Mengisi data awal Bahasa Indonesia ke MySQL (agrofresh_db)...");

  // 1. Seed Users (IDs 1..4 match Android initial seed)
  const buyer = await User.create({
    name: "Sari Wulandari",
    emailOrPhone: "sari@agrofresh.id",
    password: "password123",
    role: "BUYER",
    farmOrStoreName: "",
    location: "Kebayoran Baru, Jakarta Selatan",
    hubName: "Jakarta Selatan • Farm Hub 1",
    isVerified: true,
    badgeTitle: "Pelanggan Setia",
    rating: 5.0,
    completedOrders: 3,
  });

  const pakBambang = await User.create({
    name: "Pak Bambang Sutrisno",
    emailOrPhone: "petani@agrofresh.id",
    password: "password123",
    role: "FARMER",
    farmOrStoreName: "Kebun Pak Bambang",
    location: "Lembang, Bandung • 142 km",
    hubName: "Hub Kebun Barat • Lembang",
    isVerified: true,
    badgeTitle: "Sertifikasi IndoGAP",
    rating: 4.9,
    completedOrders: 1240,
  });

  const buRatna = await User.create({
    name: "Bu Ratna Hidayat",
    emailOrPhone: "ratna@agrofresh.id",
    password: "password123",
    role: "FARMER",
    farmOrStoreName: "Kebun Hidroponik Sukabumi",
    location: "Dataran Tinggi Sukabumi • 110 km",
    hubName: "Hub Kebun Selatan • Sukabumi",
    isVerified: true,
    badgeTitle: "Sertifikasi IndoGAP",
    rating: 4.8,
    completedOrders: 890,
  });

  const artisanBee = await User.create({
    name: "Nusantara Bee",
    emailOrPhone: "artisan@agrofresh.id",
    password: "password123",
    role: "ARTISAN",
    farmOrStoreName: "Nusantara Bee & Kriya Agro",
    location: "Subang, Jawa Barat • 128 km",
    hubName: "Hub Artisan Nusantara",
    isVerified: true,
    badgeTitle: "Artisan Tersertifikasi",
    rating: 4.9,
    completedOrders: 760,
  });

  // 2. Seed 10 Indonesian Farm & Artisan Products
  const createdProducts = await Product.bulkCreate([
    {
      sellerId: pakBambang.id,
      sellerName: "Kebun Pak Bambang",
      sellerLocation: "Lembang, Bandung",
      name: "Tomat Ceri Segar",
      category: "PANEN_SEGAR",
      badgeLabel: "Langsung Kebun",
      harvestInfo: "Hari ini 05:30",
      unitWeight: "500g",
      price: 14500,
      originalPrice: 18000,
      stock: 42,
      isFlashDeal: true,
      description:
        "Tomat ceri merah manis yang dipetik subuh pukul 05:30 langsung dari kebun dataran tinggi Lembang. Bebas residu pestisida kimia dan dikirim dengan rantai dingin ke pintu rumah Anda.",
      imageUrl:
        "https://images.unsplash.com/photo-1546094096-0df4bcaaa337?auto=format&fit=crop&w=600&q=80",
      emojiIcon: "🍅",
    },
    {
      sellerId: artisanBee.id,
      sellerName: "Nusantara Bee",
      sellerLocation: "Lembah Subang",
      name: "Madu Hutan Murni",
      category: "OLAHAN_ARTISAN",
      badgeLabel: "Artisan",
      harvestInfo: "Ekstraksi Dingin",
      unitWeight: "350ml",
      price: 68000,
      originalPrice: 80000,
      stock: 28,
      isFlashDeal: true,
      description:
        "Madu hutan liar asli yang diekstraksi dingin tanpa pemanasan sehingga enzim alami, serbuk sari, dan antioksidan tetap utuh. Panen lestari bersama kelompok tani hutan.",
      imageUrl:
        "https://images.unsplash.com/photo-1587049352847-4a222e784d38?auto=format&fit=crop&w=600&q=80",
      emojiIcon: "🍯",
    },
    {
      sellerId: buRatna.id,
      sellerName: "Kebun Hidroponik Sukabumi",
      sellerLocation: "Dataran Tinggi Sukabumi",
      name: "Sayur Hidroponik Renyah",
      category: "PANEN_SEGAR",
      badgeLabel: "Langsung Kebun",
      harvestInfo: "Dipetik 05:00 WIB",
      unitWeight: "250g",
      price: 12000,
      originalPrice: 15000,
      stock: 50,
      isFlashDeal: true,
      description:
        "Paket pakcoy dan selada hidroponik bebas tanah yang dipetik pukul 05:00 pagi dari Dataran Tinggi Sukabumi. Daun ekstra renyah, bersih, dan siap masak atau lalapan.",
      imageUrl:
        "https://images.unsplash.com/photo-1540420773420-3366772f4999?auto=format&fit=crop&w=600&q=80",
      emojiIcon: "🥬",
    },
    {
      sellerId: pakBambang.id,
      sellerName: "Kebun Pak Bambang",
      sellerLocation: "Lembang, Bandung",
      name: "Jagung Manis Panen Pagi",
      category: "PANEN_SEGAR",
      badgeLabel: "Langsung Kebun",
      harvestInfo: "Panen Krat • Siap Kirim",
      unitWeight: "1 kg (3-4 tongkol)",
      price: 16500,
      originalPrice: 20000,
      stock: 60,
      isFlashDeal: false,
      description:
        "Jagung manis bulir penuh dari Lembang yang sedang panen raya pagi ini. Sangat cocok untuk sayur asem, sup krim jagung, bakwan jagung, atau jagung bakar keluarga.",
      imageUrl:
        "https://images.unsplash.com/photo-1551754655-cd27e38d2076?auto=format&fit=crop&w=600&q=80",
      emojiIcon: "🌽",
    },
    {
      sellerId: pakBambang.id,
      sellerName: "Kebun Pak Bambang",
      sellerLocation: "Lembang, Bandung",
      name: "Stroberi Lembang Grade A",
      category: "PANEN_SEGAR",
      badgeLabel: "Langsung Kebun",
      harvestInfo: "Grade A • Baru Dipetik",
      unitWeight: "250g",
      price: 29500,
      originalPrice: 35000,
      stock: 24,
      isFlashDeal: true,
      description:
        "Stroberi varietas Mencir Grade A ukuran besar dengan perpaduan rasa manis-segar alami. Dipetik saat tingkat kematangan optimal pagi ini.",
      imageUrl:
        "https://images.unsplash.com/photo-1464965911861-746a04b4bca6?auto=format&fit=crop&w=600&q=80",
      emojiIcon: "🍓",
    },
    {
      sellerId: buRatna.id,
      sellerName: "Kebun Hidroponik Sukabumi",
      sellerLocation: "Dataran Tinggi Sukabumi",
      name: "Bayam Hijau Organik",
      category: "PANEN_SEGAR",
      badgeLabel: "Organik",
      harvestInfo: "Hari ini 06:00",
      unitWeight: "250g",
      price: 8500,
      originalPrice: null,
      stock: 75,
      isFlashDeal: false,
      description:
        "Bayam hijau organik kaya zat besi dan serat, ditanam menggunakan kompos alami tanpa pupuk sintetis. Lembut untuk sayur bening maupun MPASI.",
      imageUrl:
        "https://images.unsplash.com/photo-1576045057995-568f588f82fb?auto=format&fit=crop&w=600&q=80",
      emojiIcon: "🌿",
    },
    {
      sellerId: artisanBee.id,
      sellerName: "Bali Agro-Craft",
      sellerLocation: "Tabanan, Bali",
      name: "Minyak Kelapa Murni (VCO)",
      category: "OLAHAN_ARTISAN",
      badgeLabel: "Olahan",
      harvestInfo: "Tanpa Rafinasi",
      unitWeight: "250ml",
      price: 42000,
      originalPrice: null,
      stock: 35,
      isFlashDeal: false,
      description:
        "Extra Virgin Coconut Oil perasan dingin pertama dari kelapa organik Bali. Aroma kelapa segar lembut, kaya asam laurat untuk tumisan sehat atau konsumsi langsung.",
      imageUrl:
        "https://images.unsplash.com/photo-1526947425960-945c6e72858f?auto=format&fit=crop&w=600&q=80",
      emojiIcon: "🥥",
    },
    {
      sellerId: artisanBee.id,
      sellerName: "Koperasi Kopi Gayo",
      sellerLocation: "Takengon, Aceh",
      name: "Kopi Arabika Gayo Sangrai",
      category: "OLAHAN_ARTISAN",
      badgeLabel: "Artisan",
      harvestInfo: "Sangrai Medium",
      unitWeight: "200g",
      price: 75000,
      originalPrice: 85000,
      stock: 30,
      isFlashDeal: false,
      description:
        "Biji kopi pilihan single-origin dataran tinggi Gayo 1.500 mdpl. Profil rasa gula aren, cokelat hitam, dan rempah lembut dengan tingkat keasaman seimbang.",
      imageUrl:
        "https://images.unsplash.com/photo-1559056199-641a0ac8b55e?auto=format&fit=crop&w=600&q=80",
      emojiIcon: "☕",
    },
    {
      sellerId: artisanBee.id,
      sellerName: "Lampung Treats",
      sellerLocation: "Pesawaran, Lampung",
      name: "Keripik Pisang Garam Laut",
      category: "OLAHAN_ARTISAN",
      badgeLabel: "Camilan",
      harvestInfo: "Minyak Kelapa Alami",
      unitWeight: "150g",
      price: 19500,
      originalPrice: null,
      stock: 55,
      isFlashDeal: false,
      description:
        "Irisan tipis pisang kepok matang pohon dari petani Lampung, digoreng renyah menggunakan minyak kelapa dan ditaburi garam laut Bali tanpa pengawet.",
      imageUrl:
        "https://images.unsplash.com/photo-1621447504864-d8686e12698c?auto=format&fit=crop&w=600&q=80",
      emojiIcon: "🍌",
    },
    {
      sellerId: artisanBee.id,
      sellerName: "Solo Botanica",
      sellerLocation: "Karanganyar, Solo",
      name: "Teh Herbal Serai & Jahe",
      category: "OLAHAN_ARTISAN",
      badgeLabel: "Herbal",
      harvestInfo: "Bebas Kafein",
      unitWeight: "100g",
      price: 28000,
      originalPrice: null,
      stock: 40,
      isFlashDeal: false,
      description:
        "Racikan serai wangi kering, jahe merah lereng Lawu, dan irisan jeruk nipis. Menghangatkan tubuh, menenangkan pencernaan, dan 100% bebas kafein.",
      imageUrl:
        "https://images.unsplash.com/photo-1597481499750-3e6b22637e12?auto=format&fit=crop&w=600&q=80",
      emojiIcon: "🍵",
    },
  ]);

  // 3. Seed Sample Order & OrderItems
  const sampleOrder = await Order.create({
    invoiceNumber: "INV/AF/20261231/101",
    buyerId: buyer.id,
    buyerName: buyer.name,
    deliveryMethod: "KURIR_KILAT",
    deliveryAddress: "Jl. Senopati No. 18, Kebayoran Baru, Jakarta Selatan",
    paymentMethod: "QRIS Instan",
    voucherCode: "PANENPAGI",
    subtotal: 45500,
    deliveryFee: 8000,
    discountAmount: 9100,
    totalAmount: 44400,
    status: "DIPROSES",
    createdAtEpoch: Date.now() - 1800_000,
  });

  await OrderItem.bulkCreate([
    {
      orderId: sampleOrder.id,
      productId: createdProducts[0].id,
      sellerId: pakBambang.id,
      sellerName: "Kebun Pak Bambang",
      productName: "Tomat Ceri Segar",
      unitWeight: "500g",
      price: 14500,
      quantity: 2,
      emojiIcon: "🍅",
    },
    {
      orderId: sampleOrder.id,
      productId: createdProducts[3].id,
      sellerId: pakBambang.id,
      sellerName: "Kebun Pak Bambang",
      productName: "Jagung Manis Panen Pagi",
      unitWeight: "1 kg (3-4 tongkol)",
      price: 16500,
      quantity: 1,
      emojiIcon: "🌽",
    },
  ]);

  // 4. Seed Initial Cart Items
  await CartItem.bulkCreate([
    { userId: buyer.id, productId: createdProducts[0].id, quantity: 1 },
    { userId: buyer.id, productId: createdProducts[1].id, quantity: 1 },
    { userId: buyer.id, productId: createdProducts[6].id, quantity: 1 },
    { userId: 0, productId: createdProducts[0].id, quantity: 1 },
    { userId: 0, productId: createdProducts[2].id, quantity: 2 },
  ]);

  console.log("✅ Seeding MySQL selesai (4 akun, 10 produk, 1 transaksi, keranjang awal).");
}

module.exports = { seedAgroFreshIfNeeded };
