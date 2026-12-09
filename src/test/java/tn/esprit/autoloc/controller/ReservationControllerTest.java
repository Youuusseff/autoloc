package tn.esprit.autoloc.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.service.IReservationService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Appels directs : ni contexte Spring, ni serveur HTTP, ni base de donnees.
@ExtendWith(MockitoExtension.class)
class ReservationControllerTest {
    @Mock
    private IReservationService service;
    @InjectMocks
    private ReservationController controller;

    @Test
    void ajouterRetourne200EtEntiteEnregistree() {
        Reservation demande = new Reservation();
        Reservation enregistree = new Reservation();
        enregistree.setIdReservation(42L);
        when(service.ajouterReservation(demande)).thenReturn(enregistree);

        ResponseEntity<Reservation> reponse = controller.ajouter(demande);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(enregistree, reponse.getBody());
    }

    @Test
    void consulterTousRetourne200EtListe() {
        List<Reservation> entites = List.of(new Reservation(), new Reservation());
        when(service.consulterReservations()).thenReturn(entites);

        ResponseEntity<List<Reservation>> reponse = controller.consulterTous();

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertEquals(entites, reponse.getBody());
    }

    @Test
    void consulterTousSansDonneesRetourne200EtListeVide() {
        when(service.consulterReservations()).thenReturn(List.of());

        ResponseEntity<List<Reservation>> reponse = controller.consulterTous();

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertEquals(List.of(), reponse.getBody());
    }

    @Test
    void consulterParIdExistantRetourne200() {
        Reservation entite = new Reservation();
        when(service.consulterReservationById(42L)).thenReturn(entite);

        ResponseEntity<Reservation> reponse = controller.consulterParId(42L);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(entite, reponse.getBody());
    }

    @Test
    void consulterParIdAbsentRetourne404() {
        when(service.consulterReservationById(42L)).thenReturn(null);

        ResponseEntity<Reservation> reponse = controller.consulterParId(42L);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
    }

    @Test
    void modifierUtiliseIdentifiantDuCheminEtRetourne200() {
        Reservation demande = new Reservation();
        demande.setIdReservation(99L);
        Reservation enregistree = new Reservation();
        enregistree.setIdReservation(42L);
        when(service.consulterReservationById(42L)).thenReturn(new Reservation());
        when(service.modifierReservation(demande)).thenAnswer(invocation -> {
            assertEquals(42L, demande.getIdReservation());
            return enregistree;
        });

        ResponseEntity<Reservation> reponse = controller.modifier(42L, demande);

        assertEquals(HttpStatus.OK, reponse.getStatusCode());
        assertSame(enregistree, reponse.getBody());
        verify(service).modifierReservation(demande);
    }

    @Test
    void modifierEntiteAbsenteRetourne404SansEnregistrement() {
        Reservation demande = new Reservation();
        when(service.consulterReservationById(42L)).thenReturn(null);

        ResponseEntity<Reservation> reponse = controller.modifier(42L, demande);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service, never()).modifierReservation(any());
    }

    @Test
    void supprimerEntiteExistanteRetourne204() {
        when(service.consulterReservationById(42L)).thenReturn(new Reservation());

        ResponseEntity<Void> reponse = controller.supprimer(42L);

        assertEquals(HttpStatus.NO_CONTENT, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service).supprimerReservationById(42L);
    }

    @Test
    void supprimerEntiteAbsenteRetourne404SansSuppression() {
        when(service.consulterReservationById(42L)).thenReturn(null);

        ResponseEntity<Void> reponse = controller.supprimer(42L);

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNull(reponse.getBody());
        verify(service, never()).supprimerReservationById(anyLong());
    }
}
