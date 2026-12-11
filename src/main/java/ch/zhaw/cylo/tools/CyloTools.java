package ch.zhaw.cylo.tools;

import java.util.List;

import org.springframework.ai.tool.annotation.Tool;

import ch.zhaw.cylo.model.Cycle;
import ch.zhaw.cylo.model.Post;
import ch.zhaw.cylo.repository.CycleRepository;
import ch.zhaw.cylo.repository.ForumPostRepository;
import ch.zhaw.cylo.service.UserService;

public class CyloTools {

    private static final int DEFAULT_PERIOD_LENGTH = 5;
    private static final int DEFAULT_CYCLE_LENGTH = 28;
    private static final int DEFAULT_FOLLICULAR_PHASE_LENGTH = 11;
    private static final int DEFAULT_LUTEAL_PHASE_LENGTH = 11;
    private static final int DEFAULT_OVULATION_LENGTH = 1;

    private final CycleRepository cycleRepository;
    private final ForumPostRepository forumPostRepository;
    private final UserService userService;
    private final String userId;

    public CyloTools(CycleRepository cycleRepository, ForumPostRepository forumPostRepository, UserService userService,
            String userId) {
        this.cycleRepository = cycleRepository;
        this.forumPostRepository = forumPostRepository;
        this.userService = userService;
        this.userId = userId;
    }

    @Tool(description = "Standard Wert für Periodenlänge")
    public int getDefaultPeriodLength() {
        return DEFAULT_PERIOD_LENGTH;
    }

    @Tool(description = "Standard Wert für Zykluslänge")
    public int getDefaultCycleLength() {
        return DEFAULT_CYCLE_LENGTH;
    }

    @Tool(description = "Standard Wert für Follikelphase")
    public int getDefaultFollicularPhaseLength() {
        return DEFAULT_FOLLICULAR_PHASE_LENGTH;
    }

    @Tool(description = "Standard Wert für Lutealphase")
    public int getDefaultLutealPhaseLength() {
        return DEFAULT_LUTEAL_PHASE_LENGTH;
    }

    @Tool(description = "Standard Wert für Ovulation")
    public int getDefaultOvulationLength() {
        return DEFAULT_OVULATION_LENGTH;
    }

    @Tool(description = "Listet alle Zyklen des Nutzers auf")
    public List<Cycle> listAllCyclesFromUser() {
        return cycleRepository.findByUserId(userId);
    }

    @Tool(description = "Listet alle Forenposts des aktuellen Nutzers auf")
    public List<Post> listAllPostsFromUser() {
        return forumPostRepository.findByUserId(userId);
    }

    @Tool(description = "Datum der letzten Periode des Nutzers")
    public String getLastPeriodDate() {
        return cycleRepository.findByUserId(userId).stream()
                .flatMap(cycle -> cycle.getLogs().stream())
                .filter(log -> log.getCyclePhase() != null && log.getCyclePhase().name().equals("MENSTRUATION"))
                .map(log -> log.getDate().toString())
                .sorted((a, b) -> b.compareTo(a)) // neueste zuerst
                .findFirst()
                .orElse("Keine Daten gefunden");
    }
}
