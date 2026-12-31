const express = require("express");
const { Product, CartItem } = require("../models");

const router = express.Router();

// GET /api/products
router.get("/products", async (_req, res) => {
  try {
    const products = await Product.findAll({
      order: [
        ["isFlashDeal", "DESC"],
        ["id", "ASC"],
      ],
    });
    return res.json(products);
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

// GET /api/products/seller/:sellerId
router.get("/products/seller/:sellerId", async (req, res) => {
  try {
    const products = await Product.findAll({
      where: { sellerId: Number(req.params.sellerId) },
      order: [["id", "DESC"]],
    });
    return res.json(products);
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

// POST /api/products (Seller Create Product in MySQL)
router.post("/products", async (req, res) => {
  try {
    const body = req.body;
    if (!body.name || !body.price) {
      return res.status(400).json({ message: "Nama produk dan harga wajib diisi." });
    }
    const created = await Product.create({
      sellerId: body.sellerId,
      sellerName: body.sellerName || "Mitra Tani",
      sellerLocation: body.sellerLocation || "Jawa Barat",
      name: body.name,
      category: body.category || "PANEN_SEGAR",
      badgeLabel:
        body.badgeLabel ||
        (body.category === "OLAHAN_ARTISAN" ? "Artisan" : "Langsung Kebun"),
      harvestInfo: body.harvestInfo || "Segar Hari Ini",
      unitWeight: body.unitWeight || "500g",
      price: Number(body.price),
      originalPrice: body.originalPrice ? Number(body.originalPrice) : null,
      stock: Number(body.stock ?? 25),
      isFlashDeal: Boolean(body.isFlashDeal),
      isFavorite: Boolean(body.isFavorite),
      description: body.description || "",
      imageUrl: body.imageUrl || "",
      emojiIcon: body.emojiIcon || "🥬",
    });
    return res.status(201).json(created);
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

// PUT /api/products/:id (Seller Update Product in MySQL)
router.put("/products/:id", async (req, res) => {
  try {
    const product = await Product.findByPk(req.params.id);
    if (!product) {
      return res.status(404).json({ message: "Produk tidak ditemukan di MySQL." });
    }
    const body = req.body;
    await product.update({
      sellerId: body.sellerId ?? product.sellerId,
      sellerName: body.sellerName ?? product.sellerName,
      sellerLocation: body.sellerLocation ?? product.sellerLocation,
      name: body.name ?? product.name,
      category: body.category ?? product.category,
      badgeLabel: body.badgeLabel ?? product.badgeLabel,
      harvestInfo: body.harvestInfo ?? product.harvestInfo,
      unitWeight: body.unitWeight ?? product.unitWeight,
      price: body.price !== undefined ? Number(body.price) : product.price,
      originalPrice:
        body.originalPrice !== undefined ? body.originalPrice : product.originalPrice,
      stock: body.stock !== undefined ? Number(body.stock) : product.stock,
      isFlashDeal:
        body.isFlashDeal !== undefined ? Boolean(body.isFlashDeal) : product.isFlashDeal,
      isFavorite:
        body.isFavorite !== undefined ? Boolean(body.isFavorite) : product.isFavorite,
      description: body.description ?? product.description,
      imageUrl: body.imageUrl ?? product.imageUrl,
      emojiIcon: body.emojiIcon ?? product.emojiIcon,
    });
    return res.json(product);
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

// PATCH /api/products/:id/favorite
router.patch("/products/:id/favorite", async (req, res) => {
  try {
    const product = await Product.findByPk(req.params.id);
    if (!product) return res.status(404).json({ message: "Produk tidak ditemukan" });
    await product.update({ isFavorite: Boolean(req.body.isFavorite) });
    return res.json(product);
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

// DELETE /api/products/:id (Seller Delete Product in MySQL)
router.delete("/products/:id", async (req, res) => {
  try {
    const id = Number(req.params.id);
    await CartItem.destroy({ where: { productId: id } });
    const deletedCount = await Product.destroy({ where: { id } });
    if (!deletedCount) {
      return res.status(404).json({ message: "Produk tidak ditemukan." });
    }
    return res.json({ deleted: true, id });
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

module.exports = router;
