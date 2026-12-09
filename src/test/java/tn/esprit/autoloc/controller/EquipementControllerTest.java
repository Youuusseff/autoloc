package tn.esprit.autoloc.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.service.IEquipementService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Appels directs : ni contexte Spring, ni serveur HTTP, ni base de donnees.
@ExtendWith(MockitoExtension.class)
class EquipementControllerTest {
    @Mock
    private IEquipementService service;
    @InjectMocks
    private EquipementController controller;

    @Test
    void ajouterRetourne200EtEntiteEnregistree() {
        Equipement demande = new Equipement();
        Equipement enregistree = new Equipement();
        enregistree.setIdEquipement(42L);
        when(service.ajouterEquipement(demande)).thenReturn(enregistree);

        ResponseEntity<Equipement> reponse = controller.ajouter(demande);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(enregistree, reponse.getBody());
    }

    @Test
    void consulterTousRetourne200EtListe() {
        List<Equipement> entites = List.of(new Equipement(), new Equipement());
        when(service.consulterEquipements()).thenReturn(entites);

        ResponseEntity<List<Equipement>> reponse = controller.consulterTous();

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertEquals(entites, reponse.getBody());
    }

    @Test
    void consulterTousSansDonneesRetourne200EtListeVide() {
        when(service.consulterEquipements()).thenReturn(List.of());

        ResponseEntity<List<Equipement>> reponse = controller.consulterTous();

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertEquals(List.of(), reponse.getBody());
    }

    @Test
    void consulterParIdExistantRetourne200() {
        Equipement entite = new Equipement();
        when(service.consulterEquipementById(42L)).thenReturn(entite);

        ResponseEntity<Equipement> reponse = controller.consulterParId(42L);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(entite, reponse.getBody());
    }

    @Test
    void consulterParIdAbsentRetourne404() {
        when(service.consulterEquipementById(42L)).thenReturn(null);

        ResponseEntity<Equipement> reponse = controller.consulterParId(42L);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
    }

    @Test
    void modifierUtiliseIdentifiantDuCheminEtRetourne200() {
        Equipement demande = new Equipement();
        demande.setIdEquipement(99L);
        Equipement enregistree = new Equipement();
        enregistree.setIdEquipement(42L);
        when(service.consulterEquipementById(42L)).thenReturn(new Equipement());
        when(service.modifierEquipement(demande)).thenAnswer(invocation -> {
            assertEquals(42L, demande.getIdEquipement());
            return enregistree;
        });

        ResponseEntity<Equipement> reponse = controller.modifier(42L, demande);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(enregistree, reponse.getBody());
        verify(service).modifierEquipement(demande);
    }

    @Test
    void modifierEntiteAbsenteRetourne404SansEnregistrement() {
        Equipement demande = new Equipement();
        when(service.consulterEquipementById(42L)).thenReturn(null);

        ResponseEntity<Equipement> reponse = controller.modifier(42L, demande);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service, never()).modifierEquipement(any());
    }

    @Test
    void supprimerEntiteExistanteRetourne204() {
        when(service.consulterEquipementById(42L)).thenReturn(new Equipement());

        ResponseEntity<Void> reponse = controller.supprimer(42L);

        assertEquals(HttpStatus.NO_CONTENT, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service).supprimerEquipementById(42L);
    }

    @Test
    void supprimerEntiteAbsenteRetourne404SansSuppression() {
        when(service.consulterEquipementById(42L)).thenReturn(null);

        ResponseEntity<Void> reponse = controller.supprimer(42L);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service, never()).supprimerEquipementById(anyLong());
    }
}
