package co.edu.iub.vetclinic.di

import co.edu.iub.vetclinic.domain.repository.AuthRepository
import co.edu.iub.vetclinic.domain.repository.CalificacionRepository
import co.edu.iub.vetclinic.domain.repository.CitaRepository
import co.edu.iub.vetclinic.domain.repository.ClienteRepository
import co.edu.iub.vetclinic.domain.repository.FacturaRepository
import co.edu.iub.vetclinic.domain.repository.HistorialRepository
import co.edu.iub.vetclinic.domain.repository.MascotaRepository
import co.edu.iub.vetclinic.domain.repository.PagoRepository
import co.edu.iub.vetclinic.domain.repository.ServicioRepository
import co.edu.iub.vetclinic.domain.usecase.CancelarCitaUseCase
import co.edu.iub.vetclinic.domain.usecase.ActualizarContactoUseCase
import co.edu.iub.vetclinic.domain.usecase.CambiarPasswordUseCase
import co.edu.iub.vetclinic.domain.usecase.CrearCheckoutUseCase
import co.edu.iub.vetclinic.domain.usecase.CrearCitaUseCase
import co.edu.iub.vetclinic.domain.usecase.GetCalificacionesUseCase
import co.edu.iub.vetclinic.domain.usecase.GetCitaUseCase
import co.edu.iub.vetclinic.domain.usecase.GetDisponibilidadUseCase
import co.edu.iub.vetclinic.domain.usecase.GetFacturaUseCase
import co.edu.iub.vetclinic.domain.usecase.GetHistorialUseCase
import co.edu.iub.vetclinic.domain.usecase.GetMascotaUseCase
import co.edu.iub.vetclinic.domain.usecase.GetMiPerfilUseCase
import co.edu.iub.vetclinic.domain.usecase.GetMisCitasUseCase
import co.edu.iub.vetclinic.domain.usecase.GetMisFacturasUseCase
import co.edu.iub.vetclinic.domain.usecase.GetMisMascotasUseCase
import co.edu.iub.vetclinic.domain.usecase.GetServiciosUseCase
import co.edu.iub.vetclinic.domain.usecase.LoginUseCase
import co.edu.iub.vetclinic.domain.usecase.LogoutUseCase
import co.edu.iub.vetclinic.domain.usecase.ObserveSessionUseCase
import co.edu.iub.vetclinic.domain.usecase.RegisterUseCase
import co.edu.iub.vetclinic.domain.usecase.RegistrarCalificacionUseCase
import co.edu.iub.vetclinic.domain.usecase.RestablecerPasswordUseCase
import co.edu.iub.vetclinic.domain.usecase.SaveMascotaUseCase
import co.edu.iub.vetclinic.domain.usecase.SolicitarRecuperacionUseCase
import co.edu.iub.vetclinic.domain.usecase.VerificarPagoUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    @Provides fun provideLoginUseCase(repository: AuthRepository) = LoginUseCase(repository)
    @Provides fun provideRegisterUseCase(repository: AuthRepository) = RegisterUseCase(repository)
    @Provides fun provideLogoutUseCase(repository: AuthRepository) = LogoutUseCase(repository)
    @Provides fun provideObserveSessionUseCase(repository: AuthRepository) = ObserveSessionUseCase(repository)
    @Provides fun provideCambiarPasswordUseCase(repository: AuthRepository) = CambiarPasswordUseCase(repository)
    @Provides fun provideSolicitarRecuperacionUseCase(repository: AuthRepository) = SolicitarRecuperacionUseCase(repository)
    @Provides fun provideRestablecerPasswordUseCase(repository: AuthRepository) = RestablecerPasswordUseCase(repository)
    @Provides fun provideGetMiPerfilUseCase(repository: ClienteRepository) = GetMiPerfilUseCase(repository)
    @Provides fun provideActualizarContactoUseCase(repository: ClienteRepository) = ActualizarContactoUseCase(repository)
    @Provides fun provideGetMisMascotasUseCase(repository: MascotaRepository) = GetMisMascotasUseCase(repository)
    @Provides fun provideGetMascotaUseCase(repository: MascotaRepository) = GetMascotaUseCase(repository)
    @Provides fun provideSaveMascotaUseCase(repository: MascotaRepository) = SaveMascotaUseCase(repository)
    @Provides fun provideGetServiciosUseCase(repository: ServicioRepository) = GetServiciosUseCase(repository)
    @Provides fun provideGetMisCitasUseCase(repository: CitaRepository) = GetMisCitasUseCase(repository)
    @Provides fun provideGetCitaUseCase(repository: CitaRepository) = GetCitaUseCase(repository)
    @Provides fun provideGetDisponibilidadUseCase(repository: CitaRepository) = GetDisponibilidadUseCase(repository)
    @Provides fun provideCrearCitaUseCase(repository: CitaRepository) = CrearCitaUseCase(repository)
    @Provides fun provideCancelarCitaUseCase(repository: CitaRepository) = CancelarCitaUseCase(repository)
    @Provides fun provideGetHistorialUseCase(repository: HistorialRepository) = GetHistorialUseCase(repository)
    @Provides fun provideGetMisFacturasUseCase(repository: FacturaRepository) = GetMisFacturasUseCase(repository)
    @Provides fun provideGetFacturaUseCase(repository: FacturaRepository) = GetFacturaUseCase(repository)
    @Provides fun provideCrearCheckoutUseCase(repository: PagoRepository) = CrearCheckoutUseCase(repository)
    @Provides fun provideVerificarPagoUseCase(repository: PagoRepository) = VerificarPagoUseCase(repository)
    @Provides fun provideGetCalificacionesUseCase(repository: CalificacionRepository) = GetCalificacionesUseCase(repository)
    @Provides fun provideRegistrarCalificacionUseCase(repository: CalificacionRepository) = RegistrarCalificacionUseCase(repository)
}
