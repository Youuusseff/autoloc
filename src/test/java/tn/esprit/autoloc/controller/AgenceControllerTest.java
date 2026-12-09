package tn.esprit.autoloc.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.service.IAgenceService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Appels directs : ni contexte Spring, ni serveur HTTP, ni base de donnees.
@ExtendWith(MockitoExtension.class)
class AgenceControllerTest {
    @Mock
    private IAgenceService service;
    @InjectMocks
    private AgenceController controller;

    @Test
    void ajouterRetourne200EtEntiteEnregistree() {
        Agence demande = new Agence();
        Agence enregistree = new Agence();
        enregistree.setIdAgence(42L);
        when(service.ajouterAgence(demande)).thenReturn(enregistree);

        ResponseEntity<Agence> reponse = controller.ajouter(demande);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(enregistree, reponse.getBody());
    }

    @Test
    void consulterTousRetourne200EtListe() {
        List<Agence> entites = List.of(new Agence(), new Agence());
        when(service.consulterAgences()).thenReturn(entites);

        ResponseEntity<List<Agence>> reponse = controller.consulterTous();

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertEquals(entites, reponse.getBody());
    }

    @Test
    void consulterTousSansDonneesRetourne200EtListeVide() {
        when(service.consulterAgences()).thenReturn(List.of());

        ResponseEntity<List<Agence>> reponse = controller.consulterTous();

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertEquals(List.of(), reponse.getBody());
    }

    @Test
    void consulterParIdExistantRetourne200() {
        Agence entite = new Agence();
        when(service.consulterAgenceById(42L)).thenReturn(entite);

        ResponseEntity<Agence> reponse = controller.consulterParId(42L);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(entite, reponse.getBody());
    }

    @Test
    void consulterParIdAbsentRetourne404() {
        when(service.consulterAgenceById(42L)).thenReturn(null);

        ResponseEntity<Agence> reponse = controller.consulterParId(42L);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
    }

    @Test
    void modifierUtiliseIdentifiantDuCheminEtRetourne200() {
        Agence demande = new Agence();
        demande.setIdAgence(99L);
        Agence enregistree = new Agence();
        enregistree.setIdAgence(42L);
        when(service.consulterAgenceById(42L)).thenReturn(new Agence());
        when(service.modifierAgence(demande)).thenAnswer(invocation -> {
            assertEquals(42L, demande.getIdAgence());
            return enregistree;
        });

        ResponseEntity<Agence> reponse = controller.modifier(42L, demande);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(enregistree, reponse.getBody());
        verify(service).modifierAgence(demande);
    }

    @Test
    void modifierEntiteAbsenteRetourne404SansEnregistrement() {
        Agence demande = new Agence();
        when(service.consulterAgenceById(42L)).thenReturn(null);

        ResponseEntity<Agence> reponse = controller.modifier(42L, demande);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service, never()).modifierAgence(any());
    }

    @Test
    void supprimerEntiteExistanteRetourne204() {
        when(service.consulterAgenceById(42L)).thenReturn(new Agence());

        ResponseEntity<Void> reponse = controller.supprimer(42L);

        assertEquals(HttpStatus.NO_CONTENT, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service).supprimerAgenceById(42L);
    }

    @Test
    void supprimerEntiteAbsenteRetourne404SansSuppression() {
        when(service.consulterAgenceById(42L)).thenReturn(null);

        ResponseEntity<Void> reponse = controller.supprimer(42L);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service, never()).supprimerAgenceById(anyLong());
    }
}
