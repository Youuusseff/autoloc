package tn.esprit.autoloc.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.enums.StatutVehicule;
import tn.esprit.autoloc.repository.VehiculeRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataInitializerTest {
    @Mock
    private VehiculeRepository repository;

    private final DataInitializer initializer = new DataInitializer();

    @Test
    void baseVideInsereTroisVehiculesDeDemonstration() throws Exception {
        when(repository.count()).thenReturn(0L);

        initializer.initData(repository).run();

        ArgumentCaptor<Vehicule> captor = ArgumentCaptor.forClass(Vehicule.class);
        verify(repository, times(3)).save(captor.capture());
        List<Vehicule> vehicules = captor.getAllValues();
        assertAll(
                () -> assertEquals(List.of("Renault", "Peugeot", "Volkswagen"),
                        vehicules.stream().map(Vehicule::getMarque).toList()),
                () -> assertEquals(List.of("Clio", "208", "Golf"),
                        vehicules.stream().map(Vehicule::getModele).toList()),
                () -> assertEquals(List.of("123 TU 4567", "789 TU 1234", "456 TU 7890"),
                        vehicules.stream().map(Vehicule::getImmatriculation).toList()),
                () -> assertEquals(List.of(2022, 2023, 2021),
                        vehicules.stream().map(Vehicule::getAnnee).toList()),
                () -> assertEquals(List.of(StatutVehicule.DISPONIBLE, StatutVehicule.DISPONIBLE,
                                StatutVehicule.LOUE),
                        vehicules.stream().map(Vehicule::getStatut).toList())
        );
    }

    @Test
    void baseDejaRemplieNeCreePasDeDoublons() throws Exception {
        when(repository.count()).thenReturn(1L);

        initializer.initData(repository).run();

        verify(repository).count();
        verifyNoMoreInteractions(repository);
    }
}
