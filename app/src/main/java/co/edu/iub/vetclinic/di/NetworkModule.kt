package co.edu.iub.vetclinic.di

import co.edu.iub.vetclinic.BuildConfig
import co.edu.iub.vetclinic.data.remote.AuthApi
import co.edu.iub.vetclinic.data.remote.AuthInterceptor
import co.edu.iub.vetclinic.data.remote.CalificacionApi
import co.edu.iub.vetclinic.data.remote.CitaApi
import co.edu.iub.vetclinic.data.remote.ClienteApi
import co.edu.iub.vetclinic.data.remote.FacturaApi
import co.edu.iub.vetclinic.data.remote.HistorialApi
import co.edu.iub.vetclinic.data.remote.MascotaApi
import co.edu.iub.vetclinic.data.remote.PagoApi
import co.edu.iub.vetclinic.data.remote.ServicioApi
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideGson(): Gson = GsonBuilder().setLenient().create()

    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, gson: Gson): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi =
        retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideClienteApi(retrofit: Retrofit): ClienteApi =
        retrofit.create(ClienteApi::class.java)

    @Provides
    @Singleton
    fun provideMascotaApi(retrofit: Retrofit): MascotaApi =
        retrofit.create(MascotaApi::class.java)

    @Provides
    @Singleton
    fun provideServicioApi(retrofit: Retrofit): ServicioApi =
        retrofit.create(ServicioApi::class.java)

    @Provides
    @Singleton
    fun provideCitaApi(retrofit: Retrofit): CitaApi =
        retrofit.create(CitaApi::class.java)

    @Provides
    @Singleton
    fun provideHistorialApi(retrofit: Retrofit): HistorialApi =
        retrofit.create(HistorialApi::class.java)

    @Provides
    @Singleton
    fun provideFacturaApi(retrofit: Retrofit): FacturaApi =
        retrofit.create(FacturaApi::class.java)

    @Provides
    @Singleton
    fun providePagoApi(retrofit: Retrofit): PagoApi =
        retrofit.create(PagoApi::class.java)

    @Provides
    @Singleton
    fun provideCalificacionApi(retrofit: Retrofit): CalificacionApi =
        retrofit.create(CalificacionApi::class.java)
}
