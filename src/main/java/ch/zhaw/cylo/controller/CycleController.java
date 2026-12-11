package ch.zhaw.cylo.controller;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ch.zhaw.cylo.model.Cycle;
import ch.zhaw.cylo.model.CycleCreateDTO;
import ch.zhaw.cylo.model.CycleDeleteDTO;
import ch.zhaw.cylo.model.CyclePhase;
import ch.zhaw.cylo.model.CycleState;
import ch.zhaw.cylo.model.Log;
import ch.zhaw.cylo.model.LogUpdateDTO;
import ch.zhaw.cylo.model.MoodState;
import ch.zhaw.cylo.model.MoodStateDTO;
import ch.zhaw.cylo.model.Tipp;
import ch.zhaw.cylo.model.Tipps;
import ch.zhaw.cylo.service.CycleService;
import ch.zhaw.cylo.service.UserService;

@RestController
@RequestMapping("/api/cycle")
public class CycleController {

    @Autowired
    private CycleService cycleService;
    @Autowired
    private UserService userService;

    private final String[] TIPP_CATEGORIES = { // auch als enum möglich
            "Ernährung",
            "Bewegung",
            "Wohlbefinden"
    };

    @GetMapping("/today")
    public ResponseEntity<Map<String, Object>> getToday() {
        try {
            String userId = userService.getCurrentUserId();
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            Cycle currentCycle;
            try {
                currentCycle = cycleService.getCurrentCycle(userId);
                if (currentCycle == null) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
                }
            } catch (Exception e) {
                System.out.println("Fehler beim Abrufen des aktuellen Zyklus: " + e.getMessage());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // bewusst 404, nicht 500
            }

            LocalDate startDate = LocalDate.parse(currentCycle.getStartDate());
            LocalDate today = LocalDate.now();
            if (today.isBefore(startDate)) {
                System.out.println("Heutiges Datum liegt vor Zyklusstart.");
                Map<String, Object> result = new HashMap<>();
                result.put("error", "Heutiges Datum liegt vor dem Zyklusstart.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
            }

            int dayInCycle = (int) ChronoUnit.DAYS.between(startDate, today) + 1;

            // Stelle sicher, dass alle Logs bis dayInCycle vorhanden sind
            for (int i = 1; i <= dayInCycle; i++) {
                final int day = i;
                boolean exists = currentCycle.getLogs().stream()
                        .anyMatch(log -> log.getDay() == day);

                if (!exists) {
                    Log newLog = new Log();
                    newLog.setDay(day);
                    newLog.setMoods(new ArrayList<>());
                    newLog.setEnergyLevel(5);
                    newLog.setThoughts("");
                    newLog.setWasActive(false);
                    newLog.setActivity("");
                    newLog.setCyclePhase(cycleService.calculatePhase(day));
                    currentCycle.getLogs().add(newLog);
                }

            }

            // Zykluslänge anpassen, falls notwendig
            if (currentCycle.getCycleLength() < dayInCycle) {
                currentCycle.setCycleLength(dayInCycle);
            }

            cycleService.updateCycle(currentCycle);

            // Hole das Log für heute (nachdem sichergestellt wurde, dass es existiert)
            Log todayLog = currentCycle.getLogs().stream()
                    .filter(log -> log.getDay() == dayInCycle)
                    .findFirst()
                    .orElse(null); // sollte jetzt eigentlich nie null sein

            CyclePhase phaseEnum = CyclePhase.IDK;

            if (todayLog != null) {
                if (todayLog.getCyclePhase() != null) {
                    phaseEnum = todayLog.getCyclePhase();
                } else if (dayInCycle >= 1 && dayInCycle <= 5) {
                    phaseEnum = CyclePhase.MENSTRUATION;
                    todayLog.setCyclePhase(phaseEnum);
                    cycleService.updateCycle(currentCycle);
                }
            }

            String phase = phaseEnum.name();

            Map<String, Object> result = new HashMap<>();
            result.put("day", dayInCycle);
            result.put("phase", phase);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            System.out.println("Fehler in getToday(): " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/create")
    public ResponseEntity<Cycle> createCycle(@RequestBody CycleCreateDTO cycleCreateDTO) {
        try {
            String userId = userService.getCurrentUserId();
            if (userId == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            String startDate = cycleCreateDTO.getStartDate();
            if (startDate == null || startDate.isEmpty()) {
                startDate = LocalDate.now().toString();
            }

            int cycleLength = cycleCreateDTO.getCycleLength();
            List<Cycle> cycles = cycleService.getAllCyclesFromUser(userId);

            // Falls keine Länge angegeben: Versuche, sie zu schätzen
            if (cycleLength <= 0) {
                LocalDate start = LocalDate.parse(startDate);
                LocalDate nextCycleStart = cycles.stream()
                        .map(c -> LocalDate.parse(c.getStartDate()))
                        .filter(d -> d.isAfter(start))
                        .min(LocalDate::compareTo)
                        .orElse(LocalDate.now());
                cycleLength = (int) ChronoUnit.DAYS.between(start, nextCycleStart) + 1;
            }

            // Setze alten Cycle auf COMPLETED
            // CycleState setzen je nach Datum
            CycleState stateForNewCycle = CycleState.COMPLETED; // Default: nur archivieren

            LocalDate newStart = LocalDate.parse(startDate);

            // Finde bestehenden CURRENT-Zyklus
            Cycle currentCycle = cycles.stream()
                    .filter(c -> c.getCycleState() == CycleState.CURRENT)
                    .findFirst()
                    .orElse(null);

            // Falls neuer Zyklus aktueller ist → alten abschließen
            if (currentCycle != null) {
                LocalDate currentStart = LocalDate.parse(currentCycle.getStartDate());
                if (newStart.isAfter(currentStart)) {
                    int newLength = (int) ChronoUnit.DAYS.between(currentStart, newStart);
                    currentCycle.setCycleLength(newLength);
                    currentCycle.setCycleState(CycleState.COMPLETED);
                    cycleService.updateCycle(currentCycle);
                    stateForNewCycle = CycleState.CURRENT;
                }
            } else {
                // Kein aktueller → neuen als CURRENT markieren
                stateForNewCycle = CycleState.CURRENT;
            }

            // Neuen Zyklus erstellen (mit optionalen Logs)
            Cycle newCycle = cycleService.createAndInitializeCycle(
                    userId,
                    startDate,
                    cycleLength,
                    stateForNewCycle,
                    true // logs generieren lassen
            );

            return new ResponseEntity<>(newCycle, HttpStatus.CREATED);

        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/getLogData")
    public ResponseEntity<Log> getLog(@RequestParam String date) {
        try {
            String userId = userService.getCurrentUserId();
            if (userId == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            List<Cycle> cycles = cycleService.getAllCyclesFromUser(userId);
            for (Cycle cycle : cycles) {
                LocalDate startDate = LocalDate.parse(cycle.getStartDate());
                LocalDate logDate = LocalDate.parse(date);
                if (!logDate.isBefore(startDate) && !logDate.isAfter(startDate.plusDays(cycle.getCycleLength() - 1))) {
                    for (Log log : cycle.getLogs()) {
                        if (log.getDay() == (int) ChronoUnit.DAYS.between(startDate, logDate) + 1) {
                            return new ResponseEntity<>(log, HttpStatus.OK);
                        }
                    }
                }
            }
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/allMoods")
    public ResponseEntity<List<MoodStateDTO>> getAllMoods() {
        try {
            String userId = userService.getCurrentUserId();
            if (userId == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            // Liste von allen MoodState Values mit ihren Namen und Farben
            List<MoodStateDTO> allMoods = new ArrayList<>();
            for (MoodState moodState : MoodState.values()) {
                allMoods.add(new MoodStateDTO(moodState.getMood(), moodState.getColor(), moodState.getValue()));
            }

            return new ResponseEntity<>(allMoods, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/removeAllCycles")
    public ResponseEntity<Void> removeAllCycles() {
        try {
            String userId = userService.getCurrentUserId();
            if (userId == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            List<Cycle> cycles = cycleService.getAllCyclesFromUser(userId);
            for (Cycle cycle : cycles) {
                cycleService.deleteCycle(cycle);
            }
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/tipps")
    public ResponseEntity<Tipps> getTipps() {
        try {
            String userId = userService.getCurrentUserId();
            if (userId == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            // Erst den aktuellen Zyklus holen
            Cycle currentCycle = cycleService.getCurrentCycle(userId);
            if (currentCycle == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            int cycleLength = currentCycle.getCycleLength();
            int day = cycleService.getCurrentDay(userId);
            CyclePhase cyclePhase = cycleService.getCurrentPhase(userId);

            // Tipps generieren
            List<Tipp> tipps = new ArrayList<>();
            for (String tipp_category : TIPP_CATEGORIES) {
                String tipp = cycleService.calculateTipp(tipp_category, userId, cyclePhase, cycleLength);
                tipps.add(new Tipp(tipp_category, tipp));
            }

            // Log des heutigen Tages holen
            List<Log> logs = currentCycle.getLogs();
            Log todayLog = logs.stream()
                    .filter(log -> log.getDay() == day)
                    .findFirst()
                    .orElse(null);

            CyclePhase currentPhase = todayLog != null ? todayLog.getCyclePhase() : CyclePhase.IDK;

            // Antwortobjekt bauen
            Tipps tippResponse = new Tipps();
            tippResponse.setTipps(tipps);
            tippResponse.setCyclePhase(currentPhase);
            tippResponse.setCycleLength(cycleLength);

            return new ResponseEntity<>(tippResponse, HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/cyclesOfMonth")
    public ResponseEntity<List<Cycle>> getCyclesOfMonth(
            @RequestParam int year,
            @RequestParam int month) {
        try {
            String userId = userService.getCurrentUserId();
            if (userId == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            List<Cycle> allCycles = cycleService.getAllCyclesFromUser(userId);
            List<Cycle> cyclesInMonth = new ArrayList<>();

            for (Cycle cycle : allCycles) {
                LocalDate cycleStartDate = LocalDate.parse(cycle.getStartDate());
                LocalDate cycleEndDate = cycleStartDate.plusDays(cycle.getCycleLength() - 1);

                // Überprüfen, ob Zyklus im angegebenen Monat und Jahr "reinragt"
                boolean overlapsMonth = (cycleStartDate.getYear() < year ||
                        (cycleStartDate.getYear() == year && cycleStartDate.getMonthValue() <= month)) &&
                        (cycleEndDate.getYear() > year ||
                                (cycleEndDate.getYear() == year && cycleEndDate.getMonthValue() >= month));

                if (overlapsMonth) {
                    cyclesInMonth.add(cycle);
                }
            }

            System.out.println("Gefundene Zyklen im Monat " + month + ": " + cyclesInMonth.size());
            if (!cyclesInMonth.isEmpty()) {
                System.out.println("Erster Zyklus startet am: " + cyclesInMonth.get(0).getStartDate());
            }

            return new ResponseEntity<>(cyclesInMonth, HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/updatePeriod")
    public ResponseEntity<Void> updatePeriod(@RequestBody Map<String, Object> request) {
        try {
            String userId = userService.getCurrentUserId();
            if (userId == null)
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);

            String dateStr = (String) request.get("date");
            Boolean isPeriod = (Boolean) request.get("isPeriod");
            if (dateStr == null || isPeriod == null)
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);

            LocalDate givenDate = LocalDate.parse(dateStr);
            List<Cycle> cycles = cycleService.getAllCyclesFromUser(userId);

            Cycle matchingCycle = null;
            for (Cycle cycle : cycles) {
                LocalDate start = LocalDate.parse(cycle.getStartDate());
                LocalDate end = start.plusDays(cycle.getCycleLength() - 1);
                if (!givenDate.isBefore(start) && !givenDate.isAfter(end)) {
                    matchingCycle = cycle;
                    break;
                }
            }

            if (matchingCycle != null) {
                int dayInCycle = (int) ChronoUnit.DAYS.between(LocalDate.parse(matchingCycle.getStartDate()), givenDate)
                        + 1;
                Log log = matchingCycle.getLogs().stream()
                        .filter(l -> l.getDay() == dayInCycle)
                        .findFirst()
                        .orElse(null);
                if (log == null)
                    return new ResponseEntity<>(HttpStatus.NOT_FOUND);
                log.setCyclePhase(isPeriod ? CyclePhase.MENSTRUATION : CyclePhase.FOLLICULAR);
                // ❗ Nur diesen einen Tag updaten – keine weiteren!
                cycleService.updateCycle(matchingCycle);
                return new ResponseEntity<>(HttpStatus.OK);
            } else {
                int standardLength = 28;

                CycleState newCycleState = CycleState.COMPLETED;
                // check if there is a current cycle
                Cycle currentCycle = null;
                for (Cycle cycle : cycles) {
                    if (cycle.getCycleState() == CycleState.CURRENT) {
                        currentCycle = cycle;
                        break;
                    }
                }
                if (currentCycle == null)
                    newCycleState = CycleState.CURRENT;

                cycleService.createAndInitializeCycle(userId, givenDate.toString(), standardLength, newCycleState,
                        false);
                return new ResponseEntity<>(HttpStatus.CREATED);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/logs")
    public ResponseEntity<List<Log>> getLogsForCycle(@RequestParam String cycleId) {
        try {
            String userId = userService.getCurrentUserId();
            if (userId == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            Cycle cycle = cycleService.getCycleById(cycleId);
            if (cycle == null || !cycle.getUserId().equals(userId)) { // 🔒 <--- Ergänzung hier
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            return new ResponseEntity<>(cycle.getLogs(), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PatchMapping("/addLog")
    public ResponseEntity<Void> addLogToCycle(@RequestParam String cycleId, @RequestBody Log logUpdate) {
        try {
            String userId = userService.getCurrentUserId();
            if (userId == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            Cycle cycle = cycleService.getCycleById(cycleId);
            if (cycle == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            int day = logUpdate.getDay();
            boolean found = false;

            for (Log log : cycle.getLogs()) {
                if (log.getDay() == day) {
                    log.setMoods(logUpdate.getMoods());
                    log.setThoughts(logUpdate.getThoughts());
                    log.setEnergyLevel(logUpdate.getEnergyLevel());
                    log.setWasActive(logUpdate.getWasActive());
                    log.setActivity(logUpdate.getActivity());
                    log.setCyclePhase(logUpdate.getCyclePhase());
                    found = true;
                    break;
                }
            }

            if (!found) {
                System.out.println("Kein Log gefunden für Tag: " + day);
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }

            cycleService.updateCycle(cycle);
            return new ResponseEntity<>(HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/delete")
    public ResponseEntity<Void> deleteCycle(@RequestBody CycleDeleteDTO cycleDeleteDTO) {
        try {
            String userId = userService.getCurrentUserId();
            if (userId == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            List<Cycle> cycles = cycleService.getAllCyclesFromUser(userId);
            Cycle cycleToDelete = null;

            // finde löschenden Zyklus
            for (int i = 0; i < cycles.size(); i++) {
                if (cycles.get(i).getStartDate().equals(cycleDeleteDTO.getCycleDeleteDate())) {
                    cycleToDelete = cycles.get(i);
                    break;
                }
            }

            if (cycleToDelete == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            // Anzhl Tage, die wir an den vorherigen Zyklus anhängen
            int daysToAdd = cycleToDelete.getCycleLength();

            Cycle previousCycle = null;
            for (int i = 0; i < cycles.size(); i++) {
                Cycle c = cycles.get(i);
                if (!c.getStartDate().equals(cycleToDelete.getStartDate())) {
                    LocalDate deleteStart = LocalDate.parse(cycleToDelete.getStartDate());
                    LocalDate currentStart = LocalDate.parse(c.getStartDate());
                    if (currentStart.isBefore(deleteStart)) {
                        if (previousCycle == null
                                || currentStart.isAfter(LocalDate.parse(previousCycle.getStartDate()))) {
                            previousCycle = c;
                        }
                    }
                }
            }

            if (previousCycle != null) {
                int currentSize = previousCycle.getLogs().size();
                for (int i = 0; i < daysToAdd; i++) {
                    Log newLog = new Log();
                    newLog.setDay(currentSize + i + 1);
                    previousCycle.getLogs().add(newLog);
                }
                cycleService.updateCycle(previousCycle);
            }

            cycleService.deleteCycle(cycleToDelete);
            return new ResponseEntity<>(HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/saveLog")
    public ResponseEntity<Void> saveLog(@RequestBody LogUpdateDTO logUpdateDTO) {
        try {
            System.out.println("==> saveLog aufgerufen mit:");
            System.out.println("Date: " + logUpdateDTO.getDate());
            System.out.println("Mood: " + logUpdateDTO.getMoods());
            System.out.println("Thoughts: " + logUpdateDTO.getThoughts());
            System.out.println("Was Active: " + logUpdateDTO.getWasActive());
            System.out.println("Activity: " + logUpdateDTO.getActivity());
            System.out.println("Phase: " + logUpdateDTO.getCyclePhase());
            System.out.println("Energy Level: " + logUpdateDTO.getEnergyLevel());

            String userId = userService.getCurrentUserId();
            if (userId == null) {
                System.out.println("Kein User eingeloggt.");
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            List<Cycle> cycles = cycleService.getAllCyclesFromUser(userId);
            Cycle currentCycle = null;

            LocalDate logDate = logUpdateDTO.getDate();

            for (Cycle cycle : cycles) {
                LocalDate startDate = LocalDate.parse(cycle.getStartDate());
                LocalDate endDate = startDate.plusDays(cycle.getCycleLength() - 1);
                if (!logDate.isBefore(startDate) && !logDate.isAfter(endDate)) {
                    currentCycle = cycle;
                    break;
                }
            }

            if (currentCycle == null) {
                System.out.println("Kein aktueller Zyklus gefunden.");
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            LocalDate startDate = LocalDate.parse(currentCycle.getStartDate());
            int dayInCycle = (int) ChronoUnit.DAYS.between(startDate, logDate) + 1;

            Log log = currentCycle.getLogs().stream()
                    .filter(l -> l.getDay() == dayInCycle)
                    .findFirst()
                    .orElse(null);

            if (log == null) {
                System.out.println("Kein Log für Tag " + dayInCycle + " gefunden.");
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            // Mood speichern
            if (logUpdateDTO.getMoods() != null) {
                List<MoodState> moodStates = new ArrayList<>();
                for (String moodString : logUpdateDTO.getMoods()) {
                    if (moodString == null || moodString.trim().isEmpty()) {
                        System.out.println("Leerer Mood-String empfangen.");
                        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
                    }

                    MoodState matched = null;
                    for (MoodState ms : MoodState.values()) {
                        if (ms.getMood().equalsIgnoreCase(moodString.trim())) {
                            matched = ms;
                            break;
                        }
                    }

                    if (matched == null) {
                        System.out.println("Ungültiger Mood-String: " + moodString);
                        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
                    }

                    moodStates.add(matched);
                }
                log.setMoods(moodStates);
            } else {
                log.setMoods(new ArrayList<>()); // moods leeren
            }

            // Gedanken, Aktivität und Aktivitätsstatus speichern
            log.setThoughts(logUpdateDTO.getThoughts());
            log.setWasActive(logUpdateDTO.getWasActive());

            if (logUpdateDTO.getActivity() != null && !logUpdateDTO.getActivity().isEmpty()) {
                log.setActivity(logUpdateDTO.getActivity());
            }

            if (logUpdateDTO.getEnergyLevel() != null) {
                log.setEnergyLevel(logUpdateDTO.getEnergyLevel());
            }

            if (logUpdateDTO.getCyclePhase() != null) {
                log.setCyclePhase(logUpdateDTO.getCyclePhase());
            }

            cycleService.updateCycle(currentCycle);
            System.out.println("Cycle erfolgreich gespeichert!");

            return new ResponseEntity<>(HttpStatus.OK);

        } catch (Exception e) {
            System.out.println("Fehler beim Speichern des Logs:");
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/log/moods")
    public ResponseEntity<Map<Integer, List<String>>> getMoodsForMonth(
            @RequestParam int year,
            @RequestParam int month) {
        try {
            String userId = userService.getCurrentUserId();
            if (userId == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            List<Cycle> cycles = cycleService.getAllCyclesFromUser(userId);
            Map<Integer, List<String>> moodData = new HashMap<>();

            for (Cycle cycle : cycles) {
                LocalDate cycleStartDate = LocalDate.parse(cycle.getStartDate());
                for (Log log : cycle.getLogs()) {
                    LocalDate logDate = cycleStartDate.plusDays(log.getDay() - 1);
                    if (logDate.getYear() == year && logDate.getMonthValue() == month) {
                        List<String> moods = new ArrayList<>();
                        if (log.getMoods() != null) {
                            for (MoodState mood : log.getMoods()) {
                                moods.add(mood.name().toLowerCase());
                            }
                        }
                        moodData.put(logDate.getDayOfMonth(), moods);
                    }
                }
            }

            return new ResponseEntity<>(moodData, HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/tipp")
    public ResponseEntity<Tipps> getDailyTipp() {
        try {
            String userId = userService.getCurrentUserId();
            if (userId == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            Tipps dailyTipp = cycleService.getDailyTipps(userId);
            return new ResponseEntity<>(dailyTipp, HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}