package tn.esprit.autoloc.domain.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.repository.ClientRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IClientServiceImpTest {
    @Mock
    private ClientRepository repository;
    @InjectMocks
    private IClientServiceImp service;

    @Test
    void ajouterRetourneEntiteEnregistree() {
        Client demande = new Client();
        Client enregistree = new Client();
        enregistree.setIdClient(42L);
        when(repository.save(demande)).thenReturn(enregistree);

        assertSame(enregistree, service.ajouterClient(demande));
        verify(repository).save(demande);
    }

    @Test
    void modifierRetourneEntiteEnregistree() {
        Client demande = new Client();
        demande.setIdClient(42L);
        Client enregistree = new Client();
        enregistree.setIdClient(42L);
        when(repository.save(demande)).thenReturn(enregistree);

        assertSame(enregistree, service.modifierClient(demande));
        verify(repository).save(demande);
    }

    @Test
    void consulterTousRetourneLesEntites() {
        List<Client> entites = List.of(new Client(), new Client());
        when(repository.findAll()).thenReturn(entites);

        assertEquals(entites, service.consulterClients());
    }

    @Test
    void consulterTousSansDonneesRetourneListeVide() {
        when(repository.findAll()).thenReturn(List.of());

        assertTrue(service.consulterClients().isEmpty());
    }

    @Test
    void consulterParIdExistantRetourneEntite() {
        Client entite = new Client();
        when(repository.findById(42L)).thenReturn(Optional.of(entite));

        assertSame(entite, service.consulterClientById(42L));
    }

    @Test
    void consulterParIdAbsentRetourneNull() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertNull(service.consulterClientById(42L));
    }

    @Test
    void supprimerTransmetIdentifiantAuRepository() {
        service.supprimerClientById(42L);

        verify(repository).deleteById(42L);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void ajouterPropageErreurDePersistance() {
        Client entite = new Client();
        DataIntegrityViolationException erreur = new DataIntegrityViolationException("Contrainte violee");
        when(repository.save(entite)).thenThrow(erreur);

        assertSame(erreur, assertThrows(DataIntegrityViolationException.class,
                () -> service.ajouterClient(entite)));
    }
}
