package tn.ms.candidats;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/candidats")
public class CandidatController {

    private final CandidatRepository repo;

    public CandidatController(CandidatRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Candidat> all() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Candidat get(@PathVariable Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidat introuvable"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Candidat create(@RequestBody @Valid Candidat c) {
        c.setId(null);
        return repo.save(c);
    }

    @PutMapping("/{id}")
    public Candidat update(@PathVariable Long id, @RequestBody @Valid Candidat c) {
        Candidat existing = get(id);
        existing.setNom(c.getNom());
        existing.setPrenom(c.getPrenom());
        existing.setEmail(c.getEmail());
        return repo.save(existing);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        repo.deleteById(id);
    }
}
