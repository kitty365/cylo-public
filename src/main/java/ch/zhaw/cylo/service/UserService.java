package ch.zhaw.cylo.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import ch.zhaw.cylo.model.Cycle;
import ch.zhaw.cylo.model.CyclePhase;
import ch.zhaw.cylo.model.FriendDTO;
import ch.zhaw.cylo.model.User;
import ch.zhaw.cylo.model.UserDTO;
import ch.zhaw.cylo.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    

    public String getCurrentUserId() {
        Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return jwt.getClaimAsString("sub");
    }

    public boolean exists(String id) {
        return userRepository.existsById(id);
    }

    public User getById(String id) {
        return userRepository.findById(id).orElse(null);
    }

    public void save(User user) {
        userRepository.save(user);
    }

    public UserDTO toDTO(User user) {
        String currentUserId = getCurrentUserId();
        User current = getById(currentUserId);

        boolean followedByMe = current.getFollowedByMe().contains(user.getId());
        boolean isFollower = current.getFollowers().contains(user.getId());

        return new UserDTO(
                user.getId(),
                user.getNickname(),
                user.getAvatar(),
                followedByMe,
                isFollower,
                user.getStatus(),
                user.getRole());
    }

    public void followUser(String currentUserId, String targetId) {
        if (currentUserId.equals(targetId))
            return;

        User currentUser = userRepository.findById(currentUserId).orElseThrow();
        User targetUser = userRepository.findById(targetId).orElseThrow();

        if (!currentUser.getFollowedByMe().contains(targetId)) {
            currentUser.getFollowedByMe().add(targetId);
        }

        if (!targetUser.getFollowers().contains(currentUserId)) {
            targetUser.getFollowers().add(currentUserId);
        }

        userRepository.save(currentUser);
        userRepository.save(targetUser);
    }

    public void unfollowUser(String currentUserId, String targetId) {
        User currentUser = userRepository.findById(currentUserId).orElseThrow();
        User targetUser = userRepository.findById(targetId).orElseThrow();

        currentUser.getFollowedByMe().remove(targetId);
        targetUser.getFollowers().remove(currentUserId);

        userRepository.save(currentUser);
        userRepository.save(targetUser);
    }

    public List<UserDTO> searchUsers(String query) {
        String currentUserId = getCurrentUserId();
        User currentUser = getById(currentUserId);

        return userRepository.findByNicknameContainingIgnoreCase(query).stream()
                .filter(u -> !u.getId().equals(currentUserId))
                .map(u -> new UserDTO(
                        u.getId(),
                        u.getNickname(),
                        u.getAvatar(),
                        currentUser.getFollowedByMe().contains(u.getId()), // ich folge ihm?
                        currentUser.getFollowers().contains(u.getId()), // folgt mir?
                        u.getStatus(),
                        u.getRole()))
                .collect(Collectors.toList());
    }

    public List<UserDTO> getFollowedUsers() {
        String currentUserId = getCurrentUserId();
        User currentUser = getById(currentUserId);

        return currentUser.getFollowedByMe().stream()
                .map(this::getById)
                // should also be a follower of the current user
                .filter(user -> user != null && currentUser.getFollowers().contains(user.getId()))
                .filter(user -> user != null)
                .map(this::toDTO) // metted reference
                .collect(Collectors.toList());
    }

    public List<UserDTO> getRequestedUsers() {
        // requested users are those who follow the current user but are not followed
        // back
        String currentUserId = getCurrentUserId();
        User currentUser = getById(currentUserId);
        return currentUser.getFollowers().stream()
                .map(this::getById)
                .filter(user -> user != null && !currentUser.getFollowedByMe().contains(user.getId()))
                .map(this::toDTO) // metted reference
                .collect(Collectors.toList());
    }

    public List<UserDTO> getFollowers() {
        String currentUserId = getCurrentUserId();
        User currentUser = getById(currentUserId);

        return currentUser.getFollowers().stream()
                .map(this::getById)
                .filter(user -> user != null)
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public void updateUserStatus(String userId, String status) {
        User user = userRepository.findById(userId).orElseThrow();
        user.setStatus(status);
        userRepository.save(user);
    }

  

    public FriendDTO getFriend(String id, CyclePhase phase, Cycle cycle) {
    String currentUserId = getCurrentUserId();
    User currentUser = getById(currentUserId);
    User friend = getById(id);

    if (friend != null && currentUser.getFollowedByMe().contains(id) && currentUser.getFollowers().contains(id)) {
        return new FriendDTO(
            friend.getId(),
            friend.getNickname(),
            friend.getAvatar(),
            friend.getStatus(),
            cycle != null ? cycle.getCycleLength() : 0,
            phase != null ? phase : CyclePhase.IDK
        );
    }

    return null;
}


}
