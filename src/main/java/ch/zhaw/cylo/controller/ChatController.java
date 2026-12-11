package ch.zhaw.cylo.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ch.zhaw.cylo.repository.CycleRepository;
import ch.zhaw.cylo.repository.ForumPostRepository;
import ch.zhaw.cylo.service.CycleService;
import ch.zhaw.cylo.service.ForumPostService;
import ch.zhaw.cylo.service.UserService;
import ch.zhaw.cylo.tools.CyloTools;

@RestController
@RequestMapping("/api")
public class ChatController {

    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);

    @Autowired
    private CycleRepository cycleRepository;

    @Autowired
    private ForumPostRepository forumPostRepository;

    @Autowired
    private CycleService cycleService;

    @Autowired
    private ForumPostService forumPostService;

    @Autowired
    private UserService userService;

    @Autowired
    private OpenAiChatModel chatModel;

    @Autowired
    private ChatClient chatClient;

    @GetMapping("/chat")
    public ResponseEntity<String> chat(
            @RequestParam String message,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            String userId = jwt.getSubject(); // Alternativ: jwt.getClaim("sub")

            logger.info("User-ID im Chat: {}", userId);


            // Initialisiere CyloTools mit notwendigen Repositories und userId
            CyloTools tools = new CyloTools(cycleRepository, forumPostRepository, userService, userId);

            // Verwende ChatClient mit Prompt, Tools und User-Message
            String content = chatClient
                    .prompt("Du bist ein Chatbot, der dem Benutzer Fragen über laufende und vergangene Zyklen, Stimmungslagen, Aktivitäten, Perioden und Forumseinträge beantwortet.")
                    .tools(tools)
                    .user(message)
                    .call()
                    .content();

            return ResponseEntity.ok(content);
        } catch (Exception e) {
            logger.error("Fehler beim Verarbeiten der Anfrage", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Fehler beim Verarbeiten der Anfrage: " + e.getMessage());
        }
    }
}
