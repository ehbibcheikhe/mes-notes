package mr.fst.mesnotes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NoteService {

    private final NoteRepository noteRepository;
    private final MatiereRepository matiereRepository;

    public NoteService(NoteRepository noteRepository, MatiereRepository matiereRepository) {
        this.noteRepository = noteRepository;
        this.matiereRepository = matiereRepository;
    }

    public List<NoteVue> notesEtudiant(Long etudiantId) {
        return noteRepository.findByEtudiantIdOrderById(etudiantId)
                .stream()
                .map(NoteVue::de)
                .toList();
    }

    public NoteVue noteParId(Long id) {
        Note note = noteRepository.findById(id).orElseThrow();
        return NoteVue.de(note);
    }

    public Moyenne moyenneEtudiant(Long etudiantId) {
        Double brute = noteRepository.moyenne(etudiantId);
        if (brute == null) {
            return new Moyenne(null, false);
        }
        double arrondie = BigDecimal.valueOf(brute)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
        return new Moyenne(arrondie, arrondie >= 10.0);
    }

    public NoteVue creer(NouvelleNote req) {
        Matiere matiere = matiereRepository.findById(req.matiereId())
                .orElseThrow(() -> new DonneeInvalide("Matière introuvable : " + req.matiereId()));

        Note note = new Note(
                req.etudiantId(),
                matiere,
                req.valeur().doubleValue(),
                req.commentaire()
        );
        Note enregistree = noteRepository.save(note);
        return NoteVue.de(enregistree);
    }

    @Transactional
    public NoteVue corriger(Long id, Correction req) {
        Note note = noteRepository.findById(id).orElseThrow();
        note.setValeur(req.valeur().doubleValue());
        return NoteVue.de(note);
    }

    public void supprimer(Long id) {
        Note note = noteRepository.findById(id).orElseThrow();
        noteRepository.delete(note);
    }
}
