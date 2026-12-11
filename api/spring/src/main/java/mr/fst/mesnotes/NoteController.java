package mr.fst.mesnotes;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping("/api/notes")
    public List<NoteVue> notes(@RequestParam("etudiant") Long etudiantId) {
        return noteService.notesEtudiant(etudiantId);
    }

    @GetMapping("/api/notes/{id}")
    public NoteVue note(@PathVariable Long id) {
        return noteService.noteParId(id);
    }

    @GetMapping("/api/etudiants/{id}/moyenne")
    public Moyenne moyenne(@PathVariable Long id) {
        return noteService.moyenneEtudiant(id);
    }

    @PostMapping("/api/notes")
    public ResponseEntity<NoteVue> creer(@Valid @RequestBody NouvelleNote req) {
        NoteVue creee = noteService.creer(req);
        URI location = URI.create("/api/notes/" + creee.id());
        return ResponseEntity.created(location).body(creee);
    }

    @PatchMapping("/api/notes/{id}")
    public NoteVue corriger(@PathVariable Long id, @Valid @RequestBody Correction req) {
        return noteService.corriger(id, req);
    }

    @DeleteMapping("/api/notes/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        noteService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
