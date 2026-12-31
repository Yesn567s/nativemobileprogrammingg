require("dotenv").config();
const express = require("express");
const cors = require("cors");
const { sequelize, ensureDatabaseExists, dbConfig } = require("./config/database");
const { User, Product, CartItem, Order, OrderItem } = require("./models");
const { seedAgroFreshIfNeeded } = require("./seeders/seedAgroFresh");

const authRoutes = require("./routes/authRoutes");
const productRoutes = require("./routes/productRoutes");
const cartRoutes = require("./routes/cartRoutes");
const orderRoutes = require("./routes/orderRoutes");

const app = express();
const PORT = Number(process.env.PORT || 3000);

app.use(cors());
app.use(express.json());

// Health check
app.get("/api/health", (_req, res) => {
  res.json({
    status: "ok",
    service: "AgroFresh Express + Sequelize + MySQL API",
    database: dbConfig.DB_NAME,
    timestamp: Date.now(),
  });
});

// Bootstrap endpoint for fast Android startup sync
app.get("/api/bootstrap", async (req, res) => {
  try {
    const userId = Number(req.query.userId ?? 0);
    const [users, products, cartItems, orders] = await Promise.all([
      User.findAll({ order: [["id", "ASC"]] }),
      Product.findAll({
        order: [
          ["isFlashDeal", "DESC"],
          ["id", "ASC"],
        ],
      }),
      CartItem.findAll({ where: { userId }, order: [["id", "DESC"]] }),
      Order.findAll({
        include: [{ model: OrderItem, as: "items" }],
        order: [["createdAtEpoch", "DESC"]],
      }),
    ]);

    const mappedOrders = orders.map((o) => {
      const p = o.get({ plain: true });
      return {
        ...p,
        createdAt: Number(p.createdAtEpoch || Date.now()),
      };
    });

    return res.json({
      users,
      products,
      cartItems,
      orders: mappedOrders,
    });
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

// Mount modular routes
app.use("/api", authRoutes);
app.use("/api", productRoutes);
app.use("/api", cartRoutes);
app.use("/api", orderRoutes);

async function startServer() {
  try {
    console.log(
      `🔌 Menghubungkan ke MySQL (${dbConfig.DB_HOST}:${dbConfig.DB_PORT}, DB: ${dbConfig.DB_NAME})...`
    );
    await ensureDatabaseExists();
    await sequelize.authenticate();
    await sequelize.sync();
    await seedAgroFreshIfNeeded();

    app.listen(PORT, "0.0.0.0", () => {
      console.log(`🚀 AgroFresh Backend aktif di http://localhost:${PORT}/api/health`);
      console.log(`📱 URL Android Emulator: http://10.0.2.2:${PORT}/`);
    });
  } catch (error) {
    console.error("❌ Gagal terhubung ke MySQL:", error.message);
    console.error(
      "👉 Pastikan MySQL di XAMPP atau Laragon sudah dinyalakan (Start MySQL di port 3306)!"
    );
    process.exit(1);
  }
}

startServer();
