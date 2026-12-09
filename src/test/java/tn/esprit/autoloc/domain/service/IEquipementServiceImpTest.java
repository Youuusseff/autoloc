package tn.esprit.autoloc.domain.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.repository.EquipementRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IEquipementServiceImpTest {
    @Mock
    private EquipementRepository repository;
    @InjectMocks
    private IEquipementServiceImp service;

    @Test
    void ajouterRetourneEntiteEnregistree() {
        Equipement demande = new Equipement();
        Equipement enregistree = new Equipement();
        enregistree.setIdEquipement(42L);
        when(repository.save(demande)).thenReturn(enregistree);

        assertSame(enregistree, service.ajouterEquipement(demande));
        verify(repository).save(demande);
    }

    @Test
    void modifierRetourneEntiteEnregistree() {
        Equipement demande = new Equipement();
        demande.setIdEquipement(42L);
        Equipement enregistree = new Equipement();
        enregistree.setIdEquipement(42L);
        when(repository.save(demande)).thenReturn(enregistree);

        assertSame(enregistree, service.modifierEquipement(demande));
        verify(repository).save(demande);
    }

    @Test
    void consulterTousRetourneLesEntites() {
        List<Equipement> entites = List.of(new Equipement(), new Equipement());
        when(repository.findAll()).thenReturn(entites);

        assertEquals(entites, service.consulterEquipements());
    }

    @Test
    void consulterTousSansDonneesRetourneListeVide() {
        when(repository.findAll()).thenReturn(List.of());

        assertTrue(service.consulterEquipements().isEmpty());
    }

    @Test
    void consulterParIdExistantRetourneEntite() {
        Equipement entite = new Equipement();
        when(repository.findById(42L)).thenReturn(Optional.of(entite));

        assertSame(entite, service.consulterEquipementById(42L));
    }

    @Test
    void consulterParIdAbsentRetourneNull() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertNull(service.consulterEquipementById(42L));
    }

    @Test
    void supprimerTransmetIdentifiantAuRepository() {
        service.supprimerEquipementById(42L);

        verify(repository).deleteById(42L);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void ajouterPropageErreurDePersistance() {
        Equipement entite = new Equipement();
        DataIntegrityViolationException erreur = new DataIntegrityViolationException("Contrainte violee");
        when(repository.save(entite)).thenThrow(erreur);

        assertSame(erreur, assertThrows(DataIntegrityViolationException.class,
                () -> service.ajouterEquipement(entite)));
    }
}
