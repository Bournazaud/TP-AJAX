package pharmacie.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pharmacie.entity.Fournisseur;
import pharmacie.service.ApprovisionnementService;

import java.util.List;

@RestController
@RequestMapping("/api/approvisionnement")
public class ApprovisionnementController {

    @Autowired
    private ApprovisionnementService approvisionnementService;

    @PostMapping("/lancer")
    public ResponseEntity<?> lancerApprovisionnement() {
        try {
            List<Fournisseur> fournisseursContactes = approvisionnementService.lancerApprovisionnement();
            return ResponseEntity.ok(fournisseursContactes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors du lancement de l'approvisionnement: " + e.getMessage());
        }
    }
}
