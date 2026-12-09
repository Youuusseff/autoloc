package tn.esprit.autoloc.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.service.IVehiculeService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Appels directs : ni contexte Spring, ni serveur HTTP, ni base de donnees.
@ExtendWith(MockitoExtension.class)
class VehiculeControllerTest {
    @Mock
    private IVehiculeService service;
    @InjectMocks
    private VehiculeController controller;

    @Test
    void ajouterRetourne200EtEntiteEnregistree() {
        Vehicule demande = new Vehicule();
        Vehicule enregistree = new Vehicule();
        enregistree.setIdVehicule(42L);
        when(service.ajouterVehicule(demande)).thenReturn(enregistree);

        ResponseEntity<Vehicule> reponse = controller.ajouter(demande);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(enregistree, reponse.getBody());
    }

    @Test
    void consulterTousRetourne200EtListe() {
        List<Vehicule> entites = List.of(new Vehicule(), new Vehicule());
        when(service.consulterVehicules()).thenReturn(entites);

        ResponseEntity<List<Vehicule>> reponse = controller.consulterTous();

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertEquals(entites, reponse.getBody());
    }

    @Test
    void consulterTousSansDonneesRetourne200EtListeVide() {
        when(service.consulterVehicules()).thenReturn(List.of());

        ResponseEntity<List<Vehicule>> reponse = controller.consulterTous();

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertEquals(List.of(), reponse.getBody());
    }

    @Test
    void consulterParIdExistantRetourne200() {
        Vehicule entite = new Vehicule();
        when(service.consulterVehiculeById(42L)).thenReturn(entite);

        ResponseEntity<Vehicule> reponse = controller.consulterParId(42L);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(entite, reponse.getBody());
    }

    @Test
    void consulterParIdAbsentRetourne404() {
        when(service.consulterVehiculeById(42L)).thenReturn(null);

        ResponseEntity<Vehicule> reponse = controller.consulterParId(42L);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
    }

    @Test
    void modifierUtiliseIdentifiantDuCheminEtRetourne200() {
        Vehicule demande = new Vehicule();
        demande.setIdVehicule(99L);
        Vehicule enregistree = new Vehicule();
        enregistree.setIdVehicule(42L);
        when(service.consulterVehiculeById(42L)).thenReturn(new Vehicule());
        when(service.modifierVehicule(demande)).thenAnswer(invocation -> {
            assertEquals(42L, demande.getIdVehicule());
            return enregistree;
        });

        ResponseEntity<Vehicule> reponse = controller.modifier(42L, demande);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(enregistree, reponse.getBody());
        verify(service).modifierVehicule(demande);
    }

    @Test
    void modifierEntiteAbsenteRetourne404SansEnregistrement() {
        Vehicule demande = new Vehicule();
        when(service.consulterVehiculeById(42L)).thenReturn(null);

        ResponseEntity<Vehicule> reponse = controller.modifier(42L, demande);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service, never()).modifierVehicule(any());
    }

    @Test
    void supprimerEntiteExistanteRetourne204() {
        when(service.consulterVehiculeById(42L)).thenReturn(new Vehicule());

        ResponseEntity<Void> reponse = controller.supprimer(42L);

        assertEquals(HttpStatus.NO_CONTENT, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service).supprimerVehiculeById(42L);
    }

    @Test
    void supprimerEntiteAbsenteRetourne404SansSuppression() {
        when(service.consulterVehiculeById(42L)).thenReturn(null);

        ResponseEntity<Void> reponse = controller.supprimer(42L);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service, never()).supprimerVehiculeById(anyLong());
    }
}
