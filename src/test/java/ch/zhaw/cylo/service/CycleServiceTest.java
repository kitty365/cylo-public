package ch.zhaw.cylo.service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.ai.chat.client.ChatClient;

import ch.zhaw.cylo.model.Cycle;
import ch.zhaw.cylo.model.CyclePhase;
import ch.zhaw.cylo.model.CycleState;
import ch.zhaw.cylo.model.Log;
import ch.zhaw.cylo.model.Tipps;
import ch.zhaw.cylo.repository.CycleRepository;
import ch.zhaw.cylo.repository.LogRepository;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class CycleServiceTest {

    @Mock
    private CycleRepository cycleRepository;

    @Mock
    private ChatClient chatClient;

    @InjectMocks
    private CycleService cycleService;

    @ParameterizedTest
    @CsvSource({
            "1, MENSTRUATION",
            "5, MENSTRUATION",
            "6, FOLLICULAR",
            "13, FOLLICULAR",
            "14, OVULATION",
            "15, LUTEAL",
            "28, LUTEAL"
    })
    void testCalculatePhase(int day, CyclePhase expectedPhase) {
        assertEquals(expectedPhase, cycleService.calculatePhase(day));
    }

    @Test
    void testCalculatePhaseNegativeDay() {
        assertEquals(CyclePhase.MENSTRUATION, cycleService.calculatePhase(-1));
    }

    @Test
    void testGenerateLogsReturnsCorrectNumberOfLogs() {
        List<Log> logs = cycleService.generateLogs(4);
        assertEquals(4, logs.size());
        assertEquals(1, logs.get(0).getDay());
        assertEquals(CyclePhase.MENSTRUATION, logs.get(0).getCyclePhase());
    }

    @Test
    void testGetCurrentDay() {
        Cycle cycle = new Cycle();
        cycle.setStartDate(LocalDate.now().minusDays(2).toString());
        when(cycleRepository.findTopByUserIdOrderByStartDateDesc("testuser")).thenReturn(cycle);

        int result = cycleService.getCurrentDay("testuser");
        assertEquals(3, result);
    }

    @Test
    void testGetCurrentDayWhenNoCycleExists() {
        when(cycleRepository.findTopByUserIdOrderByStartDateDesc("testuser")).thenReturn(null);
        assertEquals(0, cycleService.getCurrentDay("testuser"));
    }

    @Test
    void testCreateCycle_shouldSaveAndReturnCycle() {
        Cycle cycle = new Cycle();
        when(cycleRepository.save(cycle)).thenReturn(cycle);
        assertEquals(cycle, cycleService.createCycle(cycle));
    }

    @Test
    void testDeleteCycle_shouldCallDeleteById() {
        Cycle cycle = new Cycle();
        cycle.setId("abc");
        cycleService.deleteCycle(cycle);
        verify(cycleRepository).deleteById("abc");
    }

    @Test
    void testGenerateLogsWithZeroOrNegativeLength() {
        assertEquals(0, cycleService.generateLogs(0).size());
        assertEquals(0, cycleService.generateLogs(-5).size());
    }

    @Test
    void testCalculatePhaseHighDayNumber() {
        assertEquals(CyclePhase.LUTEAL, cycleService.calculatePhase(100));
    }

    @Test
    void testGetDailyTipps_noCurrentCycle_shouldReturnEmpty() {
        when(cycleRepository.findByUserId("testuser")).thenReturn(Collections.emptyList());

        Tipps result = cycleService.getDailyTipps("testuser");

        assertEquals(0, result.getCycleLength());
        assertEquals(0, result.getTipps().size());
        assertEquals(CyclePhase.IDK, result.getCyclePhase());
    }

    @Test
    void testGetDailyTipps_successfulCall_shouldReturnTipp() {
        Cycle cycle = new Cycle();
        cycle.setCycleState(CycleState.CURRENT);
        cycle.setStartDate(LocalDate.now().minusDays(2).toString());
        cycle.setUserId("testuser");
        cycle.setLogs(Collections.emptyList());

        ChatClient.ChatClientRequestSpec mockRequestSpec = mock(ChatClient.ChatClientRequestSpec.class);
        ChatClient.CallResponseSpec mockCallResponseSpec = mock(ChatClient.CallResponseSpec.class);

        when(cycleRepository.findByUserId("testuser")).thenReturn(List.of(cycle));
        when(cycleRepository.findTopByUserIdOrderByStartDateDesc("testuser")).thenReturn(cycle);
        when(chatClient.prompt(anyString())).thenReturn(mockRequestSpec);
        when(mockRequestSpec.tools(any())).thenReturn(mockRequestSpec);
        when(mockRequestSpec.call()).thenReturn(mockCallResponseSpec);
        when(mockCallResponseSpec.content()).thenReturn("Trink genug Wasser!");

        Tipps result = cycleService.getDailyTipps("testuser");

        assertEquals(3, result.getCycleLength());
        assertEquals(1, result.getTipps().size());
        assertEquals("Tipp des Tages", result.getTipps().get(0).getTitle());
    }

    @Test
    void testGetDailyTipps_chatClientThrows_shouldReturnEmptyTipps() {
        Cycle cycle = new Cycle();
        cycle.setCycleState(CycleState.CURRENT);
        cycle.setStartDate(LocalDate.now().minusDays(2).toString());
        cycle.setLogs(List.of());

        when(cycleRepository.findByUserId("testuser")).thenReturn(List.of(cycle));
        when(cycleRepository.findTopByUserIdOrderByStartDateDesc("testuser")).thenReturn(cycle);
        when(chatClient.prompt(anyString())).thenThrow(new RuntimeException("GPT-Fehler"));

        Tipps result = cycleService.getDailyTipps("testuser");

        assertEquals(0, result.getCycleLength());
        assertEquals(0, result.getTipps().size());
        assertEquals(CyclePhase.IDK, result.getCyclePhase());
    }

    @Test
    void testGetCurrentCycle_withLatestLog_shouldUpdatePhase() {
        Cycle cycle = new Cycle();
        cycle.setCycleState(CycleState.CURRENT);

        Log log = new Log();
        log.setDay(2);
        log.setCyclePhase(CyclePhase.LUTEAL);
        log.setDate(LocalDate.now());

        cycle.setLogs(List.of(log));

        when(cycleRepository.findByUserId("user123")).thenReturn(List.of(cycle));

        Cycle result = cycleService.getCurrentCycle("user123");

        Log returnedLog = result.getLogs().get(0);
        assertEquals(CyclePhase.LUTEAL, returnedLog.getCyclePhase());
    }

    @Test
    void testCreateAndInitializeCycle_shouldCreateCorrectCycle() {
        when(cycleRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Cycle result = cycleService.createAndInitializeCycle("user123", LocalDate.now().toString(), 3,
                CycleState.CURRENT, false);

        assertEquals(3, result.getLogs().size());
        assertEquals("user123", result.getUserId());
        assertEquals(CycleState.CURRENT, result.getCycleState());
    }

    @Mock
    private LogRepository logRepository;

    @Test
    void testCreateLog_shouldSaveLog() {
        Log log = new Log();
        when(logRepository.save(log)).thenReturn(log);
        assertEquals(log, cycleService.createLog(log));
    }

    @Test
    void testGetAllCycles_shouldReturnAll() {
        List<Cycle> cycles = List.of(new Cycle(), new Cycle());
        when(cycleRepository.findAll()).thenReturn(cycles);
        assertEquals(2, cycleService.getAllCycles().size());
    }

    @Test
    void testDeleteAllCycles_shouldCallRepository() {
        cycleService.deleteAllCycles();
        verify(cycleRepository).deleteAll();
    }

    @Test
    void testGetCycleById_shouldReturnCorrectCycle() {
        Cycle cycle = new Cycle();
        when(cycleRepository.findById("cid")).thenReturn(java.util.Optional.of(cycle));
        assertEquals(cycle, cycleService.getCycleById("cid"));
    }

    @Test
    void testGetCycleById_shouldReturnNullIfNotFound() {
        when(cycleRepository.findById("missing")).thenReturn(java.util.Optional.empty());
        assertEquals(null, cycleService.getCycleById("missing"));
    }

    @Test
    void testUpdateCycle_shouldSaveCycle() {
        Cycle cycle = new Cycle();
        when(cycleRepository.save(cycle)).thenReturn(cycle);
        assertEquals(cycle, cycleService.updateCycle(cycle));
    }

    @Test
    void testCalculateTipp_successfulReturn() {
        ChatClient.ChatClientRequestSpec prompt = mock(ChatClient.ChatClientRequestSpec.class);
        ChatClient.CallResponseSpec response = mock(ChatClient.CallResponseSpec.class);

        when(chatClient.prompt(anyString())).thenReturn(prompt);
        when(prompt.tools(any())).thenReturn(prompt);
        when(prompt.call()).thenReturn(response);
        when(response.content()).thenReturn("Iss ein warmes Frühstück!");

        String result = cycleService.calculateTipp("Ernährung", "uid", CyclePhase.LUTEAL, 18);
        assertEquals("Iss ein warmes Frühstück!", result);
    }

    @Test
    void testCalculateTipp_shouldHandleException() {
        when(chatClient.prompt(anyString())).thenThrow(new RuntimeException("Fehler"));
        String result = cycleService.calculateTipp("Bewegung", "uid", CyclePhase.OVULATION, 14);
        assertEquals("", result);
    }

    @Test
    void testUpdatePreviousCycleEndDate_shouldDeleteIfLengthZero() {
        Cycle previous = new Cycle();
        previous.setStartDate(LocalDate.now().toString());
        previous.setLogs(List.of());

        when(cycleRepository.findTopByUserIdAndStartDateBeforeOrderByStartDateDesc(any(), any()))
                .thenReturn(previous);

        cycleService.createAndInitializeCycle("u1", LocalDate.now().toString(), 1, CycleState.CURRENT, false);

        verify(cycleRepository).delete(previous);
    }

}
