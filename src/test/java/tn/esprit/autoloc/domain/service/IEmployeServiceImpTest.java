package tn.esprit.autoloc.domain.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.repository.EmployeRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IEmployeServiceImpTest {
    @Mock
    private EmployeRepository repository;
    @InjectMocks
    private IEmployeServiceImp service;

    @Test
    void ajouterRetourneEntiteEnregistree() {
        Employe demande = new Employe();
        Employe enregistree = new Employe();
        enregistree.setIdEmploye(42L);
        when(repository.save(demande)).thenReturn(enregistree);

        assertSame(enregistree, service.ajouterEmploye(demande));
        verify(repository).save(demande);
    }

    @Test
    void modifierRetourneEntiteEnregistree() {
        Employe demande = new Employe();
        demande.setIdEmploye(42L);
        Employe enregistree = new Employe();
        enregistree.setIdEmploye(42L);
        when(repository.save(demande)).thenReturn(enregistree);

        assertSame(enregistree, service.modifierEmploye(demande));
        verify(repository).save(demande);
    }

    @Test
    void consulterTousRetourneLesEntites() {
        List<Employe> entites = List.of(new Employe(), new Employe());
        when(repository.findAll()).thenReturn(entites);

        assertEquals(entites, service.consulterEmployes());
    }

    @Test
    void consulterTousSansDonneesRetourneListeVide() {
        when(repository.findAll()).thenReturn(List.of());

        assertTrue(service.consulterEmployes().isEmpty());
    }

    @Test
    void consulterParIdExistantRetourneEntite() {
        Employe entite = new Employe();
        when(repository.findById(42L)).thenReturn(Optional.of(entite));

        assertSame(entite, service.consulterEmployeById(42L));
    }

    @Test
    void consulterParIdAbsentRetourneNull() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertNull(service.consulterEmployeById(42L));
    }

    @Test
    void supprimerTransmetIdentifiantAuRepository() {
        service.supprimerEmployeById(42L);

        verify(repository).deleteById(42L);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void ajouterPropageErreurDePersistance() {
        Employe entite = new Employe();
        DataIntegrityViolationException erreur = new DataIntegrityViolationException("Contrainte violee");
        when(repository.save(entite)).thenThrow(erreur);

        assertSame(erreur, assertThrows(DataIntegrityViolationException.class,
                () -> service.ajouterEmploye(entite)));
    }
}
