const express = require("express");
const { sequelize } = require("../config/database");
const { Order, OrderItem, Product, CartItem } = require("../models");

const router = express.Router();

// Helper format Order JSON matching Android structure
function mapOrderDto(orderInstance) {
  const plain = orderInstance.get({ plain: true });
  return {
    id: plain.id,
    invoiceNumber: plain.invoiceNumber,
    buyerId: plain.buyerId,
    buyerName: plain.buyerName,
    deliveryMethod: plain.deliveryMethod,
    deliveryAddress: plain.deliveryAddress,
    paymentMethod: plain.paymentMethod,
    voucherCode: plain.voucherCode,
    subtotal: plain.subtotal,
    deliveryFee: plain.deliveryFee,
    discountAmount: plain.discountAmount,
    totalAmount: plain.totalAmount,
    status: plain.status,
    createdAt: Number(plain.createdAtEpoch || Date.now()),
    items: plain.items || [],
  };
}

// GET /api/orders
router.get("/orders", async (_req, res) => {
  try {
    const orders = await Order.findAll({
      include: [{ model: OrderItem, as: "items" }],
      order: [["createdAtEpoch", "DESC"]],
    });
    return res.json(orders.map(mapOrderDto));
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

// GET /api/orders/buyer/:buyerId
router.get("/orders/buyer/:buyerId", async (req, res) => {
  try {
    const orders = await Order.findAll({
      where: { buyerId: Number(req.params.buyerId) },
      include: [{ model: OrderItem, as: "items" }],
      order: [["createdAtEpoch", "DESC"]],
    });
    return res.json(orders.map(mapOrderDto));
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

// GET /api/orders/seller/:sellerId
router.get("/orders/seller/:sellerId", async (req, res) => {
  try {
    const sellerId = Number(req.params.sellerId);
    const matchingItems = await OrderItem.findAll({
      where: { sellerId },
      attributes: ["orderId"],
    });
    const orderIds = [...new Set(matchingItems.map((i) => i.orderId))];
    if (orderIds.length === 0) return res.json([]);

    const orders = await Order.findAll({
      where: { id: orderIds },
      include: [{ model: OrderItem, as: "items" }],
      order: [["createdAtEpoch", "DESC"]],
    });
    return res.json(orders.map(mapOrderDto));
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

// POST /api/orders (Checkout -> MySQL Transaction + Stock Decrement + Cart Clear)
router.post("/orders", async (req, res) => {
  const t = await sequelize.transaction();
  try {
    const {
      buyerId,
      buyerName,
      deliveryMethod,
      deliveryAddress,
      paymentMethod,
      voucherCode,
      items,
    } = req.body;

    if (!Array.isArray(items) || items.length === 0) {
      await t.rollback();
      return res.status(400).json({ message: "Keranjang belanja kosong." });
    }

    const subtotal = items.reduce(
      (acc, it) => acc + Number(it.price) * Number(it.quantity),
      0
    );
    const deliveryFee = deliveryMethod === "AMBIL_HUB" ? 0 : 8000;
    const cleanVoucher = (voucherCode || "").trim().toUpperCase();
    let discountAmount = 0;
    if (cleanVoucher === "PANENPAGI") {
      discountAmount = Math.min(Math.floor(subtotal * 0.2), 25000);
    } else if (cleanVoucher === "HEMATONGKIR") {
      discountAmount = deliveryFee;
    } else if (cleanVoucher === "TANI10") {
      discountAmount = Math.min(10000, Math.floor(subtotal / 2));
    }
    const totalAmount = Math.max(0, subtotal + deliveryFee - discountAmount);

    const now = new Date();
    const ymd = `${now.getFullYear()}${String(now.getMonth() + 1).padStart(
      2,
      "0"
    )}${String(now.getDate()).padStart(2, "0")}`;
    const rand = Math.floor(100 + Math.random() * 900);
    const invoiceNumber = `INV/AF/${ymd}/${rand}`;

    const createdOrder = await Order.create(
      {
        invoiceNumber,
        buyerId: Number(buyerId ?? 0),
        buyerName: buyerName || "Pelanggan Tamu",
        deliveryMethod: deliveryMethod || "KURIR_KILAT",
        deliveryAddress: deliveryAddress || "Jakarta Selatan",
        paymentMethod: paymentMethod || "QRIS Instan",
        voucherCode: discountAmount > 0 ? cleanVoucher : null,
        subtotal,
        deliveryFee,
        discountAmount,
        totalAmount,
        status: "DIPROSES",
        createdAtEpoch: Date.now(),
      },
      { transaction: t }
    );

    const orderItemRows = items.map((it) => ({
      orderId: createdOrder.id,
      productId: Number(it.productId),
      sellerId: Number(it.sellerId),
      sellerName: it.sellerName || "Mitra Tani",
      productName: it.productName || it.name || "Produk Segar",
      unitWeight: it.unitWeight || "500g",
      price: Number(it.price),
      quantity: Number(it.quantity),
      emojiIcon: it.emojiIcon || "🥬",
    }));

    await OrderItem.bulkCreate(orderItemRows, { transaction: t });

    for (const it of items) {
      const prod = await Product.findByPk(Number(it.productId), { transaction: t });
      if (prod) {
        const updatedStock = Math.max(0, prod.stock - Number(it.quantity));
        await prod.update({ stock: updatedStock }, { transaction: t });
      }
    }

    await CartItem.destroy({
      where: { userId: Number(buyerId ?? 0) },
      transaction: t,
    });

    await t.commit();

    const reloaded = await Order.findByPk(createdOrder.id, {
      include: [{ model: OrderItem, as: "items" }],
    });
    return res.status(201).json(mapOrderDto(reloaded));
  } catch (err) {
    await t.rollback();
    return res.status(500).json({ message: err.message });
  }
});

// PATCH /api/orders/:id/status (Seller / Buyer updates DIPROSES -> DIKIRIM -> SELESAI)
router.patch("/orders/:id/status", async (req, res) => {
  try {
    const order = await Order.findByPk(req.params.id, {
      include: [{ model: OrderItem, as: "items" }],
    });
    if (!order) {
      return res.status(404).json({ message: "Pesanan tidak ditemukan." });
    }
    await order.update({ status: req.body.status || order.status });
    return res.json(mapOrderDto(order));
  } catch (err) {
    return res.status(500).json({ message: err.message });
  }
});

module.exports = router;
