package tn.esprit.autoloc.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.service.IEmployeService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Appels directs : ni contexte Spring, ni serveur HTTP, ni base de donnees.
@ExtendWith(MockitoExtension.class)
class EmployeControllerTest {
    @Mock
    private IEmployeService service;
    @InjectMocks
    private EmployeController controller;

    @Test
    void ajouterRetourne200EtEntiteEnregistree() {
        Employe demande = new Employe();
        Employe enregistree = new Employe();
        enregistree.setIdEmploye(42L);
        when(service.ajouterEmploye(demande)).thenReturn(enregistree);

        ResponseEntity<Employe> reponse = controller.ajouter(demande);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(enregistree, reponse.getBody());
    }

    @Test
    void consulterTousRetourne200EtListe() {
        List<Employe> entites = List.of(new Employe(), new Employe());
        when(service.consulterEmployes()).thenReturn(entites);

        ResponseEntity<List<Employe>> reponse = controller.consulterTous();

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertEquals(entites, reponse.getBody());
    }

    @Test
    void consulterTousSansDonneesRetourne200EtListeVide() {
        when(service.consulterEmployes()).thenReturn(List.of());

        ResponseEntity<List<Employe>> reponse = controller.consulterTous();

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertEquals(List.of(), reponse.getBody());
    }

    @Test
    void consulterParIdExistantRetourne200() {
        Employe entite = new Employe();
        when(service.consulterEmployeById(42L)).thenReturn(entite);

        ResponseEntity<Employe> reponse = controller.consulterParId(42L);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(entite, reponse.getBody());
    }

    @Test
    void consulterParIdAbsentRetourne404() {
        when(service.consulterEmployeById(42L)).thenReturn(null);

        ResponseEntity<Employe> reponse = controller.consulterParId(42L);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
    }

    @Test
    void modifierUtiliseIdentifiantDuCheminEtRetourne200() {
        Employe demande = new Employe();
        demande.setIdEmploye(99L);
        Employe enregistree = new Employe();
        enregistree.setIdEmploye(42L);
        when(service.consulterEmployeById(42L)).thenReturn(new Employe());
        when(service.modifierEmploye(demande)).thenAnswer(invocation -> {
            assertEquals(42L, demande.getIdEmploye());
            return enregistree;
        });

        ResponseEntity<Employe> reponse = controller.modifier(42L, demande);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(enregistree, reponse.getBody());
        verify(service).modifierEmploye(demande);
    }

    @Test
    void modifierEntiteAbsenteRetourne404SansEnregistrement() {
        Employe demande = new Employe();
        when(service.consulterEmployeById(42L)).thenReturn(null);

        ResponseEntity<Employe> reponse = controller.modifier(42L, demande);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service, never()).modifierEmploye(any());
    }

    @Test
    void supprimerEntiteExistanteRetourne204() {
        when(service.consulterEmployeById(42L)).thenReturn(new Employe());

        ResponseEntity<Void> reponse = controller.supprimer(42L);

        assertEquals(HttpStatus.NO_CONTENT, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service).supprimerEmployeById(42L);
    }

    @Test
    void supprimerEntiteAbsenteRetourne404SansSuppression() {
        when(service.consulterEmployeById(42L)).thenReturn(null);

        ResponseEntity<Void> reponse = controller.supprimer(42L);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service, never()).supprimerEmployeById(anyLong());
    }
}
