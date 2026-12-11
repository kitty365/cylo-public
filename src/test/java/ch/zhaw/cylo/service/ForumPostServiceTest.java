package ch.zhaw.cylo.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import ch.zhaw.cylo.model.Comment;
import ch.zhaw.cylo.model.CommentCreateDTO;
import ch.zhaw.cylo.model.Cycle;
import ch.zhaw.cylo.model.CyclePhase;
import ch.zhaw.cylo.model.CycleState;
import ch.zhaw.cylo.model.Post;
import ch.zhaw.cylo.model.PostCreateDTO;
import ch.zhaw.cylo.model.User;
import ch.zhaw.cylo.repository.ForumPostRepository;

@ExtendWith(MockitoExtension.class)
public class ForumPostServiceTest {

    @Mock
    private ForumPostRepository postRepository;

    @Mock
    private CycleService cycleService;

    @Mock
    private UserService userService;

    @InjectMocks
    private ForumPostService forumPostService;

    @Test
    void testCreatePostWithAutoPhaseAndDay() {
        String userId = "u1";
        when(cycleService.getCurrentDay(userId)).thenReturn(3);
        when(cycleService.getCurrentCycle(userId)).thenReturn(
                new Cycle(null, 28, "2024-05-19", userId, new ArrayList<>(), CycleState.CURRENT,
                        CyclePhase.FOLLICULAR));

        PostCreateDTO dto = new PostCreateDTO();
        dto.setText("Mein Text");
        dto.setNickname("Noemi");
        dto.setUserId(userId);

        Post expected = new Post("p1", "Mein Text", "Noemi", userId, 3, CyclePhase.FOLLICULAR, LocalDateTime.now(),
                new ArrayList<>());
        when(postRepository.save(any(Post.class))).thenReturn(expected);

        Post savedPost = forumPostService.createPost(dto);

        assertNotNull(savedPost);
        assertEquals("Mein Text", savedPost.getText());
        assertEquals(3, savedPost.getCycleDay());
        assertEquals(CyclePhase.FOLLICULAR, savedPost.getCyclePhase());
    }

    @Test
    void testCreatePostWithExplicitDayAndPhase() {
        PostCreateDTO dto = new PostCreateDTO();
        dto.setText("Text");
        dto.setNickname("Anna");
        dto.setUserId("u2");
        dto.setCycleDay(10);
        dto.setCyclePhase(CyclePhase.OVULATION);

        Post expected = new Post("p2", "Text", "Anna", "u2", 10, CyclePhase.OVULATION, LocalDateTime.now(),
                new ArrayList<>());
        when(postRepository.save(any(Post.class))).thenReturn(expected);

        Post savedPost = forumPostService.createPost(dto);

        assertEquals("Text", savedPost.getText());
        assertEquals(10, savedPost.getCycleDay());
        assertEquals(CyclePhase.OVULATION, savedPost.getCyclePhase());
    }

    @Test
    void testAddCommentWithAutoDayAndPhase() {
        String postId = "p1";
        String userId = "u1";

        Post post = new Post();
        post.setComments(new ArrayList<>());

        Cycle cycle = new Cycle(null, 28, "2024-05-19", userId, new ArrayList<>(), CycleState.CURRENT,
                CyclePhase.LUTEAL);

        when(postRepository.findById(postId)).thenReturn(Optional.of(post));
        when(cycleService.getCurrentDay(userId)).thenReturn(5);
        when(cycleService.getCurrentCycle(userId)).thenReturn(cycle);
        when(postRepository.save(any(Post.class))).thenAnswer(i -> i.getArgument(0));

        CommentCreateDTO dto = new CommentCreateDTO();
        dto.setText("Cool!");
        dto.setNickname("Noemi");
        dto.setUserId(userId);

        Optional<Post> result = forumPostService.addComment(postId, dto);

        assertTrue(result.isPresent());
        assertEquals(1, result.get().getComments().size());
        Comment comment = result.get().getComments().get(0);
        assertEquals("Cool!", comment.getText());
        assertEquals("Noemi", comment.getNickname());
        assertEquals(5, comment.getCycleDay());
        assertEquals(CyclePhase.LUTEAL, comment.getCyclePhase());
    }

    @Test
    void testGetFriendPostsReturnsOwnAndFriendsPosts() {
        String currentUserId = "u1";

        User mockUser = new User();
        mockUser.setId(currentUserId);
        mockUser.setFollowedByMe(new ArrayList<>(Arrays.asList("u2", "u3")));

        Post p1 = new Post();
        p1.setUserId("u1");

        Post p2 = new Post();
        p2.setUserId("u2");

        List<Post> expected = Arrays.asList(p1, p2);

        when(userService.getById(currentUserId)).thenReturn(mockUser);
        when(postRepository.findByUserIdInOrderByCreatedAtDesc(Arrays.asList("u2", "u3", "u1"))).thenReturn(expected);

        List<Post> result = forumPostService.getFriendPosts(currentUserId);

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(p -> p.getUserId().equals("u1")));
        assertTrue(result.stream().anyMatch(p -> p.getUserId().equals("u2")));
    }

    @Test
    void testGetPostById_shouldReturnPostIfExists() {
        Post post = new Post();
        post.setId("p123");
        when(postRepository.findById("p123")).thenReturn(Optional.of(post));

        Optional<Post> result = forumPostService.getPostById("p123");

        assertTrue(result.isPresent());
        assertEquals("p123", result.get().getId());
    }

    @Test
    void testDeletePost_shouldCallRepositoryDeleteById() {
        Post post = new Post();
        post.setId("deleteId");

        forumPostService.deletePost("deleteId");

        // verify ist von Mockito: prüft, dass Methode aufgerufen wurde
        verify(postRepository).deleteById("deleteId");
    }

    @Test
    void testDeleteComment_shouldRemoveOwnComment() {
        String userId = "u1";
        Comment comment = new Comment("text", "Noemi", userId, 3, CyclePhase.MENSTRUATION, LocalDateTime.now());
        Post post = new Post();
        post.setComments(new ArrayList<>(List.of(comment)));

        boolean removed = forumPostService.deleteComment(post, 0, userId);

        assertTrue(removed);
        assertEquals(0, post.getComments().size());
        verify(postRepository).save(post);
    }

    @Test
    void testDeleteComment_shouldNotRemoveOtherUserComment() {
        String userId = "u1";
        String otherUserId = "u2";

        Comment comment = new Comment("text", "Anna", otherUserId, 3, CyclePhase.OVULATION, LocalDateTime.now());
        Post post = new Post();
        post.setComments(new ArrayList<>(List.of(comment)));

        boolean removed = forumPostService.deleteComment(post, 0, userId);

        assertEquals(false, removed); // darf nicht löschen
        assertEquals(1, post.getComments().size());
    }

    @Test
    void testGetAllPostsReturnsList() {
        List<Post> expected = List.of(new Post(), new Post());
        when(postRepository.findAll()).thenReturn(expected);

        List<Post> result = forumPostService.getAllPosts();

        assertEquals(2, result.size());
    }

    @Test
    void testAddCommentWithNullPhaseUsesFallback() {
        String postId = "p123";
        String userId = "userA";

        Post post = new Post();
        post.setComments(new ArrayList<>());

        CommentCreateDTO dto = new CommentCreateDTO();
        dto.setText("Schöner Beitrag!");
        dto.setNickname("Lena");
        dto.setUserId(userId);
        dto.setCycleDay(null);
        dto.setCyclePhase(null);

        Cycle cycle = new Cycle();
        cycle.setCurrentPhase(CyclePhase.LUTEAL);

        when(postRepository.findById(postId)).thenReturn(Optional.of(post));
        when(cycleService.getCurrentDay(userId)).thenReturn(4);
        when(cycleService.getCurrentCycle(userId)).thenReturn(cycle);
        when(postRepository.save(any(Post.class))).thenAnswer(i -> i.getArgument(0));

        Optional<Post> result = forumPostService.addComment(postId, dto);

        assertTrue(result.isPresent());
        assertEquals(1, result.get().getComments().size());
        Comment comment = result.get().getComments().get(0);
        assertEquals("Lena", comment.getNickname());
        assertEquals(CyclePhase.LUTEAL, comment.getCyclePhase()); // fallback aus aktuellem Cycle
        assertEquals(4, comment.getCycleDay());
    }

    @ParameterizedTest
    @CsvSource({
            "10, FOLLICULAR",
            "14, OVULATION",
            "20, LUTEAL"
    })
    void testAddComment_withExplicitValues(int cycleDay, CyclePhase phase) {
        String postId = "p123";
        String userId = "testUser";

        Post post = new Post();
        post.setComments(new ArrayList<>());

        CommentCreateDTO dto = new CommentCreateDTO();
        dto.setUserId(userId);
        dto.setText("Hallo");
        dto.setNickname("Testerin");
        dto.setCycleDay(cycleDay);
        dto.setCyclePhase(phase);

        when(postRepository.findById(postId)).thenReturn(Optional.of(post));
        when(postRepository.save(any(Post.class))).thenAnswer(i -> i.getArgument(0));

        Optional<Post> result = forumPostService.addComment(postId, dto);

        assertTrue(result.isPresent());
        Comment comment = result.get().getComments().get(0);
        assertEquals(cycleDay, comment.getCycleDay());
        assertEquals(phase, comment.getCyclePhase());
        assertEquals("Hallo", comment.getText());
        assertEquals("Testerin", comment.getNickname());
    }

}
