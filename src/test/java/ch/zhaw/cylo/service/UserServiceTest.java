package ch.zhaw.cylo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import ch.zhaw.cylo.model.Cycle;
import ch.zhaw.cylo.model.CyclePhase;
import ch.zhaw.cylo.model.FriendDTO;
import ch.zhaw.cylo.model.User;
import ch.zhaw.cylo.model.UserDTO;
import ch.zhaw.cylo.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock(lenient = true)
    private Jwt jwt;

    @Mock(lenient = true)
    private Authentication authentication;

    @Mock(lenient = true)
    private SecurityContext securityContext;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(jwt);
        when(jwt.getClaimAsString("sub")).thenReturn("user123");
    }

    @Test
    void testExists_shouldReturnTrueWhenUserExists() {
        when(userRepository.existsById("u1")).thenReturn(true);
        assertTrue(userService.exists("u1"));
    }

    @Test
    void testSave_shouldCallRepositorySave() {
        User user = new User("u1", "Anna", "anna@mail.com");
        userService.save(user);
        verify(userRepository).save(user);
    }

    @Test
    void testFollowUser_sameId_shouldDoNothing() {
        userService.followUser("user123", "user123");
        verify(userRepository, never()).save(any());
    }

    @Test
    void testGetById_existingUser_shouldReturnUser() {
        User user = new User("u1", "Anna", "anna@mail.com");
        when(userRepository.findById("u1")).thenReturn(Optional.of(user));
        assertEquals("u1", userService.getById("u1").getId());
    }

    @Test
    void testGetCurrentUserId() {
        assertEquals("user123", userService.getCurrentUserId());
    }

    @Test
    void testToDTO_followedAndFollower() {
        User currentUser = new User("user123", "me", "me@mail.com");
        currentUser.setFollowedByMe(List.of("u456"));
        currentUser.setFollowers(List.of("u456"));

        User other = new User("u456", "Anna", "anna@mail.com");
        other.setAvatar("img.png");
        other.setStatus("Online");

        when(userRepository.findById("user123")).thenReturn(Optional.of(currentUser));

        UserDTO dto = userService.toDTO(other);
        assertEquals("u456", dto.getId());
        assertEquals("Anna", dto.getNickname());
        assertTrue(dto.isFollowedByMe());
        assertTrue(dto.isFollower());
        assertEquals("img.png", dto.getAvatar());
        assertEquals("Online", dto.getStatus());
    }

    @Test
    void testFollowUser() {
        User current = new User("user123", "me", "me@mail.com");
        current.setFollowedByMe(new ArrayList<>());

        User target = new User("u456", "Anna", "anna@mail.com");
        target.setFollowers(new ArrayList<>());

        when(userRepository.findById("user123")).thenReturn(Optional.of(current));
        when(userRepository.findById("u456")).thenReturn(Optional.of(target));

        userService.followUser("user123", "u456");

        assertTrue(current.getFollowedByMe().contains("u456"));
        assertTrue(target.getFollowers().contains("user123"));
        verify(userRepository, times(2)).save(any(User.class));
    }

    @Test
    void testUnfollowUser() {
        User current = new User("user123", "me", "me@mail.com");
        current.setFollowedByMe(new ArrayList<>(List.of("u456")));

        User target = new User("u456", "Anna", "anna@mail.com");
        target.setFollowers(new ArrayList<>(List.of("user123")));

        when(userRepository.findById("user123")).thenReturn(Optional.of(current));
        when(userRepository.findById("u456")).thenReturn(Optional.of(target));

        userService.unfollowUser("user123", "u456");

        assertFalse(current.getFollowedByMe().contains("u456"));
        assertFalse(target.getFollowers().contains("user123"));
        verify(userRepository, times(2)).save(any(User.class));
    }

    @Test
    void testUpdateUserStatus() {
        User user = new User("user123", "me", "me@mail.com");

        when(userRepository.findById("user123")).thenReturn(Optional.of(user));

        userService.updateUserStatus("user123", "Busy");

        assertEquals("Busy", user.getStatus());
        verify(userRepository).save(user);
    }

    @Test
    void testGetFriend_whenMutualFollowAndCyclePresent() {
        String currentUserId = "user123";
        String friendId = "u456";

        // Aktueller User folgt u456, wird aber auch von u456 zurückgefolgt
        User current = new User(currentUserId, "me", "me@mail.com");
        current.setFollowedByMe(List.of(friendId));
        current.setFollowers(List.of(friendId));

        User friend = new User(friendId, "Anna", "anna@mail.com");
        friend.setAvatar("img.png");
        friend.setStatus("Online");

        Cycle cycle = new Cycle();
        cycle.setCycleLength(28);
        cycle.setCurrentPhase(CyclePhase.FOLLICULAR);

        // Mocking
        when(userRepository.findById(currentUserId)).thenReturn(Optional.of(current));
        when(userRepository.findById(friendId)).thenReturn(Optional.of(friend));

        FriendDTO dto = userService.getFriend(friendId, CyclePhase.FOLLICULAR, cycle);


        assertNotNull(dto);
        assertEquals("u456", dto.getId());
        assertEquals("Anna", dto.getNickname());
        assertEquals("img.png", dto.getAvatar());
        assertEquals("Online", dto.getStatus());
        assertEquals(28, dto.getCycleLength());
        assertEquals(CyclePhase.FOLLICULAR, dto.getCyclePhase());
    }

    @Test
    void testGetFollowers_filtersNullAndMapsToDTO() {
        String currentUserId = "user123";

        User current = new User(currentUserId, "me", "me@mail.com");
        current.setFollowers(List.of("u1", "u2", "u3"));

        User u1 = new User("u1", "Anna", "anna@mail.com");
        User u2 = null; // nicht existierender User
        User u3 = new User("u3", "Ben", "ben@mail.com");

        when(userRepository.findById(currentUserId)).thenReturn(Optional.of(current));
        when(userRepository.findById("u1")).thenReturn(Optional.of(u1));
        when(userRepository.findById("u2")).thenReturn(Optional.ofNullable(u2));
        when(userRepository.findById("u3")).thenReturn(Optional.of(u3));

        List<UserDTO> result = userService.getFollowers();

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(u -> u.getId().equals("u1")));

    }

    void testGetFriend_notMutualFollow_returnsNull() {
        User current = new User("user123", "me", "me@mail.com");
        current.setFollowedByMe(List.of());
        current.setFollowers(List.of("u456"));

        User friend = new User("u456", "Anna", "anna@mail.com");

        when(userRepository.findById("user123")).thenReturn(Optional.of(current));
        when(userRepository.findById("u456")).thenReturn(Optional.of(friend));

        FriendDTO dto = userService.getFriend("u456", null, null);
        assertNull(dto);
    }

    @Test
    void testGetFriend_friendIsNull_returnsNull() {
        User current = new User("user123", "me", "me@mail.com");
        current.setFollowedByMe(List.of("u456"));
        current.setFollowers(List.of("u456"));

        when(userRepository.findById("user123")).thenReturn(Optional.of(current));
        when(userRepository.findById("u456")).thenReturn(Optional.empty());

        FriendDTO dto = userService.getFriend("u456", null, null);
        assertNull(dto);
    }

    @Test
    void testGetFriend_mutualFollow_cycleNull_defaultsUsed() {
        User current = new User("user123", "me", "me@mail.com");
        current.setFollowedByMe(List.of("u456"));
        current.setFollowers(List.of("u456"));

        User friend = new User("u456", "Anna", "anna@mail.com");

        when(userRepository.findById("user123")).thenReturn(Optional.of(current));
        when(userRepository.findById("u456")).thenReturn(Optional.of(friend));

        FriendDTO dto = userService.getFriend("u456", null, null);

        assertNotNull(dto);
        assertEquals(0, dto.getCycleLength());
        assertEquals(CyclePhase.IDK, dto.getCyclePhase());
    }

    @Test
    void testSearchUsers_shouldExcludeCurrentUserAndMarkFollowsCorrectly() {
        User currentUser = new User("user123", "Ich", "ich@mail.com");
        currentUser.setFollowedByMe(List.of("u1"));
        currentUser.setFollowers(List.of("u1"));

        User u1 = new User("u1", "Anna", "anna@mail.com");
        u1.setAvatar("avatar1.png");
        u1.setStatus("Online");

        User self = new User("user123", "Ich", "ich@mail.com");

        when(userRepository.findById("user123")).thenReturn(Optional.of(currentUser));
        when(userRepository.findByNicknameContainingIgnoreCase("a"))
                .thenReturn(List.of(u1, self)); // auch sich selbst enthalten

        List<UserDTO> result = userService.searchUsers("a");

        assertEquals(1, result.size());
        UserDTO dto = result.get(0);
        assertEquals("u1", dto.getId());
        assertTrue(dto.isFollowedByMe());
        assertTrue(dto.isFollower());
    }

    @Test
    void testGetFollowedUsers_shouldOnlyReturnMutuals() {
        User currentUser = new User("user123", "Ich", "ich@mail.com");
        currentUser.setFollowedByMe(List.of("u1", "u2"));
        currentUser.setFollowers(List.of("u1")); // nur u1 folgt zurück

        User u1 = new User("u1", "Anna", "anna@mail.com");
        User u2 = new User("u2", "Ben", "ben@mail.com"); // folgt nicht zurück

        when(userRepository.findById("user123")).thenReturn(Optional.of(currentUser));
        when(userRepository.findById("u1")).thenReturn(Optional.of(u1));
        when(userRepository.findById("u2")).thenReturn(Optional.of(u2));

        List<UserDTO> result = userService.getFollowedUsers();

        assertEquals(1, result.size());
        assertEquals("u1", result.get(0).getId());
    }

    @Test
    void testGetRequestedUsers_shouldReturnNotFollowedBackUsers() {
        User currentUser = new User("user123", "Ich", "ich@mail.com");
        currentUser.setFollowedByMe(List.of("u1"));
        currentUser.setFollowers(List.of("u1", "u2")); // u2 folgt mir, aber ich ihm nicht

        User u1 = new User("u1", "Anna", "anna@mail.com"); // folgt mir, ich ihr auch
        User u2 = new User("u2", "Ben", "ben@mail.com"); // folgt mir, ich nicht

        when(userRepository.findById("user123")).thenReturn(Optional.of(currentUser));
        when(userRepository.findById("u1")).thenReturn(Optional.of(u1));
        when(userRepository.findById("u2")).thenReturn(Optional.of(u2));

        List<UserDTO> result = userService.getRequestedUsers();

        assertEquals(1, result.size());
        assertEquals("u2", result.get(0).getId());
    }

}
