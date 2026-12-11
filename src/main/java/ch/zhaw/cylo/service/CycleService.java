package ch.zhaw.cylo.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.zhaw.cylo.model.Cycle;
import ch.zhaw.cylo.model.CyclePhase;
import ch.zhaw.cylo.model.CycleState;
import ch.zhaw.cylo.model.Log;
import ch.zhaw.cylo.model.Tipp;
import ch.zhaw.cylo.model.Tipps;
import ch.zhaw.cylo.repository.ArchivedTippRepository;
import ch.zhaw.cylo.repository.CycleRepository;
import ch.zhaw.cylo.repository.ForumPostRepository;
import ch.zhaw.cylo.repository.LogRepository;
import ch.zhaw.cylo.tools.CyloTools;

@Service
public class CycleService {

    @Autowired
    private CycleRepository cycleRepository;

    @Autowired
    private LogRepository logRepository;

    @Autowired
    private ChatClient chatClient;

    @Autowired
    private UserService userService;

    @Autowired
    private ForumPostRepository forumPostRepository;

    @Autowired
    private ArchivedTippRepository archivedTippRepository;

    public List<Cycle> getAllCyclesFromUser(String userId) {
        return cycleRepository.findByUserId(userId);
    }

    public Log createLog(Log log) {
        return logRepository.save(log);
    }

    public Cycle createCycle(Cycle cycle) {
        return cycleRepository.save(cycle);
    }

    public List<Cycle> getAllCycles() {
        return cycleRepository.findAll();
    }

    public Cycle getCycleById(String cycleId) {
        return cycleRepository.findById(cycleId).orElse(null);
    }

    public void deleteCycle(Cycle cycle) {
        cycleRepository.deleteById(cycle.getId());
    }

    public void deleteAllCycles() {
        cycleRepository.deleteAll();
    }

    public Cycle updateCycle(Cycle cycle) {
        return cycleRepository.save(cycle);
    }

    public List<CyclePhase> calculatePhaseWithChatGPT(int cycleLength, Log startLog) {
        // z.B. simplifiziert: GPT ruft Liste an Phasen zurück (dieses Beispiel ist
        // symbolisch)
        // In Realität würdest du ein passendes Prompt an GPT senden und daraus die
        // Liste parsen
        List<CyclePhase> phases = new ArrayList<>();
        for (int i = 1; i <= cycleLength; i++) {
            phases.add(calculatePhase(i)); // fallback, du kannst stattdessen GPT-Ergebnis einsetzen
        }
        return phases;
    }

    public int getCurrentDay(String userId) {
        Cycle cycle = cycleRepository.findTopByUserIdOrderByStartDateDesc(userId);
        if (cycle == null)
            return 0;

        LocalDate start = LocalDate.parse(cycle.getStartDate());
        long daysBetween = ChronoUnit.DAYS.between(start, LocalDate.now());
        return (int) daysBetween + 1;
    }

    public Cycle getCurrentCycle(String userId) {
        List<Cycle> cycles = getAllCyclesFromUser(userId);
        return cycles.stream()
                .filter(c -> c.getCycleState() == CycleState.CURRENT)
                .findFirst()
                .orElse(null);
    }

    // neuen zyklus erstellen

    public CyclePhase getCurrentPhase(String userId) {
        int day = getCurrentDay(userId);
        return calculatePhase(day); // direkt die zentrale Methode verwenden
    }

    public List<Log> generateLogs(int cycleLength) {
        List<Log> logs = new ArrayList<>();
        for (int i = 0; i < cycleLength; i++) {
            int day = i + 1;
            CyclePhase cyclePhase = calculatePhase(day);

            Log log = new Log();
            log.setMoods(new ArrayList<>());
            log.setEnergyLevel(5);
            log.setThoughts("");
            log.setWasActive(false);
            log.setActivity("");
            log.setCyclePhase(cyclePhase);
            log.setDay(day);
            log.setDate(LocalDate.now().plusDays(i));

            logs.add(log);
        }
        return logs;
    }

    public CyclePhase calculatePhase(int dayInCycle) {
        if (dayInCycle <= 5)
            return CyclePhase.MENSTRUATION;
        else if (dayInCycle <= 13)
            return CyclePhase.FOLLICULAR;
        else if (dayInCycle == 14)
            return CyclePhase.OVULATION;
        else
            return CyclePhase.LUTEAL;
    }

    public Cycle createAndInitializeCycle(String userId, String startDate, int cycleLength, CycleState cycleState,
            boolean useChatGptForPhases) {

        // Logs generieren
        List<Log> logs = generateLogs(cycleLength);

        // Optional GPT-basierte Phasen bestimmen
        if (useChatGptForPhases && !logs.isEmpty()) {
            Log startLog = logs.get(0);
            List<CyclePhase> phases = calculatePhaseWithChatGPT(cycleLength, startLog);
            for (int i = 0; i < logs.size(); i++) {
                logs.get(i).setCyclePhase(phases.get(i));
            }
        }

        // Logs mit Startdatum verbinden
        LocalDate start = LocalDate.parse(startDate);
        for (int i = 0; i < logs.size(); i++) {
            logs.get(i).setDate(start.plusDays(i));
        }

        // Zyklus zusammenbauen
        Cycle newCycle = new Cycle();
        newCycle.setUserId(userId);
        newCycle.setStartDate(startDate);
        newCycle.setCycleLength(cycleLength);
        newCycle.setCycleState(cycleState);
        newCycle.setLogs(logs);

        updatePreviousCycleEndDate(userId, start);

        return createCycle(newCycle);
    }

    public String calculateTipp(String tippTitle, String userId, CyclePhase cyclePhase, int cycleLength) {
        try {
            String content = chatClient
                    .prompt("Du bist eine erfahrene Zyklus-Coachin mit tiefem Wissen über den weiblichen Zyklus. "
                            + "Erstelle einen originellen, hilfreichen und motivierenden Tipp zur Kategorie „"
                            + tippTitle + "“, passend zur Zyklusphase " + cyclePhase.name() + ". "
                            + "Die Nutzerin befindet sich an Tag " + cycleLength
                            + " ihres Zyklus. Nutze vergangene Logs, Zyklusdaten und typische Bedürfnisse dieser Phase. "
                            + "Gestalte **jeden Tipp anders**, ohne generische Einleitungen wie 'Nutze die Zeit...' oder 'In dieser Phase...'. "
                            + "Der Tipp soll direkt, konkret, ca. 150 Zeichen lang sein, in der **Du-Form** und mit einem kleinen motivierenden Effekt. "
                            + "Verwende **verschiedene Satzmuster und Formulierungen** in jedem Tipp, auch über mehrere Kategorien hinweg. ohne Emojis")
                    .tools(new CyloTools(cycleRepository, forumPostRepository, userService, userId))
                    .call()
                    .content();

            System.out.println("ChatGPT Antwort: " + content);
            return content;
        } catch (Exception e) {
            System.out.println("Fehler beim Bestimmen der Zyklusphasen: " + e.getMessage());
            return "";
        }
    }

    public Tipps getDailyTipps(String userId) {
        try {
            Cycle currentCycle = getCurrentCycle(userId);
            if (currentCycle == null) {
                return new Tipps(Collections.emptyList(), CyclePhase.IDK, 0);
            }

            int currentDay = getCurrentDay(userId);
            CyclePhase phase = calculatePhase(currentDay);

            String prompt = "Du bist Expertin für den weiblichen Zyklus und verstehst, wie sich jede Phase auf Körper und Alltag auswirkt. "
                    + "Formuliere einen nützlichen Tipp für eine Nutzerin, die sich heute ("
                    + LocalDate.now() + ") in der Phase " + phase.name()
                    + " und an Zyklustag " + currentDay + " befindet. "
                    + "Nutze vergangene Logs und Zyklusdaten. "
                    + "Der Tipp soll kurz (~100 Zeichen), konkret und direkt in der Du-Form sein."
                    + "der Tipp soll der Nutzerin einen aha Effekt geben und sie motivieren. ";

            String tippText = chatClient
                    .prompt(prompt)
                    .tools(new CyloTools(cycleRepository, forumPostRepository, userService, userId))
                    .call()
                    .content();

            Tipp tipp = new Tipp("Tipp des Tages", tippText);
            List<Tipp> list = Collections.singletonList(tipp);

            return new Tipps(list, phase, currentDay);

        }

        catch (Exception e) {
            System.out.println(" Fehler beim Generieren des Tipps: " + e.getMessage());
            return new Tipps(Collections.emptyList(), CyclePhase.IDK, 0);
        }

    }

    private void updatePreviousCycleEndDate(String userId, LocalDate newStartDate) {
        Cycle previous = cycleRepository.findTopByUserIdAndStartDateBeforeOrderByStartDateDesc(
                userId,
                newStartDate.toString());

        if (previous != null) {
            LocalDate newEnd = newStartDate.minusDays(1);
            long length = ChronoUnit.DAYS.between(LocalDate.parse(previous.getStartDate()), newEnd) + 1;

            // Sonderfall: negativer oder null-Zyklus → löschen
            if (length <= 0) {
                cycleRepository.delete(previous);
                return;
            }

            previous.setCycleLength((int) length);
            previous.setLogs(previous.getLogs().stream()
                    .filter(log -> !LocalDate.parse(log.getDate().toString()).isAfter(newEnd))
                    .toList());
            cycleRepository.save(previous);
        }
    }

}