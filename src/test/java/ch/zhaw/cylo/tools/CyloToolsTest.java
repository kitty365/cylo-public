package ch.zhaw.cylo.tools;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;

import ch.zhaw.cylo.model.Cycle;
import ch.zhaw.cylo.model.CyclePhase;
import ch.zhaw.cylo.model.Log;
import ch.zhaw.cylo.model.Post;
import ch.zhaw.cylo.repository.CycleRepository;
import ch.zhaw.cylo.repository.ForumPostRepository;
import ch.zhaw.cylo.service.UserService;

public class CyloToolsTest {

    @Mock
    private CycleRepository cycleRepository;

    @Mock
    private ForumPostRepository forumPostRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private CyloTools cyloTools;

    private final String userId = "testuser";

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        cyloTools = new CyloTools(cycleRepository, forumPostRepository, userService, userId);
    }

    @Test
    void testDefaultValues() {
        assertEquals(5, cyloTools.getDefaultPeriodLength());
        assertEquals(28, cyloTools.getDefaultCycleLength());
        assertEquals(11, cyloTools.getDefaultFollicularPhaseLength());
        assertEquals(11, cyloTools.getDefaultLutealPhaseLength());
        assertEquals(1, cyloTools.getDefaultOvulationLength());
    }

    @Test
    void testListAllCyclesFromUser() {
        Cycle mockCycle = new Cycle();
        when(cycleRepository.findByUserId(userId)).thenReturn(List.of(mockCycle));

        List<Cycle> result = cyloTools.listAllCyclesFromUser();
        assertEquals(1, result.size());
    }

    @Test
    void testListAllPostsFromUser() {
        Post mockPost = new Post();
        when(forumPostRepository.findByUserId(userId)).thenReturn(List.of(mockPost));

        List<Post> result = cyloTools.listAllPostsFromUser();
        assertEquals(1, result.size());
    }

    @Test
    void testGetLastPeriodDate_found() {
        Log log1 = new Log();
        log1.setCyclePhase(CyclePhase.MENSTRUATION);
        log1.setDate(LocalDate.of(2024, 5, 10));

        Log log2 = new Log();
        log2.setCyclePhase(CyclePhase.MENSTRUATION);
        log2.setDate(LocalDate.of(2024, 5, 15));

        Cycle cycle = new Cycle();
        cycle.setLogs(List.of(log1, log2));

        when(cycleRepository.findByUserId(userId)).thenReturn(List.of(cycle));

        String result = cyloTools.getLastPeriodDate();
        assertEquals("2024-05-15", result);
    }

    @Test
    void testGetLastPeriodDate_noneFound() {
        Cycle cycle = new Cycle();
        cycle.setLogs(List.of()); // Keine Logs

        when(cycleRepository.findByUserId(userId)).thenReturn(List.of(cycle));

        String result = cyloTools.getLastPeriodDate();
        assertEquals("Keine Daten gefunden", result);
    }
}
