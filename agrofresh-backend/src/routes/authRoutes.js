const express = require("express");
const { Op, fn, col, where } = require("sequelize");
const { User, CartItem } = require("../models");

const router = express.Router();

// Helper: merge guest cart (userId = 0) into logged-in user
async function mergeGuestCart(targetUserId) {
  const guestItems = await CartItem.findAll({ where: { userId: 0 } });
  for (const g of guestItems) {
    const existing = await CartItem.findOne({
      where: { userId: targetUserId, productId: g.productId },
    });
    if (existing) {
      await existing.update({ quantity: existing.quantity + g.quantity });
    } else {
      await CartItem.create({
        userId: targetUserId,
        productId: g.productId,
        quantity: g.quantity,
      });
    }
  }
  if (guestItems.length > 0) {
    await CartItem.destroy({ where: { userId: 0 } });
  }
}

// POST /api/auth/login
router.post("/auth/login", async (req, res) => {
  try {
    const { emailOrPhone, password } = req.body;
    const cleanInput = (emailOrPhone || "").trim().toLowerCase();
    if (!cleanInput || !password) {
      return res
        .status(400)
        .json({ message: "Email/No. HP dan kata sandi wajib diisi." });
    }

    const user = await User.findOne({
      where: {
        [Op.and]: [
          where(fn("LOWER", col("emailOrPhone")), cleanInput),
          { password },
        ],
      },
    });

    if (!user) {
      return res
        .status(401)
        .json({ message: "Email/No. HP atau kata sandi tidak ditemukan di MySQL." });
    }

    await mergeGuestCart(user.id);
    return res.json(user);
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

// POST /api/auth/register
router.post("/auth/register", async (req, res) => {
  try {
    const { name, emailOrPhone, password, role, farmOrStoreName, location } = req.body;
    const cleanEmail = (emailOrPhone || "").trim();
    if (!name || !cleanEmail || !password || password.length < 6) {
      return res.status(400).json({
        message: "Lengkapi semua kolom dan gunakan kata sandi minimal 6 karakter.",
      });
    }

    const duplicate = await User.findOne({
      where: where(fn("LOWER", col("emailOrPhone")), cleanEmail.toLowerCase()),
    });
    if (duplicate) {
      return res.status(409).json({
        message: "Email atau nomor HP tersebut sudah terdaftar di database AgroFresh.",
      });
    }

    const normalizedRole = (role || "BUYER").toUpperCase();
    const cleanName = name.trim();
    const cleanLoc = (location || "").trim() || "Jakarta Selatan";

    let defaultStore = "";
    let badge = "Pelanggan Terdaftar";
    if (normalizedRole === "FARMER") {
      defaultStore = (farmOrStoreName || "").trim() || `Kebun ${cleanName}`;
      badge = "Sertifikasi IndoGAP";
    } else if (normalizedRole === "ARTISAN") {
      defaultStore = (farmOrStoreName || "").trim() || `Kriya ${cleanName}`;
      badge = "Artisan Tersertifikasi";
    }

    const created = await User.create({
      name: cleanName,
      emailOrPhone: cleanEmail,
      password,
      role: normalizedRole,
      farmOrStoreName: defaultStore,
      location: cleanLoc,
      hubName:
        normalizedRole === "BUYER"
          ? "Jakarta Selatan • Farm Hub 1"
          : `Hub Mitra • ${cleanLoc}`,
      isVerified: true,
      badgeTitle: badge,
      rating: 5.0,
      completedOrders: 0,
    });

    await mergeGuestCart(created.id);
    return res.status(201).json(created);
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

// GET /api/users
router.get("/users", async (_req, res) => {
  try {
    const users = await User.findAll({ order: [["id", "ASC"]] });
    return res.json(users);
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

// GET /api/users/sellers
router.get("/users/sellers", async (_req, res) => {
  try {
    const sellers = await User.findAll({
      where: { role: { [Op.in]: ["FARMER", "ARTISAN"] } },
      order: [["rating", "DESC"]],
    });
    return res.json(sellers);
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

// GET /api/users/:id
router.get("/users/:id", async (req, res) => {
  try {
    const user = await User.findByPk(req.params.id);
    if (!user) return res.status(404).json({ message: "Pengguna tidak ditemukan" });
    return res.json(user);
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

module.exports = router;
