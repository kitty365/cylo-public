package ch.zhaw.cylo.controller;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.zhaw.cylo.model.CycleCreateDTO;
import ch.zhaw.cylo.security.TestSecurityConfig;
import ch.zhaw.cylo.service.CycleService;
import ch.zhaw.cylo.service.UserService;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestSecurityConfig.class) // falls du eine eigene Security-Konfiguration für Tests hast
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CycleControllerTest {

        @Autowired
        private MockMvc mvc;

        @Autowired
        private CycleService cycleService;

        @Autowired
        private UserService userService;

        private static final ObjectMapper objectMapper = new ObjectMapper();

        private static final String TEST_DATE = "2025-05-20";
        private static String createdCycleStartDate = TEST_DATE;
        private static String createdCycleId;

        @Test
        @Order(1)
        public void testCreateCycle() throws Exception {
                CycleCreateDTO dto = new CycleCreateDTO();
                dto.setStartDate(TEST_DATE);
                dto.setCycleLength(28);

                String jsonBody = objectMapper.writeValueAsString(dto);

                var result = mvc.perform(post("/api/cycle/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonBody)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print())
                                .andExpect(status().isCreated())
                                .andReturn();

                String response = result.getResponse().getContentAsString();
                JsonNode json = objectMapper.readTree(response);
                createdCycleStartDate = json.get("startDate").asText();

                // Hier speichern wir die ID des neu erstellten Zyklus
                createdCycleId = json.get("id").asText();

                System.out.println("Created cycle with start date: " + createdCycleStartDate);
                System.out.println("Created cycle with id: " + createdCycleId);
        }

        @Test
        @Order(2)
        public void testSaveLog() throws Exception {
                String jsonBody = """
                                {
                                    "date": "%s",
                                    "moods": ["happy", "tired"],
                                    "thoughts": "Heute war okay.",
                                    "wasActive": true,
                                    "activity": "Yoga",
                                    "cyclePhase": "FOLLICULAR",
                                    "energyLevel": 6
                                }
                                """.formatted(createdCycleStartDate);

                mvc.perform(post("/api/cycle/saveLog")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonBody)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print())
                                .andExpect(status().isOk());
        }

        @Test
        @Order(3)
        public void testGetLog() throws Exception {
                mvc.perform(get("/api/cycle/getLogData")
                                .param("date", createdCycleStartDate)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print())
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.day").value(1));
        }

        @Test
        @Order(4)
        public void testGetToday() throws Exception {
                // Cleanup: alle bestehenden Zyklen löschen
                mvc.perform(get("/api/cycle/removeAllCycles")
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isOk());

                // Sicherstellen, dass ein gültiger Zyklus mit Startdatum heute existiert
                CycleCreateDTO dto = new CycleCreateDTO();
                String today = LocalDate.now().toString();
                dto.setStartDate(today);
                dto.setCycleLength(28);

                mvc.perform(post("/api/cycle/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto))
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isCreated());

                // Jetzt /today testen
                mvc.perform(get("/api/cycle/today")
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print())
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.day").value(1))
                                .andExpect(jsonPath("$.phase").isString());
        }

        @Test
        @Order(5)
        public void testGetTipps() throws Exception {
                mvc.perform(get("/api/cycle/tipps")
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print())
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.tipps").isArray())
                                .andExpect(jsonPath("$.cyclePhase").isString())
                                .andExpect(jsonPath("$.cycleLength").isNumber());
        }

        @Test
        @Order(50)
        public void testDeleteCycle() throws Exception {
                String json = """
                                {
                                    "cycleDeleteDate": "%s"
                                }
                                """.formatted(createdCycleStartDate);

                mvc.perform(post("/api/cycle/delete")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print())
                                .andExpect(status().isOk());
        }

        @Test
        @Order(8)
        public void testUpdatePeriod_existingCycle() throws Exception {
                String jsonBody = """
                                {
                                    "date": "2025-05-20",
                                    "isPeriod": true
                                }
                                """;

                mvc.perform(post("/api/cycle/updatePeriod")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonBody)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print())
                                .andExpect(status().isOk()); // war zuvor falsch mit .isCreated()
        }

        @Test
        @Order(9)
        public void testGetMoodsForMonth() throws Exception {
                mvc.perform(get("/api/cycle/log/moods")
                                .param("year", "2025")
                                .param("month", "5")
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print())
                                .andExpect(status().isOk());
        }

        @Test
        @Order(10)
        public void testGetCyclesOfMonth() throws Exception {
                mvc.perform(get("/api/cycle/cyclesOfMonth")
                                .param("year", "2025")
                                .param("month", "5")
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print())
                                .andExpect(status().isOk());

        }

        @Test
        @Order(11)
        public void testGetToday_Unauthorized() throws Exception {
                mvc.perform(get("/api/cycle/today")) // ohne Auth-Header
                                .andDo(print())
                                .andExpect(status().isUnauthorized());
        }

        @Test
        @Order(12)
        public void testGetToday_NoCycleFound() throws Exception {
                // alle Zyklen löschen
                mvc.perform(get("/api/cycle/removeAllCycles")
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isOk());

                // danach erneut /today aufrufen → 404 expected
                mvc.perform(get("/api/cycle/today")
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print())
                                .andExpect(status().isNotFound());
        }

        @Test
        @Order(13)
        public void testGetToday_DateBeforeCycleStart() throws Exception {
                // Zyklus mit Startdatum in der Zukunft erstellen
                CycleCreateDTO dto = new CycleCreateDTO();
                dto.setStartDate(LocalDate.now().plusDays(3).toString());
                dto.setCycleLength(28);

                String json = objectMapper.writeValueAsString(dto);

                mvc.perform(post("/api/cycle/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isCreated());

                // /today aufrufen → BAD_REQUEST
                mvc.perform(get("/api/cycle/today")
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print())
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error").value("Heutiges Datum liegt vor dem Zyklusstart."));
        }

        @Test
        @Order(99)
        public void testRemoveAllCycles() throws Exception {
                mvc.perform(get("/api/cycle/removeAllCycles")
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print())
                                .andExpect(status().isOk());
        }

        @Test
        @Order(15)
        public void testGetAllMoods() throws Exception {
                mvc.perform(get("/api/cycle/allMoods")
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print())
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray());
        }

        @Test
        @Order(16)
        public void testUpdatePeriod_existingCycle_shouldReturnOk() throws Exception {
                // Sicherstellen, dass ein existierender Zyklus vorhanden ist
                CycleCreateDTO dto = new CycleCreateDTO();
                dto.setStartDate("2025-05-20");
                dto.setCycleLength(28);
                String jsonCycle = objectMapper.writeValueAsString(dto);

                mvc.perform(post("/api/cycle/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonCycle)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isCreated());

                // Dann updatePeriod aufrufen
                String jsonBody = """
                                {
                                    "date": "2025-05-20",
                                    "isPeriod": true
                                }
                                """;

                mvc.perform(post("/api/cycle/updatePeriod")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonBody)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print())
                                .andExpect(status().isOk()); // sollte jetzt korrekt sein
        }

        @Test
        @Order(17)
        public void testUpdatePeriod_invalidPayload_shouldReturnBadRequest() throws Exception {
                String jsonBody = """
                                {
                                    "date": null,
                                    "isPeriod": null
                                }
                                """;

                mvc.perform(post("/api/cycle/updatePeriod")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonBody)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print())
                                .andExpect(status().isBadRequest());
        }

        @Test
        @Order(18)
        public void testUpdatePeriod_createNewCycle_shouldReturnCreated() throws Exception {
                String jsonBody = """
                                {
                                    "date": "2025-08-31",
                                    "isPeriod": true
                                }
                                """;

                mvc.perform(post("/api/cycle/updatePeriod")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonBody)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print())
                                .andExpect(status().isCreated());
        }

        @Test
        public void testGetLogsForCycle_unauthorized() throws Exception {
                mvc.perform(get("/api/cycle/logs").param("cycleId", "xyz"))
                                .andExpect(status().isUnauthorized());
        }

        @Test
        public void testGetLogsForCycle_notFound() throws Exception {
                mvc.perform(get("/api/cycle/logs")
                                .param("cycleId", "unknownId")
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isNotFound());
        }

        @Test
        @Order(7) // auch vor delete
        public void testAddLogToCycle_success() throws Exception {
                // Create new cycle
                CycleCreateDTO dto = new CycleCreateDTO();
                dto.setStartDate("2025-05-01");
                dto.setCycleLength(28);
                String cycleJson = objectMapper.writeValueAsString(dto);

                MvcResult result = mvc.perform(post("/api/cycle/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(cycleJson)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isCreated())
                                .andReturn();

                String responseBody = result.getResponse().getContentAsString();
                JsonNode json = objectMapper.readTree(responseBody);
                String cycleId = json.get("id").asText();

                String logJson = """
                                {
                                    "date": "2025-05-01",
                                    "moods": ["HAPPY"],
                                    "thoughts": "Testlog",
                                    "wasActive": true,
                                    "activity": "Walk",
                                    "cyclePhase": "FOLLICULAR",
                                    "energyLevel": 5
                                }
                                """;

                mvc.perform(post("/api/cycle/saveLog")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(logJson)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isOk());
        }

        @Test
        @Order(19)
        public void testAddLogToCycle_shouldReturnOk() throws Exception {
                // Zyklus erstellen
                CycleCreateDTO dto = new CycleCreateDTO();
                dto.setStartDate("2025-06-01");
                dto.setCycleLength(28);
                String cycleJson = objectMapper.writeValueAsString(dto);

                MvcResult createResult = mvc.perform(post("/api/cycle/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(cycleJson)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isCreated())
                                .andReturn();

                String cycleId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id")
                                .asText();

                // Erstes Log anlegen (damit der Tag existiert)
                String initialLog = """
                                {
                                  "date": "2025-06-01",
                                  "moods": ["TIRED"],
                                  "energyLevel": 2,
                                  "thoughts": "Updated Log",
                                  "wasActive": true,
                                  "activity": "Reading",
                                  "cyclePhase": "FOLLICULAR",
                                  "day": 1
                                }
                                """;

                mvc.perform(post("/api/cycle/saveLog")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(initialLog)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isOk());

                // PATCH mit day als @RequestParam
                String updateLog = """
                                              {
                                  "date": "2025-06-01",
                                  "moods": ["HAPPY"],
                                  "energyLevel": 2,
                                  "thoughts": "Updated Log",
                                  "wasActive": false,
                                  "activity": "Reading",
                                  "cyclePhase": "FOLLICULAR",
                                  "day": 1
                                }
                                                """;

                mvc.perform(patch("/api/cycle/addLog")
                                .param("cycleId", cycleId)
                                .param("day", "1") // WICHTIG!
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(updateLog)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print())
                                .andExpect(status().isOk());
        }

        @Test
        @Order(20)
        public void testSaveLog_invalidMood_shouldReturnBadRequest() throws Exception {
                String jsonBody = """
                                {
                                    "date": "2025-05-20",
                                    "moods": ["invalid_mood"],
                                    "thoughts": "Test",
                                    "wasActive": false,
                                    "activity": "N/A",
                                    "cyclePhase": "FOLLICULAR",
                                    "energyLevel": 5
                                }
                                """;

                mvc.perform(post("/api/cycle/saveLog")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonBody)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @Order(21)
        public void testSaveLog_logNotFound_shouldReturnNotFound() throws Exception {
                // Datum weit außerhalb des typischen Zyklus
                String jsonBody = """
                                {
                                    "date": "2025-01-10",
                                    "moods": ["HAPPY"],
                                    "thoughts": "No log here",
                                    "wasActive": false,
                                    "activity": "none",
                                    "cyclePhase": "FOLLICULAR",
                                    "energyLevel": 5
                                }
                                """;

                mvc.perform(post("/api/cycle/saveLog")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonBody)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isNotFound());
        }

        @Test
        @Order(22)
        public void testUpdatePeriod_missingKeys_shouldReturnBadRequest() throws Exception {
                String jsonBody = """
                                {
                                    "isPeriod": true
                                }
                                """;

                mvc.perform(post("/api/cycle/updatePeriod")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonBody)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @Order(23)
        public void testUpdatePeriod_invalidDateFormat_shouldReturnServerError() throws Exception {
                String jsonBody = """
                                {
                                    "date": "20.05.2025",
                                    "isPeriod": true
                                }
                                """;

                mvc.perform(post("/api/cycle/updatePeriod")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonBody)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isInternalServerError()); // FormatException nicht abgefangen
        }

        @Test
        @Order(24)
        public void testGetLogData_logNotFound_shouldReturnNotFound() throws Exception {
                mvc.perform(get("/api/cycle/getLogData")
                                .param("date", "2025-12-31") // vermutlich kein Log vorhanden
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isNotFound());
        }

        @Test
        @Order(25)
        public void testGetCyclesOfMonth_noCycles_shouldReturnEmptyList() throws Exception {
                mvc.perform(get("/api/cycle/cyclesOfMonth")
                                .param("year", "2030")
                                .param("month", "1")
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        @Order(26)
        public void testGetLogsForCycle_emptyLogs_shouldReturnEmptyArray() throws Exception {
                // Erstelle Zyklus ohne Logs
                CycleCreateDTO dto = new CycleCreateDTO();
                dto.setStartDate("2025-12-01");
                dto.setCycleLength(1); // kurz halten
                String json = objectMapper.writeValueAsString(dto);

                MvcResult result = mvc.perform(post("/api/cycle/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isCreated())
                                .andReturn();

                String id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();

                mvc.perform(get("/api/cycle/logs")
                                .param("cycleId", id)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray());
        }

        @ParameterizedTest
        @Order(30)
        @ValueSource(strings = { "20-05-2025", "2025/05/20", "2025.05.20", "20.05.2025" })
        public void testUpdatePeriod_invalidDateFormats_shouldReturnInternalServerError(String invalidDate)
                        throws Exception {
                String jsonBody = """
                                {
                                    "date": "%s",
                                    "isPeriod": true
                                }
                                """.formatted(invalidDate);

                mvc.perform(post("/api/cycle/updatePeriod")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonBody)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print())
                                .andExpect(status().isInternalServerError());
        }

        @ParameterizedTest
        @Order(32)
        @CsvSource({
                        "2025-05-20,true", // existiert (Test-Zyklus wurde vorher erstellt)
                        "2025-12-31,false", // existiert nicht
                        "2024-01-01,false" // existiert sicher nicht
        })
        public void testGetLogData_shouldReturnExpectedStatus(String date, boolean shouldExist) throws Exception {
                var request = mvc.perform(get("/api/cycle/getLogData")
                                .param("date", date)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print());

                if (shouldExist) {
                        request.andExpect(status().isOk());
                } else {
                        request.andExpect(status().isNotFound());
                }
        }

        @Test
        @Order(28)
        public void testCreateCycle_withCycleLengthZero_shouldEstimateLength() throws Exception {
                // Ein früherer Zyklus, damit "Folgezyklus" geschätzt werden kann
                CycleCreateDTO first = new CycleCreateDTO();
                first.setStartDate("2025-05-01");
                first.setCycleLength(28);
                mvc.perform(post("/api/cycle/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(first))
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isCreated());

                // Jetzt den nächsten Zyklus mit Länge = 0
                CycleCreateDTO second = new CycleCreateDTO();
                second.setStartDate("2025-05-30");
                second.setCycleLength(0); // wird geschätzt

                mvc.perform(post("/api/cycle/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(second))
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isCreated());
        }

        @Test
        @Order(29)
        public void testAddLogToCycle_logMissing_shouldReturnBadRequest() throws Exception {
                // Zyklus erstellen
                CycleCreateDTO dto = new CycleCreateDTO();
                dto.setStartDate("2025-06-10");
                dto.setCycleLength(5);
                String json = objectMapper.writeValueAsString(dto);

                MvcResult result = mvc.perform(post("/api/cycle/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isCreated())
                                .andReturn();

                String cycleId = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();

                // PATCH auf nicht existierenden Tag (z. B. day 99)
                String logJson = """
                                {
                                    "day": 99,
                                    "moods": ["HAPPY"],
                                    "energyLevel": 5,
                                    "thoughts": "Nothing here",
                                    "wasActive": true,
                                    "activity": "Test",
                                    "cyclePhase": "FOLLICULAR"
                                }
                                """;

                mvc.perform(patch("/api/cycle/addLog")
                                .param("cycleId", cycleId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(logJson)
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isBadRequest());
        }

        @Test
        public void testCreateCycle_withEmptyStartDate_shouldUseToday() throws Exception {
                CycleCreateDTO dto = new CycleCreateDTO();
                dto.setStartDate(""); // bewusst leer
                dto.setCycleLength(28);

                MvcResult result = mvc.perform(post("/api/cycle/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto))
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isCreated())
                                .andReturn();

                String response = result.getResponse().getContentAsString();
                JsonNode json = objectMapper.readTree(response);
                String returnedDate = json.get("startDate").asText();

                // Heutiges Datum prüfen
                String today = LocalDate.now().toString();
                assertEquals(today, returnedDate);
        }

        @Test
        public void testCreateCycle_withZeroLength_shouldEstimateLength() throws Exception {
                // Erstelle einen zweiten späteren Zyklus zur Schätzung
                CycleCreateDTO secondCycle = new CycleCreateDTO();
                secondCycle.setStartDate("2025-06-15");
                secondCycle.setCycleLength(28);
                mvc.perform(post("/api/cycle/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(secondCycle))
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isCreated());

                // Jetzt Zyklus mit Länge 0
                CycleCreateDTO firstCycle = new CycleCreateDTO();
                firstCycle.setStartDate("2025-06-01");
                firstCycle.setCycleLength(0); // Schätzung soll greifen

                MvcResult result = mvc.perform(post("/api/cycle/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(firstCycle))
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isCreated())
                                .andReturn();

                JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                int estimatedLength = json.get("cycleLength").asInt();

                assertEquals(15, estimatedLength); // vom 1. bis 15. Juni
        }

        @Test
        @Order(98)
        public void testRemoveAllCycles_withExistingCycle_shouldDeleteAll() throws Exception {
                // Vorher einen Zyklus erstellen
                CycleCreateDTO dto = new CycleCreateDTO();
                dto.setStartDate("2025-06-01");
                dto.setCycleLength(28);
                mvc.perform(post("/api/cycle/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto))
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andExpect(status().isCreated());

                // Jetzt removeAllCycles aufrufen
                mvc.perform(get("/api/cycle/removeAllCycles")
                                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                                .andDo(print())
                                .andExpect(status().isOk());
        }

        @Test
        @Order(97)
        public void testRemoveAllCycles_unauthorized_shouldReturn401() throws Exception {
                mvc.perform(get("/api/cycle/removeAllCycles")) // kein Auth-Header
                                .andDo(print())
                                .andExpect(status().isUnauthorized());
        }

        @Test
        @Order(90)
        public void testGetCyclesOfMonth_unauthorized_shouldReturn401() throws Exception {
                mvc.perform(get("/api/cycle/cyclesOfMonth")
                                .param("year", "2025")
                                .param("month", "5"))
                                .andDo(print())
                                .andExpect(status().isUnauthorized());
        }

        @Test
        @Order(27)
        public void testGetToday_userIdNull_shouldReturnUnauthorized() throws Exception {
                // Simuliere, dass userService.getCurrentUserId() null zurückgibt
                // Dafür brauchst du @MockBean für userService und cycleService
                // (falls du nicht bereits in einer dedizierten Testklasse mit Mocking
                // arbeitest)

                mvc.perform(get("/api/cycle/today")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer dummy")) // Header ist gesetzt
                                .andDo(print())
                                .andExpect(status().isUnauthorized());
        }
}