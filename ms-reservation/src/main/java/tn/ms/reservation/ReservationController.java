package tn.ms.reservation;

import feign.FeignException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationRepository repo;
    private final CandidatClient candidatClient;

    public ReservationController(ReservationRepository repo, CandidatClient candidatClient) {
        this.repo = repo;
        this.candidatClient = candidatClient;
    }

    @GetMapping
    public List<Reservation> all() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        return repo.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Réservation introuvable: " + id)));
    }

    @GetMapping("/candidat/{candidatId}")
    public List<Reservation> byCandidat(@PathVariable Long candidatId) {
        return repo.findByCandidatId(candidatId);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody @Valid Reservation r) {
        // Appel inter-service : le candidat doit exister dans ms-candidats
        try {
            candidatClient.getCandidat(r.getCandidatId());
        } catch (FeignException.NotFound e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Candidat introuvable: " + r.getCandidatId()));
        } catch (FeignException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "ms-candidats indisponible"));
        }
        r.setId(null);
        if (r.getStatut() == null) {
            r.setStatut("EN_ATTENTE");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(r));
    }

    @PatchMapping("/{id}/statut")
    public ResponseEntity<?> changerStatut(@PathVariable Long id, @RequestParam String statut) {
        return repo.findById(id).<ResponseEntity<?>>map(r -> {
            r.setStatut(statut);
            return ResponseEntity.ok(repo.save(r));
        }).orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Réservation introuvable: " + id)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        repo.deleteById(id);
    }
}
