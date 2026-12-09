package tn.esprit.autoloc.domain.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.VehiculeRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IVehiculeServiceImpTest {
    @Mock
    private VehiculeRepository repository;
    @InjectMocks
    private IVehiculeServiceImp service;

    @Test
    void ajouterRetourneEntiteEnregistree() {
        Vehicule demande = new Vehicule();
        Vehicule enregistree = new Vehicule();
        enregistree.setIdVehicule(42L);
        when(repository.save(demande)).thenReturn(enregistree);

        assertSame(enregistree, service.ajouterVehicule(demande));
        verify(repository).save(demande);
    }

    @Test
    void modifierRetourneEntiteEnregistree() {
        Vehicule demande = new Vehicule();
        demande.setIdVehicule(42L);
        Vehicule enregistree = new Vehicule();
        enregistree.setIdVehicule(42L);
        when(repository.save(demande)).thenReturn(enregistree);

        assertSame(enregistree, service.modifierVehicule(demande));
        verify(repository).save(demande);
    }

    @Test
    void consulterTousRetourneLesEntites() {
        List<Vehicule> entites = List.of(new Vehicule(), new Vehicule());
        when(repository.findAll()).thenReturn(entites);

        assertEquals(entites, service.consulterVehicules());
    }

    @Test
    void consulterTousSansDonneesRetourneListeVide() {
        when(repository.findAll()).thenReturn(List.of());

        assertTrue(service.consulterVehicules().isEmpty());
    }

    @Test
    void consulterParIdExistantRetourneEntite() {
        Vehicule entite = new Vehicule();
        when(repository.findById(42L)).thenReturn(Optional.of(entite));

        assertSame(entite, service.consulterVehiculeById(42L));
    }

    @Test
    void consulterParIdAbsentRetourneNull() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertNull(service.consulterVehiculeById(42L));
    }

    @Test
    void supprimerTransmetIdentifiantAuRepository() {
        service.supprimerVehiculeById(42L);

        verify(repository).deleteById(42L);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void ajouterPropageErreurDePersistance() {
        Vehicule entite = new Vehicule();
        DataIntegrityViolationException erreur = new DataIntegrityViolationException("Contrainte violee");
        when(repository.save(entite)).thenThrow(erreur);

        assertSame(erreur, assertThrows(DataIntegrityViolationException.class,
                () -> service.ajouterVehicule(entite)));
    }
}
