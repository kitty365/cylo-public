package ch.zhaw.cylo.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClient.CallResponseSpec;
import org.springframework.ai.chat.client.ChatClient.ChatClientRequestSpec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import ch.zhaw.cylo.repository.CycleRepository;
import ch.zhaw.cylo.repository.ForumPostRepository;
import ch.zhaw.cylo.service.CycleService;
import ch.zhaw.cylo.service.UserService;

@SpringBootTest
@AutoConfigureMockMvc
public class ChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // 🔧 Mock alle für CyloTools notwendigen Beans
    @MockBean
    private CycleRepository cycleRepository;

    @MockBean
    private ForumPostRepository forumPostRepository;

    @MockBean
    private UserService userService;

    @MockBean
    private CycleService cycleService;

    @MockBean
    private ChatClient chatClient;

    @Test
    void chat_returnsMockedResponse() throws Exception {
        // 1. Mock .call().content()
        CallResponseSpec mockCallResponse = Mockito.mock(CallResponseSpec.class);
        when(mockCallResponse.content()).thenReturn("Hallo vom MockBot");

        // 2. Mock prompt().tools().user().call()
        ChatClientRequestSpec mockRequest = Mockito.mock(ChatClientRequestSpec.class);
        when(mockRequest.user(anyString())).thenReturn(mockRequest);
        when(mockRequest.tools(any())).thenReturn(mockRequest);
        when(mockRequest.call()).thenReturn(mockCallResponse);

        when(chatClient.prompt(anyString())).thenReturn(mockRequest);

        // 3. Führe Test mit JWT-Simulation aus
        mockMvc.perform(get("/api/chat")
                .param("message", "Wie geht’s meinem Zyklus?")
                .with(jwt().jwt(jwt -> jwt.subject("test-user")))
                .accept(MediaType.TEXT_PLAIN))
                .andExpect(status().isOk())
                .andExpect(content().string("Hallo vom MockBot"));
    }

    @Test
    void chat_withException_returns500() throws Exception {
        when(chatClient.prompt(anyString())).thenThrow(new RuntimeException("Simulierter Fehler"));

        mockMvc.perform(get("/api/chat")
                .param("message", "Fehler?")
                .with(jwt().jwt(jwt -> jwt.subject("test-user")))
                .accept(MediaType.TEXT_PLAIN))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Fehler beim Verarbeiten")));
    }
}
