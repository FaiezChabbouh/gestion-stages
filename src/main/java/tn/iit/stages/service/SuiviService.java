package tn.iit.stages.service;

import java.time.LocalDate;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.model.Suivi;
import tn.iit.stages.model.TypeSuivi;
import tn.iit.stages.repository.SuiviRepository;

@Service
@Transactional
@RequiredArgsConstructor
public class SuiviService {
    private final StageService stages;
    private final SuiviRepository suivis;

    public void ajouter(Long stageId, TypeSuivi type, LocalDate date, String texte, Integer avancement) {
        Suivi suivi = new Suivi();
        suivi.setStage(stages.stage(stageId));
        suivi.setType(type);
        suivi.setDate(date == null ? LocalDate.now() : date);
        suivi.setTexte(texte);
        if (type == TypeSuivi.AVANCEMENT && avancement != null) {
            suivi.getStage().setAvancement(Math.max(0, Math.min(100, avancement)));
        }
        suivis.save(suivi);
    }

    public void valider(Long stageId, Long suiviId) {
        Suivi suivi = suivi(stageId, suiviId);
        if (suivi.getType() == TypeSuivi.ETAPE) {
            suivi.setValide(true);
        }
    }

    public void retirer(Long stageId, Long suiviId) {
        suivis.delete(suivi(stageId, suiviId));
    }

    private Suivi suivi(Long stageId, Long suiviId) {
        return suivis.findById(suiviId)
                .filter(suivi -> suivi.getStage().getId().equals(stageId))
                .orElseThrow();
    }
}
