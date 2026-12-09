package tn.esprit.autoloc.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.domain.service.IPaiementService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Appels directs : ni contexte Spring, ni serveur HTTP, ni base de donnees.
@ExtendWith(MockitoExtension.class)
class PaiementControllerTest {
    @Mock
    private IPaiementService service;
    @InjectMocks
    private PaiementController controller;

    @Test
    void ajouterRetourne200EtEntiteEnregistree() {
        Paiement demande = new Paiement();
        Paiement enregistree = new Paiement();
        enregistree.setIdPaiement(42L);
        when(service.ajouterPaiement(demande)).thenReturn(enregistree);

        ResponseEntity<Paiement> reponse = controller.ajouter(demande);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(enregistree, reponse.getBody());
    }

    @Test
    void consulterTousRetourne200EtListe() {
        List<Paiement> entites = List.of(new Paiement(), new Paiement());
        when(service.consulterPaiements()).thenReturn(entites);

        ResponseEntity<List<Paiement>> reponse = controller.consulterTous();

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertEquals(entites, reponse.getBody());
    }

    @Test
    void consulterTousSansDonneesRetourne200EtListeVide() {
        when(service.consulterPaiements()).thenReturn(List.of());

        ResponseEntity<List<Paiement>> reponse = controller.consulterTous();

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertEquals(List.of(), reponse.getBody());
    }

    @Test
    void consulterParIdExistantRetourne200() {
        Paiement entite = new Paiement();
        when(service.consulterPaiementById(42L)).thenReturn(entite);

        ResponseEntity<Paiement> reponse = controller.consulterParId(42L);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(entite, reponse.getBody());
    }

    @Test
    void consulterParIdAbsentRetourne404() {
        when(service.consulterPaiementById(42L)).thenReturn(null);

        ResponseEntity<Paiement> reponse = controller.consulterParId(42L);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
    }

    @Test
    void modifierUtiliseIdentifiantDuCheminEtRetourne200() {
        Paiement demande = new Paiement();
        demande.setIdPaiement(99L);
        Paiement enregistree = new Paiement();
        enregistree.setIdPaiement(42L);
        when(service.consulterPaiementById(42L)).thenReturn(new Paiement());
        when(service.modifierPaiement(demande)).thenAnswer(invocation -> {
            assertEquals(42L, demande.getIdPaiement());
            return enregistree;
        });

        ResponseEntity<Paiement> reponse = controller.modifier(42L, demande);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(enregistree, reponse.getBody());
        verify(service).modifierPaiement(demande);
    }

    @Test
    void modifierEntiteAbsenteRetourne404SansEnregistrement() {
        Paiement demande = new Paiement();
        when(service.consulterPaiementById(42L)).thenReturn(null);

        ResponseEntity<Paiement> reponse = controller.modifier(42L, demande);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service, never()).modifierPaiement(any());
    }

    @Test
    void supprimerEntiteExistanteRetourne204() {
        when(service.consulterPaiementById(42L)).thenReturn(new Paiement());

        ResponseEntity<Void> reponse = controller.supprimer(42L);

        assertEquals(HttpStatus.NO_CONTENT, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service).supprimerPaiementById(42L);
    }

    @Test
    void supprimerEntiteAbsenteRetourne404SansSuppression() {
        when(service.consulterPaiementById(42L)).thenReturn(null);

        ResponseEntity<Void> reponse = controller.supprimer(42L);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service, never()).supprimerPaiementById(anyLong());
    }
}
