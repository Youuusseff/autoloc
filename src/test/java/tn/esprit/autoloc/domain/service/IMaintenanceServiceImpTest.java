package tn.esprit.autoloc.domain.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.repository.MaintenanceRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IMaintenanceServiceImpTest {
    @Mock
    private MaintenanceRepository repository;
    @InjectMocks
    private IMaintenanceServiceImp service;

    @Test
    void ajouterRetourneEntiteEnregistree() {
        Maintenance demande = new Maintenance();
        Maintenance enregistree = new Maintenance();
        enregistree.setIdMaintenance(42L);
        when(repository.save(demande)).thenReturn(enregistree);

        assertSame(enregistree, service.ajouterMaintenance(demande));
        verify(repository).save(demande);
    }

    @Test
    void modifierRetourneEntiteEnregistree() {
        Maintenance demande = new Maintenance();
        demande.setIdMaintenance(42L);
        Maintenance enregistree = new Maintenance();
        enregistree.setIdMaintenance(42L);
        when(repository.save(demande)).thenReturn(enregistree);

        assertSame(enregistree, service.modifierMaintenance(demande));
        verify(repository).save(demande);
    }

    @Test
    void consulterTousRetourneLesEntites() {
        List<Maintenance> entites = List.of(new Maintenance(), new Maintenance());
        when(repository.findAll()).thenReturn(entites);

        assertEquals(entites, service.consulterMaintenances());
    }

    @Test
    void consulterTousSansDonneesRetourneListeVide() {
        when(repository.findAll()).thenReturn(List.of());

        assertTrue(service.consulterMaintenances().isEmpty());
    }

    @Test
    void consulterParIdExistantRetourneEntite() {
        Maintenance entite = new Maintenance();
        when(repository.findById(42L)).thenReturn(Optional.of(entite));

        assertSame(entite, service.consulterMaintenanceById(42L));
    }

    @Test
    void consulterParIdAbsentRetourneNull() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertNull(service.consulterMaintenanceById(42L));
    }

    @Test
    void supprimerTransmetIdentifiantAuRepository() {
        service.supprimerMaintenanceById(42L);

        verify(repository).deleteById(42L);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void ajouterPropageErreurDePersistance() {
        Maintenance entite = new Maintenance();
        DataIntegrityViolationException erreur = new DataIntegrityViolationException("Contrainte violee");
        when(repository.save(entite)).thenThrow(erreur);

        assertSame(erreur, assertThrows(DataIntegrityViolationException.class,
                () -> service.ajouterMaintenance(entite)));
    }
}
