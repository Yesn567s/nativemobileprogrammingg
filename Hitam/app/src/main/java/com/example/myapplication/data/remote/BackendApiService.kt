package com.example.myapplication.data.remote

import com.example.myapplication.data.local.CartItemEntity
import com.example.myapplication.data.local.OrderEntity
import com.example.myapplication.data.local.OrderItemEntity
import com.example.myapplication.data.local.ProductEntity
import com.example.myapplication.data.local.SessionState
import com.example.myapplication.data.local.UserEntity
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class HealthResponseDto(
    val status: String? = null,
    val service: String? = null,
    val database: String? = null
)

data class ApiErrorDto(
    val message: String? = null
)

data class LoginRequestDto(
    val emailOrPhone: String,
    val password: String
)

data class RegisterRequestDto(
    val name: String,
    val emailOrPhone: String,
    val password: String,
    val role: String,
    val farmOrStoreName: String,
    val location: String
)

data class FavoriteUpdateDto(
    val isFavorite: Boolean
)

data class CartAdjustRequestDto(
    val userId: Long,
    val productId: Long,
    val deltaQty: Int
)

data class CreateOrderItemDto(
    val productId: Long,
    val sellerId: Long,
    val sellerName: String,
    val productName: String,
    val unitWeight: String,
    val price: Int,
    val quantity: Int,
    val emojiIcon: String
)

data class CreateOrderRequestDto(
    val buyerId: Long,
    val buyerName: String,
    val deliveryMethod: String,
    val deliveryAddress: String,
    val paymentMethod: String,
    val voucherCode: String?,
    val items: List<CreateOrderItemDto>
)

data class StatusUpdateDto(
    val status: String
)

data class RemoteOrderDto(
    val id: Long,
    val invoiceNumber: String,
    val buyerId: Long,
    val buyerName: String,
    val deliveryMethod: String,
    val deliveryAddress: String,
    val paymentMethod: String,
    val voucherCode: String?,
    val subtotal: Int,
    val deliveryFee: Int,
    val discountAmount: Int,
    val totalAmount: Int,
    val status: String,
    val createdAt: Long,
    val items: List<OrderItemEntity> = emptyList()
) {
    fun toOrderEntity(): OrderEntity = OrderEntity(
        id = id,
        invoiceNumber = invoiceNumber,
        buyerId = buyerId,
        buyerName = buyerName,
        deliveryMethod = deliveryMethod,
        deliveryAddress = deliveryAddress,
        paymentMethod = paymentMethod,
        voucherCode = voucherCode,
        subtotal = subtotal,
        deliveryFee = deliveryFee,
        discountAmount = discountAmount,
        totalAmount = totalAmount,
        status = status,
        createdAt = createdAt
    )
}

data class BootstrapResponseDto(
    val users: List<UserEntity> = emptyList(),
    val products: List<ProductEntity> = emptyList(),
    val cartItems: List<CartItemEntity> = emptyList(),
    val orders: List<RemoteOrderDto> = emptyList()
)

interface BackendApiService {
    @GET("api/health")
    suspend fun checkHealth(): Response<HealthResponseDto>

    @GET("api/bootstrap")
    suspend fun bootstrap(@Query("userId") userId: Long): Response<BootstrapResponseDto>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<UserEntity>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequestDto): Response<UserEntity>

    @GET("api/products")
    suspend fun getAllProducts(): Response<List<ProductEntity>>

    @POST("api/products")
    suspend fun createProduct(@Body product: ProductEntity): Response<ProductEntity>

    @PUT("api/products/{id}")
    suspend fun updateProduct(
        @Path("id") id: Long,
        @Body product: ProductEntity
    ): Response<ProductEntity>

    @PATCH("api/products/{id}/favorite")
    suspend fun toggleFavorite(
        @Path("id") id: Long,
        @Body request: FavoriteUpdateDto
    ): Response<ProductEntity>

    @DELETE("api/products/{id}")
    suspend fun deleteProduct(@Path("id") id: Long): Response<Map<String, Any>>

    @GET("api/cart/{userId}")
    suspend fun getCart(@Path("userId") userId: Long): Response<List<CartItemEntity>>

    @POST("api/cart/adjust")
    suspend fun adjustCart(@Body request: CartAdjustRequestDto): Response<Map<String, Any>>

    @DELETE("api/cart/item/{cartId}")
    suspend fun removeCartItem(@Path("cartId") cartId: Long): Response<Map<String, Any>>

    @POST("api/orders")
    suspend fun placeOrder(@Body request: CreateOrderRequestDto): Response<RemoteOrderDto>

    @PATCH("api/orders/{id}/status")
    suspend fun updateOrderStatus(
        @Path("id") id: Long,
        @Body request: StatusUpdateDto
    ): Response<RemoteOrderDto>

    companion object {
        fun create(baseUrlProvider: () -> String): BackendApiService {
            val dynamicBaseUrlInterceptor = Interceptor { chain ->
                val original = chain.request()
                val targetBase = baseUrlProvider().toHttpUrlOrNull()
                val updatedRequest = if (targetBase != null) {
                    val newUrl = original.url.newBuilder()
                        .scheme(targetBase.scheme)
                        .host(targetBase.host)
                        .port(targetBase.port)
                        .build()
                    original.newBuilder().url(newUrl).build()
                } else {
                    original
                }
                chain.proceed(updatedRequest)
            }

            val logger = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }

            val okHttp = OkHttpClient.Builder()
                .addInterceptor(dynamicBaseUrlInterceptor)
                .addInterceptor(logger)
                .connectTimeout(4, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(SessionState.DEFAULT_BACKEND_URL)
                .client(okHttp)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(BackendApiService::class.java)
        }
    }
}
