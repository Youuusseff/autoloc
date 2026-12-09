package tn.esprit.autoloc.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.service.IMaintenanceService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Appels directs : ni contexte Spring, ni serveur HTTP, ni base de donnees.
@ExtendWith(MockitoExtension.class)
class MaintenanceControllerTest {
    @Mock
    private IMaintenanceService service;
    @InjectMocks
    private MaintenanceController controller;

    @Test
    void ajouterRetourne200EtEntiteEnregistree() {
        Maintenance demande = new Maintenance();
        Maintenance enregistree = new Maintenance();
        enregistree.setIdMaintenance(42L);
        when(service.ajouterMaintenance(demande)).thenReturn(enregistree);

        ResponseEntity<Maintenance> reponse = controller.ajouter(demande);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(enregistree, reponse.getBody());
    }

    @Test
    void consulterTousRetourne200EtListe() {
        List<Maintenance> entites = List.of(new Maintenance(), new Maintenance());
        when(service.consulterMaintenances()).thenReturn(entites);

        ResponseEntity<List<Maintenance>> reponse = controller.consulterTous();

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertEquals(entites, reponse.getBody());
    }

    @Test
    void consulterTousSansDonneesRetourne200EtListeVide() {
        when(service.consulterMaintenances()).thenReturn(List.of());

        ResponseEntity<List<Maintenance>> reponse = controller.consulterTous();

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertEquals(List.of(), reponse.getBody());
    }

    @Test
    void consulterParIdExistantRetourne200() {
        Maintenance entite = new Maintenance();
        when(service.consulterMaintenanceById(42L)).thenReturn(entite);

        ResponseEntity<Maintenance> reponse = controller.consulterParId(42L);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(entite, reponse.getBody());
    }

    @Test
    void consulterParIdAbsentRetourne404() {
        when(service.consulterMaintenanceById(42L)).thenReturn(null);

        ResponseEntity<Maintenance> reponse = controller.consulterParId(42L);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
    }

    @Test
    void modifierUtiliseIdentifiantDuCheminEtRetourne200() {
        Maintenance demande = new Maintenance();
        demande.setIdMaintenance(99L);
        Maintenance enregistree = new Maintenance();
        enregistree.setIdMaintenance(42L);
        when(service.consulterMaintenanceById(42L)).thenReturn(new Maintenance());
        when(service.modifierMaintenance(demande)).thenAnswer(invocation -> {
            assertEquals(42L, demande.getIdMaintenance());
            return enregistree;
        });

        ResponseEntity<Maintenance> reponse = controller.modifier(42L, demande);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(enregistree, reponse.getBody());
        verify(service).modifierMaintenance(demande);
    }

    @Test
    void modifierEntiteAbsenteRetourne404SansEnregistrement() {
        Maintenance demande = new Maintenance();
        when(service.consulterMaintenanceById(42L)).thenReturn(null);

        ResponseEntity<Maintenance> reponse = controller.modifier(42L, demande);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service, never()).modifierMaintenance(any());
    }

    @Test
    void supprimerEntiteExistanteRetourne204() {
        when(service.consulterMaintenanceById(42L)).thenReturn(new Maintenance());

        ResponseEntity<Void> reponse = controller.supprimer(42L);

        assertEquals(HttpStatus.NO_CONTENT, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service).supprimerMaintenanceById(42L);
    }

    @Test
    void supprimerEntiteAbsenteRetourne404SansSuppression() {
        when(service.consulterMaintenanceById(42L)).thenReturn(null);

        ResponseEntity<Void> reponse = controller.supprimer(42L);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service, never()).supprimerMaintenanceById(anyLong());
    }
}
