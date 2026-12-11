package ch.zhaw.cylo.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.zhaw.cylo.model.Comment;
import ch.zhaw.cylo.model.CommentCreateDTO;
import ch.zhaw.cylo.model.Cycle;
import ch.zhaw.cylo.model.CyclePhase;
import ch.zhaw.cylo.model.Post;
import ch.zhaw.cylo.model.PostCreateDTO;
import ch.zhaw.cylo.model.User;
import ch.zhaw.cylo.repository.ForumPostRepository;

@Service
public class ForumPostService {

        @Autowired
        private ForumPostRepository postRepository;

        @Autowired
        private CycleService cycleService;

        @Autowired
        private UserService userService;

        public List<Post> getAllPosts() {
                return postRepository.findAll();
        }

        /**
         * Holt alle Beiträge von Freunden UND eigene Beiträge
         */
        public List<Post> getFriendPosts(String currentUserId) {
                User currentUser = userService.getById(currentUserId);

                // Fallback falls Liste null ist
                List<String> followedUserIds = Optional.ofNullable(currentUser.getFollowedByMe())
                                .orElse(new ArrayList<>());

                // Eigene ID ergänzen, damit auch eigene Posts erscheinen
                if (!followedUserIds.contains(currentUserId)) {
                        followedUserIds.add(currentUserId);
                }
                return postRepository.findByUserIdInOrderByCreatedAtDesc(followedUserIds);
        }

        /**
         * Erstellt einen neuen Post mit automatisch ergänztem Zyklustag und Phase
         */
        public Post createPost(PostCreateDTO dto) {
                String userId = dto.getUserId();

                int day = (dto.getCycleDay() != null)
                                ? dto.getCycleDay()
                                : cycleService.getCurrentDay(userId);

                CyclePhase phase = (dto.getCyclePhase() != null)
                                ? dto.getCyclePhase()
                                : Optional.ofNullable(cycleService.getCurrentCycle(userId))
                                                .map(Cycle::getCurrentPhase)
                                                .orElse(CyclePhase.FOLLICULAR);

                Post post = new Post(
                                null,
                                dto.getText(),
                                dto.getNickname(),
                                userId,
                                day,
                                phase,
                                LocalDateTime.now(),
                                new ArrayList<>());

                return postRepository.save(post);
        }

        /**
         * Fügt einem Beitrag einen Kommentar hinzu
         */
        public Optional<Post> addComment(String postId, CommentCreateDTO dto) {
                return postRepository.findById(postId).map(post -> {
                        String userId = dto.getUserId();

                        int day = (dto.getCycleDay() != null)
                                        ? dto.getCycleDay()
                                        : cycleService.getCurrentDay(userId);

                        CyclePhase phase = (dto.getCyclePhase() != null)
                                        ? dto.getCyclePhase()
                                        : Optional.ofNullable(cycleService.getCurrentCycle(userId))
                                                        .map(Cycle::getCurrentPhase)
                                                        .orElse(CyclePhase.FOLLICULAR);

                        post.getComments().add(new Comment(
                                        dto.getText(),
                                        dto.getNickname(),
                                        userId,
                                        day,
                                        phase, LocalDateTime.now()));

                        return postRepository.save(post);
                });
        }

        public Optional<Post> getPostById(String id) {
    return postRepository.findById(id);
}

public void deletePost(String id) {
    postRepository.deleteById(id);
}

public boolean deleteComment(Post post, int index, String userId) {
    if (index >= 0 && index < post.getComments().size()) {
        if (post.getComments().get(index).getUserId().equals(userId)) {
            post.getComments().remove(index);
            postRepository.save(post);
            return true;
        }
    }
    return false;
}

}
