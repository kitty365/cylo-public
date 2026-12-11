package ch.zhaw.cylo.controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ch.zhaw.cylo.model.Cycle;
import ch.zhaw.cylo.model.CyclePhase;
import ch.zhaw.cylo.model.FriendDTO;
import ch.zhaw.cylo.model.User;
import ch.zhaw.cylo.model.UserDTO;
import ch.zhaw.cylo.service.AdminService;
import ch.zhaw.cylo.service.CycleService;
import ch.zhaw.cylo.service.UserService;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private CycleService cycleService;
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private AdminService adminService;

    @GetMapping("/profile/cycleinfo")
    public ResponseEntity<Map<String, Object>> getCurrentCycleInfo() {
        String userId = userService.getCurrentUserId();
        if (userId == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("cycleDay", cycleService.getCurrentDay(userId));
        result.put("cyclePhase", cycleService.getCurrentPhase(userId));

        return ResponseEntity.ok(result);
    }

    @GetMapping("/user/allcycles")
    public ResponseEntity<List<Cycle>> getAllCycles() {
        try {
            String userId = userService.getCurrentUserId();
            if (userId == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            List<Cycle> cycles = cycleService.getAllCyclesFromUser(userId);
            System.out.println("Zyklen: " + cycles.size());
            // sortiere die Zyklen nach Startdatum (neuester zuerst)
            cycles.sort((c1, c2) -> {
                LocalDate date1 = LocalDate.parse(c1.getStartDate());
                LocalDate date2 = LocalDate.parse(c2.getStartDate());
                return date2.compareTo(date1);
            });

            return new ResponseEntity<>(cycles, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/user")
    public ResponseEntity<UserDTO> createUserIfNotExists(@AuthenticationPrincipal Jwt principal) {
        String id = principal.getSubject();
        String email = principal.getClaimAsString("email");
        String nickname = principal.getClaimAsString("nickname");
        String avatar = principal.getClaimAsString("avatar");

        if (userService.exists(id)) {
            return ResponseEntity.ok(userService.toDTO(userService.getById(id)));
        }

        User newUser = new User();
        newUser.setId(id);
        newUser.setEmail(email);
        newUser.setNickname(nickname);
        newUser.setAvatar(avatar);

        // 🛡 Rolle aus JWT lesen (z. B. ["USER"] oder ["ADMIN"])
        List<String> roles = principal.getClaimAsStringList("roles");
        if (roles != null && !roles.isEmpty()) {
            newUser.setRole(roles.get(0)); // Nur die erste Rolle speichern (wenn du nur eine brauchst)
        } else {
            newUser.setRole("USER"); // Fallback
        }

        userService.save(newUser);
        return ResponseEntity.ok(userService.toDTO(newUser));
    }

    @GetMapping("/user/search")
    public ResponseEntity<List<UserDTO>> searchUsers(@RequestParam String query) {
        List<UserDTO> results = userService.searchUsers(query);
        return ResponseEntity.ok(results);
    }

    @PostMapping("/user/follow/{targetId}")
    public ResponseEntity<Void> followUser(@PathVariable String targetId) {
        String currentUserId = userService.getCurrentUserId();

        if (currentUserId == null || targetId == null || currentUserId.equals(targetId)) {
            return ResponseEntity.badRequest().build(); // Kein Self-Follow oder fehlende Daten
        }

        try {
            userService.followUser(currentUserId, targetId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("Fehler beim Folgen des Users", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/user/unfollow/{targetId}")
    public ResponseEntity<Void> unfollowUser(@PathVariable String targetId) {
        String currentUserId = userService.getCurrentUserId();

        if (currentUserId == null || targetId == null || currentUserId.equals(targetId)) {
            return ResponseEntity.badRequest().build();
        }

        try {
            userService.unfollowUser(currentUserId, targetId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("Fehler beim unfollow des Users", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/user/following")
    public ResponseEntity<List<UserDTO>> getFollowedUsers() {
        return ResponseEntity.ok(userService.getFollowedUsers());
    }

    @GetMapping("/user/requested")
    public ResponseEntity<List<UserDTO>> getRequestedUsers() {
        return ResponseEntity.ok(userService.getRequestedUsers());
    }

    @GetMapping("/user/status")
    public ResponseEntity<String> getStatus() {
        // return status from current user
        try {
            String userId = userService.getCurrentUserId();
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            User user = userService.getById(userId);
            return ResponseEntity.ok(user.getStatus());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/user/status")
    public ResponseEntity<Void> updateStatus(@RequestBody Map<String, String> body) {
        try {
            String userId = userService.getCurrentUserId();
            String newStatus = body.get("status");
            userService.updateUserStatus(userId, newStatus);
            System.out.println("Status updated to: " + newStatus);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable String id) {
        try {
            User user = userService.getById(id);
            if (user == null) {
                return ResponseEntity.notFound().build();
            }

            // Optional: einschränken, was zurückgegeben wird
            return ResponseEntity.ok(userService.toDTO(user));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/user/{id}/status")
    public ResponseEntity<String> getUserStatusById(@PathVariable String id) {
        try {
            User user = userService.getById(id);
            if (user == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(user.getStatus());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/user/getFriend")
    public ResponseEntity<FriendDTO> getFriend(@RequestParam String id) {
        try {
            Cycle currentCycle = cycleService.getCurrentCycle(id);
            CyclePhase phase = cycleService.getCurrentPhase(id);

            FriendDTO dto = userService.getFriend(id, phase, currentCycle);

            if (dto == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            return new ResponseEntity<>(dto, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Fehler beim Folgen des Users", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/user/me")
    public ResponseEntity<UserDTO> getCurrentUser() {
        try {
            String userId = userService.getCurrentUserId();
            User user = userService.getById(userId);
            return ResponseEntity.ok(userService.toDTO(user));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

}
