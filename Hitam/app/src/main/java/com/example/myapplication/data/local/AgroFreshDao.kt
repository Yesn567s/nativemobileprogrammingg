package com.example.myapplication.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE LOWER(emailOrPhone) = LOWER(:emailOrPhone) AND password = :password LIMIT 1")
    suspend fun login(emailOrPhone: String, password: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(emailOrPhone) = LOWER(:emailOrPhone) LIMIT 1")
    suspend fun findByEmailOrPhone(emailOrPhone: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeUserById(id: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE role IN ('FARMER', 'ARTISAN') ORDER BY rating DESC")
    fun observeAllSellers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUsers(users: List<UserEntity>)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY isFlashDeal DESC, id ASC")
    fun observeAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE sellerId = :sellerId ORDER BY id DESC")
    fun observeProductsBySeller(sellerId: Long): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: Long): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Query("DELETE FROM products")
    suspend fun clearAllProducts()

    @Transaction
    suspend fun replaceAllProducts(products: List<ProductEntity>) {
        clearAllProducts()
        insertProducts(products)
    }

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Delete
    suspend fun deleteProduct(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :productId")
    suspend fun deleteProductById(productId: Long)

    @Query("UPDATE products SET isFavorite = :isFavorite WHERE id = :productId")
    suspend fun setFavorite(productId: Long, isFavorite: Boolean)

    @Query("UPDATE products SET stock = MAX(0, stock - :qty) WHERE id = :productId")
    suspend fun decrementStock(productId: Long, qty: Int)
}

@Dao
interface CartDao {
    @Query(
        """
        SELECT c.id AS cartId, c.userId AS userId, c.quantity AS quantity,
               p.id AS productId, p.sellerId AS sellerId, p.sellerName AS sellerName,
               p.name AS name, p.unitWeight AS unitWeight, p.harvestInfo AS harvestInfo,
               p.price AS price, p.originalPrice AS originalPrice, p.stock AS stock,
               p.imageUrl AS imageUrl, p.emojiIcon AS emojiIcon, p.category AS category
        FROM cart_items c
        INNER JOIN products p ON c.productId = p.id
        WHERE c.userId = :userId
        ORDER BY c.id DESC
        """
    )
    fun observeCartItems(userId: Long): Flow<List<CartItemWithProduct>>

    @Query("SELECT * FROM cart_items WHERE userId = :userId AND productId = :productId LIMIT 1")
    suspend fun getCartItem(userId: Long, productId: Long): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(item: CartItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItems(items: List<CartItemEntity>)

    @Update
    suspend fun updateCartItem(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE id = :cartId")
    suspend fun deleteCartItemById(cartId: Long)

    @Query("DELETE FROM cart_items WHERE userId = :userId")
    suspend fun clearCartForUser(userId: Long)

    @Transaction
    suspend fun replaceCartForUser(userId: Long, items: List<CartItemEntity>) {
        clearCartForUser(userId)
        insertCartItems(items)
    }

    @Query("SELECT * FROM cart_items WHERE userId = 0")
    suspend fun getGuestCartItems(): List<CartItemEntity>
}

data class OrderWithItems(
    @androidx.room.Embedded val order: OrderEntity,
    @androidx.room.Relation(
        parentColumn = "id",
        entityColumn = "orderId"
    )
    val items: List<OrderItemEntity>
)

@Dao
interface OrderDao {
    @Transaction
    @Query("SELECT * FROM orders WHERE buyerId = :buyerId ORDER BY createdAt DESC")
    fun observeOrdersForBuyer(buyerId: Long): Flow<List<OrderWithItems>>

    @Transaction
    @Query(
        """
        SELECT DISTINCT o.* FROM orders o
        INNER JOIN order_items oi ON o.id = oi.orderId
        WHERE oi.sellerId = :sellerId
        ORDER BY o.createdAt DESC
        """
    )
    fun observeOrdersForSeller(sellerId: Long): Flow<List<OrderWithItems>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrders(orders: List<OrderEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(items: List<OrderItemEntity>)

    @Query("DELETE FROM orders")
    suspend fun clearAllOrders()

    @Query("DELETE FROM order_items")
    suspend fun clearAllOrderItems()

    @Query("DELETE FROM order_items WHERE orderId = :orderId")
    suspend fun deleteOrderItemsByOrderId(orderId: Long)

    @Transaction
    suspend fun replaceAllOrders(orders: List<OrderEntity>, items: List<OrderItemEntity>) {
        clearAllOrderItems()
        clearAllOrders()
        insertOrders(orders)
        insertOrderItems(items)
    }

    @Transaction
    suspend fun upsertSingleOrder(order: OrderEntity, items: List<OrderItemEntity>) {
        insertOrder(order)
        deleteOrderItemsByOrderId(order.id)
        insertOrderItems(items)
    }

    @Query("UPDATE orders SET status = :newStatus WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Long, newStatus: String)
}
