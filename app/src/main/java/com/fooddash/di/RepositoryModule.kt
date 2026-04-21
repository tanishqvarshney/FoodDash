import com.fooddash.data.repository.AuthRepositoryImpl
import com.fooddash.data.repository.CartRepositoryImpl
import com.fooddash.data.repository.OrderRepositoryImpl
import com.fooddash.data.repository.RestaurantRepositoryImpl
import com.fooddash.domain.repository.AuthRepository
import com.fooddash.domain.repository.CartRepository
import com.fooddash.domain.repository.OrderRepository
import com.fooddash.domain.repository.RestaurantRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindRestaurantRepository(impl: RestaurantRepositoryImpl): RestaurantRepository

    @Binds @Singleton
    abstract fun bindCartRepository(impl: CartRepositoryImpl): CartRepository

    @Binds @Singleton
    abstract fun bindOrderRepository(impl: OrderRepositoryImpl): OrderRepository

    @Binds @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
}
