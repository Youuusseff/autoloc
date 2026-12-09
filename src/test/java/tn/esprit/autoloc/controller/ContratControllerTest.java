package tn.esprit.autoloc.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.service.IContratService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Appels directs : ni contexte Spring, ni serveur HTTP, ni base de donnees.
@ExtendWith(MockitoExtension.class)
class ContratControllerTest {
    @Mock
    private IContratService service;
    @InjectMocks
    private ContratController controller;

    @Test
    void ajouterRetourne200EtEntiteEnregistree() {
        Contrat demande = new Contrat();
        Contrat enregistree = new Contrat();
        enregistree.setIdContrat(42L);
        when(service.ajouterContrat(demande)).thenReturn(enregistree);

        ResponseEntity<Contrat> reponse = controller.ajouter(demande);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(enregistree, reponse.getBody());
    }

    @Test
    void consulterTousRetourne200EtListe() {
        List<Contrat> entites = List.of(new Contrat(), new Contrat());
        when(service.consulterContrats()).thenReturn(entites);

        ResponseEntity<List<Contrat>> reponse = controller.consulterTous();

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertEquals(entites, reponse.getBody());
    }

    @Test
    void consulterTousSansDonneesRetourne200EtListeVide() {
        when(service.consulterContrats()).thenReturn(List.of());

        ResponseEntity<List<Contrat>> reponse = controller.consulterTous();

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertEquals(List.of(), reponse.getBody());
    }

    @Test
    void consulterParIdExistantRetourne200() {
        Contrat entite = new Contrat();
        when(service.consulterContratById(42L)).thenReturn(entite);

        ResponseEntity<Contrat> reponse = controller.consulterParId(42L);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(entite, reponse.getBody());
    }

    @Test
    void consulterParIdAbsentRetourne404() {
        when(service.consulterContratById(42L)).thenReturn(null);

        ResponseEntity<Contrat> reponse = controller.consulterParId(42L);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
    }

    @Test
    void modifierUtiliseIdentifiantDuCheminEtRetourne200() {
        Contrat demande = new Contrat();
        demande.setIdContrat(99L);
        Contrat enregistree = new Contrat();
        enregistree.setIdContrat(42L);
        when(service.consulterContratById(42L)).thenReturn(new Contrat());
        when(service.modifierContrat(demande)).thenAnswer(invocation -> {
            assertEquals(42L, demande.getIdContrat());
            return enregistree;
        });

        ResponseEntity<Contrat> reponse = controller.modifier(42L, demande);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(enregistree, reponse.getBody());
        verify(service).modifierContrat(demande);
    }

    @Test
    void modifierEntiteAbsenteRetourne404SansEnregistrement() {
        Contrat demande = new Contrat();
        when(service.consulterContratById(42L)).thenReturn(null);

        ResponseEntity<Contrat> reponse = controller.modifier(42L, demande);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service, never()).modifierContrat(any());
    }

    @Test
    void supprimerEntiteExistanteRetourne204() {
        when(service.consulterContratById(42L)).thenReturn(new Contrat());

        ResponseEntity<Void> reponse = controller.supprimer(42L);

        assertEquals(HttpStatus.NO_CONTENT, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service).supprimerContratById(42L);
    }

    @Test
    void supprimerEntiteAbsenteRetourne404SansSuppression() {
        when(service.consulterContratById(42L)).thenReturn(null);

        ResponseEntity<Void> reponse = controller.supprimer(42L);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service, never()).supprimerContratById(anyLong());
    }
}
