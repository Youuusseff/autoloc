package tn.esprit.autoloc.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.service.IClientService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Appels directs : ni contexte Spring, ni serveur HTTP, ni base de donnees.
@ExtendWith(MockitoExtension.class)
class ClientControllerTest {
    @Mock
    private IClientService service;
    @InjectMocks
    private ClientController controller;

    @Test
    void ajouterRetourne200EtEntiteEnregistree() {
        Client demande = new Client();
        Client enregistree = new Client();
        enregistree.setIdClient(42L);
        when(service.ajouterClient(demande)).thenReturn(enregistree);

        ResponseEntity<Client> reponse = controller.ajouter(demande);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(enregistree, reponse.getBody());
    }

    @Test
    void consulterTousRetourne200EtListe() {
        List<Client> entites = List.of(new Client(), new Client());
        when(service.consulterClients()).thenReturn(entites);

        ResponseEntity<List<Client>> reponse = controller.consulterTous();

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertEquals(entites, reponse.getBody());
    }

    @Test
    void consulterTousSansDonneesRetourne200EtListeVide() {
        when(service.consulterClients()).thenReturn(List.of());

        ResponseEntity<List<Client>> reponse = controller.consulterTous();

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertEquals(List.of(), reponse.getBody());
    }

    @Test
    void consulterParIdExistantRetourne200() {
        Client entite = new Client();
        when(service.consulterClientById(42L)).thenReturn(entite);

        ResponseEntity<Client> reponse = controller.consulterParId(42L);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(entite, reponse.getBody());
    }

    @Test
    void consulterParIdAbsentRetourne404() {
        when(service.consulterClientById(42L)).thenReturn(null);

        ResponseEntity<Client> reponse = controller.consulterParId(42L);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
    }

    @Test
    void modifierUtiliseIdentifiantDuCheminEtRetourne200() {
        Client demande = new Client();
        demande.setIdClient(99L);
        Client enregistree = new Client();
        enregistree.setIdClient(42L);
        when(service.consulterClientById(42L)).thenReturn(new Client());
        when(service.modifierClient(demande)).thenAnswer(invocation -> {
            assertEquals(42L, demande.getIdClient());
            return enregistree;
        });

        ResponseEntity<Client> reponse = controller.modifier(42L, demande);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(enregistree, reponse.getBody());
        verify(service).modifierClient(demande);
    }

    @Test
    void modifierEntiteAbsenteRetourne404SansEnregistrement() {
        Client demande = new Client();
        when(service.consulterClientById(42L)).thenReturn(null);

        ResponseEntity<Client> reponse = controller.modifier(42L, demande);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service, never()).modifierClient(any());
    }

    @Test
    void supprimerEntiteExistanteRetourne204() {
        when(service.consulterClientById(42L)).thenReturn(new Client());

        ResponseEntity<Void> reponse = controller.supprimer(42L);

        assertEquals(HttpStatus.NO_CONTENT, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service).supprimerClientById(42L);
    }

    @Test
    void supprimerEntiteAbsenteRetourne404SansSuppression() {
        when(service.consulterClientById(42L)).thenReturn(null);

        ResponseEntity<Void> reponse = controller.supprimer(42L);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service, never()).supprimerClientById(anyLong());
    }
}
