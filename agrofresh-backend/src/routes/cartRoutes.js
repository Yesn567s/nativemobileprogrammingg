const express = require("express");
const { CartItem, Product } = require("../models");

const router = express.Router();

// GET /api/cart/:userId
router.get("/cart/:userId", async (req, res) => {
  try {
    const userId = Number(req.params.userId);
    const items = await CartItem.findAll({
      where: { userId },
      order: [["id", "DESC"]],
    });
    return res.json(items);
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

// POST /api/cart/adjust { userId, productId, deltaQty }
router.post("/cart/adjust", async (req, res) => {
  try {
    const userId = Number(req.body.userId ?? 0);
    const productId = Number(req.body.productId);
    const deltaQty = Number(req.body.deltaQty ?? 1);

    const product = await Product.findByPk(productId);
    if (!product) {
      return res.status(404).json({ message: "Produk tidak ditemukan" });
    }

    const existing = await CartItem.findOne({ where: { userId, productId } });
    if (!existing) {
      if (deltaQty > 0 && product.stock > 0) {
        const created = await CartItem.create({
          userId,
          productId,
          quantity: Math.min(deltaQty, product.stock),
        });
        return res.status(201).json(created);
      }
      return res.json({ deleted: true });
    } else {
      const nextQty = existing.quantity + deltaQty;
      if (nextQty <= 0) {
        await existing.destroy();
        return res.json({ deleted: true, id: existing.id });
      }
      const maxStock = Math.max(1, product.stock);
      await existing.update({ quantity: Math.min(nextQty, maxStock) });
      return res.json(existing);
    }
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

// DELETE /api/cart/item/:cartId
router.delete("/cart/item/:cartId", async (req, res) => {
  try {
    await CartItem.destroy({ where: { id: Number(req.params.cartId) } });
    return res.json({ deleted: true });
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

// DELETE /api/cart/user/:userId
router.delete("/cart/user/:userId", async (req, res) => {
  try {
    await CartItem.destroy({ where: { userId: Number(req.params.userId) } });
    return res.json({ cleared: true });
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

module.exports = router;
