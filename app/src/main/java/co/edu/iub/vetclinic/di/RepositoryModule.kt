package co.edu.iub.vetclinic.di

import co.edu.iub.vetclinic.data.repository.AuthRepositoryImpl
import co.edu.iub.vetclinic.data.repository.CalificacionRepositoryImpl
import co.edu.iub.vetclinic.data.repository.CitaRepositoryImpl
import co.edu.iub.vetclinic.data.repository.ClienteRepositoryImpl
import co.edu.iub.vetclinic.data.repository.FacturaRepositoryImpl
import co.edu.iub.vetclinic.data.repository.HistorialRepositoryImpl
import co.edu.iub.vetclinic.data.repository.MascotaRepositoryImpl
import co.edu.iub.vetclinic.data.repository.PagoRepositoryImpl
import co.edu.iub.vetclinic.data.repository.ServicioRepositoryImpl
import co.edu.iub.vetclinic.domain.repository.AuthRepository
import co.edu.iub.vetclinic.domain.repository.CalificacionRepository
import co.edu.iub.vetclinic.domain.repository.CitaRepository
import co.edu.iub.vetclinic.domain.repository.ClienteRepository
import co.edu.iub.vetclinic.domain.repository.FacturaRepository
import co.edu.iub.vetclinic.domain.repository.HistorialRepository
import co.edu.iub.vetclinic.domain.repository.MascotaRepository
import co.edu.iub.vetclinic.domain.repository.PagoRepository
import co.edu.iub.vetclinic.domain.repository.ServicioRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindClienteRepository(impl: ClienteRepositoryImpl): ClienteRepository

    @Binds
    @Singleton
    abstract fun bindMascotaRepository(impl: MascotaRepositoryImpl): MascotaRepository

    @Binds
    @Singleton
    abstract fun bindServicioRepository(impl: ServicioRepositoryImpl): ServicioRepository

    @Binds
    @Singleton
    abstract fun bindCitaRepository(impl: CitaRepositoryImpl): CitaRepository

    @Binds
    @Singleton
    abstract fun bindHistorialRepository(impl: HistorialRepositoryImpl): HistorialRepository

    @Binds
    @Singleton
    abstract fun bindFacturaRepository(impl: FacturaRepositoryImpl): FacturaRepository

    @Binds
    @Singleton
    abstract fun bindPagoRepository(impl: PagoRepositoryImpl): PagoRepository

    @Binds
    @Singleton
    abstract fun bindCalificacionRepository(impl: CalificacionRepositoryImpl): CalificacionRepository
}
