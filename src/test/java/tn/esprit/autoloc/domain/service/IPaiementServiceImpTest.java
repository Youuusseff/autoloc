package tn.esprit.autoloc.domain.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.repository.PaiementRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IPaiementServiceImpTest {
    @Mock
    private PaiementRepository repository;
    @InjectMocks
    private IPaiementServiceImp service;

    @Test
    void ajouterRetourneEntiteEnregistree() {
        Paiement demande = new Paiement();
        Paiement enregistree = new Paiement();
        enregistree.setIdPaiement(42L);
        when(repository.save(demande)).thenReturn(enregistree);

        assertSame(enregistree, service.ajouterPaiement(demande));
        verify(repository).save(demande);
    }

    @Test
    void modifierRetourneEntiteEnregistree() {
        Paiement demande = new Paiement();
        demande.setIdPaiement(42L);
        Paiement enregistree = new Paiement();
        enregistree.setIdPaiement(42L);
        when(repository.save(demande)).thenReturn(enregistree);

        assertSame(enregistree, service.modifierPaiement(demande));
        verify(repository).save(demande);
    }

    @Test
    void consulterTousRetourneLesEntites() {
        List<Paiement> entites = List.of(new Paiement(), new Paiement());
        when(repository.findAll()).thenReturn(entites);

        assertEquals(entites, service.consulterPaiements());
    }

    @Test
    void consulterTousSansDonneesRetourneListeVide() {
        when(repository.findAll()).thenReturn(List.of());

        assertTrue(service.consulterPaiements().isEmpty());
    }

    @Test
    void consulterParIdExistantRetourneEntite() {
        Paiement entite = new Paiement();
        when(repository.findById(42L)).thenReturn(Optional.of(entite));

        assertSame(entite, service.consulterPaiementById(42L));
    }

    @Test
    void consulterParIdAbsentRetourneNull() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertNull(service.consulterPaiementById(42L));
    }

    @Test
    void supprimerTransmetIdentifiantAuRepository() {
        service.supprimerPaiementById(42L);

        verify(repository).deleteById(42L);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void ajouterPropageErreurDePersistance() {
        Paiement entite = new Paiement();
        DataIntegrityViolationException erreur = new DataIntegrityViolationException("Contrainte violee");
        when(repository.save(entite)).thenThrow(erreur);

        assertSame(erreur, assertThrows(DataIntegrityViolationException.class,
                () -> service.ajouterPaiement(entite)));
    }
}
