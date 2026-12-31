const { DataTypes } = require("sequelize");
const { sequelize } = require("../config/database");

const User = sequelize.define(
  "User",
  {
    id: {
      type: DataTypes.INTEGER,
      autoIncrement: true,
      primaryKey: true,
    },
    name: {
      type: DataTypes.STRING(120),
      allowNull: false,
    },
    emailOrPhone: {
      type: DataTypes.STRING(120),
      allowNull: false,
      unique: true,
    },
    password: {
      type: DataTypes.STRING(120),
      allowNull: false,
    },
    role: {
      type: DataTypes.STRING(30), // BUYER, FARMER, ARTISAN
      allowNull: false,
      defaultValue: "BUYER",
    },
    farmOrStoreName: {
      type: DataTypes.STRING(150),
      allowNull: false,
      defaultValue: "",
    },
    location: {
      type: DataTypes.STRING(180),
      allowNull: false,
      defaultValue: "Jakarta Selatan",
    },
    hubName: {
      type: DataTypes.STRING(180),
      allowNull: false,
      defaultValue: "Jakarta Selatan • Farm Hub 1",
    },
    isVerified: {
      type: DataTypes.BOOLEAN,
      allowNull: false,
      defaultValue: true,
    },
    badgeTitle: {
      type: DataTypes.STRING(100),
      allowNull: false,
      defaultValue: "",
    },
    rating: {
      type: DataTypes.DOUBLE,
      allowNull: false,
      defaultValue: 4.9,
    },
    completedOrders: {
      type: DataTypes.INTEGER,
      allowNull: false,
      defaultValue: 0,
    },
  },
  {
    tableName: "users",
    timestamps: true,
  }
);

const Product = sequelize.define(
  "Product",
  {
    id: {
      type: DataTypes.INTEGER,
      autoIncrement: true,
      primaryKey: true,
    },
    sellerId: {
      type: DataTypes.INTEGER,
      allowNull: false,
    },
    sellerName: {
      type: DataTypes.STRING(150),
      allowNull: false,
    },
    sellerLocation: {
      type: DataTypes.STRING(150),
      allowNull: false,
    },
    name: {
      type: DataTypes.STRING(150),
      allowNull: false,
    },
    category: {
      type: DataTypes.STRING(40), // PANEN_SEGAR or OLAHAN_ARTISAN
      allowNull: false,
    },
    badgeLabel: {
      type: DataTypes.STRING(60),
      allowNull: false,
    },
    harvestInfo: {
      type: DataTypes.STRING(100),
      allowNull: false,
    },
    unitWeight: {
      type: DataTypes.STRING(60),
      allowNull: false,
    },
    price: {
      type: DataTypes.INTEGER,
      allowNull: false,
    },
    originalPrice: {
      type: DataTypes.INTEGER,
      allowNull: true,
    },
    stock: {
      type: DataTypes.INTEGER,
      allowNull: false,
      defaultValue: 25,
    },
    isFlashDeal: {
      type: DataTypes.BOOLEAN,
      allowNull: false,
      defaultValue: false,
    },
    isFavorite: {
      type: DataTypes.BOOLEAN,
      allowNull: false,
      defaultValue: false,
    },
    description: {
      type: DataTypes.TEXT,
      allowNull: false,
    },
    imageUrl: {
      type: DataTypes.STRING(500),
      allowNull: false,
      defaultValue: "",
    },
    emojiIcon: {
      type: DataTypes.STRING(20),
      allowNull: false,
      defaultValue: "🥬",
    },
  },
  {
    tableName: "products",
    timestamps: true,
  }
);

const CartItem = sequelize.define(
  "CartItem",
  {
    id: {
      type: DataTypes.INTEGER,
      autoIncrement: true,
      primaryKey: true,
    },
    userId: {
      type: DataTypes.INTEGER, // 0 for Mode Tamu (Guest)
      allowNull: false,
    },
    productId: {
      type: DataTypes.INTEGER,
      allowNull: false,
    },
    quantity: {
      type: DataTypes.INTEGER,
      allowNull: false,
      defaultValue: 1,
    },
  },
  {
    tableName: "cart_items",
    timestamps: true,
  }
);

const Order = sequelize.define(
  "Order",
  {
    id: {
      type: DataTypes.INTEGER,
      autoIncrement: true,
      primaryKey: true,
    },
    invoiceNumber: {
      type: DataTypes.STRING(80),
      allowNull: false,
    },
    buyerId: {
      type: DataTypes.INTEGER,
      allowNull: false,
    },
    buyerName: {
      type: DataTypes.STRING(120),
      allowNull: false,
    },
    deliveryMethod: {
      type: DataTypes.STRING(40), // KURIR_KILAT or AMBIL_HUB
      allowNull: false,
    },
    deliveryAddress: {
      type: DataTypes.STRING(255),
      allowNull: false,
    },
    paymentMethod: {
      type: DataTypes.STRING(60),
      allowNull: false,
    },
    voucherCode: {
      type: DataTypes.STRING(40),
      allowNull: true,
    },
    subtotal: {
      type: DataTypes.INTEGER,
      allowNull: false,
    },
    deliveryFee: {
      type: DataTypes.INTEGER,
      allowNull: false,
    },
    discountAmount: {
      type: DataTypes.INTEGER,
      allowNull: false,
    },
    totalAmount: {
      type: DataTypes.INTEGER,
      allowNull: false,
    },
    status: {
      type: DataTypes.STRING(30), // DIPROSES, DIKIRIM, SELESAI, DIBATALKAN
      allowNull: false,
      defaultValue: "DIPROSES",
    },
    createdAtEpoch: {
      type: DataTypes.BIGINT,
      allowNull: false,
      defaultValue: () => Date.now(),
    },
  },
  {
    tableName: "orders",
    timestamps: true,
  }
);

const OrderItem = sequelize.define(
  "OrderItem",
  {
    id: {
      type: DataTypes.INTEGER,
      autoIncrement: true,
      primaryKey: true,
    },
    orderId: {
      type: DataTypes.INTEGER,
      allowNull: false,
    },
    productId: {
      type: DataTypes.INTEGER,
      allowNull: false,
    },
    sellerId: {
      type: DataTypes.INTEGER,
      allowNull: false,
    },
    sellerName: {
      type: DataTypes.STRING(150),
      allowNull: false,
    },
    productName: {
      type: DataTypes.STRING(150),
      allowNull: false,
    },
    unitWeight: {
      type: DataTypes.STRING(60),
      allowNull: false,
    },
    price: {
      type: DataTypes.INTEGER,
      allowNull: false,
    },
    quantity: {
      type: DataTypes.INTEGER,
      allowNull: false,
    },
    emojiIcon: {
      type: DataTypes.STRING(20),
      allowNull: false,
      defaultValue: "🥬",
    },
  },
  {
    tableName: "order_items",
    timestamps: false,
  }
);

// Sequelize Associations
User.hasMany(Product, { foreignKey: "sellerId", as: "products" });
Product.belongsTo(User, { foreignKey: "sellerId", as: "seller" });

Product.hasMany(CartItem, { foreignKey: "productId", as: "cartEntries" });
CartItem.belongsTo(Product, { foreignKey: "productId", as: "product" });

Order.hasMany(OrderItem, { foreignKey: "orderId", as: "items", onDelete: "CASCADE" });
OrderItem.belongsTo(Order, { foreignKey: "orderId", as: "order" });

module.exports = {
  User,
  Product,
  CartItem,
  Order,
  OrderItem,
};
