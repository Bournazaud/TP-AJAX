package pharmacie.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import pharmacie.dao.MedicamentRepository;
import pharmacie.entity.Categorie;
import pharmacie.entity.Fournisseur;
import pharmacie.entity.Medicament;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ApprovisionnementService {

    @Autowired
    private MedicamentRepository medicamentRepository;

    @Autowired
    private JavaMailSender mailSender;

    public List<Fournisseur> lancerApprovisionnement() {
        List<Medicament> medicamentsAReapprovisionner = medicamentRepository.findAllToReorder();

        Map<Fournisseur, List<Medicament>> medicamentsParFournisseur = medicamentsAReapprovisionner.stream()
                .flatMap(medicament -> medicament.getCategorie().getFournisseurs().stream()
                        .map(fournisseur -> new Object[]{fournisseur, medicament}))
                .collect(Collectors.groupingBy(
                        pair -> (Fournisseur) pair[0],
                        Collectors.mapping(pair -> (Medicament) pair[1], Collectors.toList())
                ));

        return medicamentsParFournisseur.entrySet().stream()
                .filter(entry -> envoyerEmail(entry.getKey(), entry.getValue()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private boolean envoyerEmail(Fournisseur fournisseur, List<Medicament> medicaments) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(fournisseur.getEmail());
            helper.setSubject("Demande de devis pour réapprovisionnement");

            String emailContent = buildEmailContent(fournisseur, medicaments);
            helper.setText(emailContent, true);

            mailSender.send(message);
            return true;
        } catch (Exception e) {
            // Gérer l'exception (par exemple, logger l'erreur)
            System.err.println("Erreur lors de l'envoi de l'email à " + fournisseur.getEmail() + " : " + e.getMessage());
            return false;
        }
    }

    private String buildEmailContent(Fournisseur fournisseur, List<Medicament> medicaments) {
        StringBuilder content = new StringBuilder("Bonjour " + fournisseur.getNom() + ",<br/><br/>");
        content.append("Pourriez-vous nous fournir un devis pour les médicaments suivants :<br/><br/>");

        Map<Categorie, List<Medicament>> medicamentsParCategorie = medicaments.stream()
                .collect(Collectors.groupingBy(Medicament::getCategorie));

        medicamentsParCategorie.forEach((categorie, medocs) -> {
            content.append("<b>").append(categorie.getLibelle()).append("</b><ul>");
            medocs.forEach(medicament -> content.append("<li>").append(medicament.getNom()).append("</li>"));
            content.append("</ul>");
        });

        content.append("<br/>Cordialement,<br/>Votre Pharmacie");
        return content.toString();
    }
}
