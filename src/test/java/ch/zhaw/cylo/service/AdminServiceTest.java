package ch.zhaw.cylo.service;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;

import ch.zhaw.cylo.model.Post;
import ch.zhaw.cylo.model.User;
import ch.zhaw.cylo.repository.ForumPostRepository;
import ch.zhaw.cylo.repository.UserRepository;

public class AdminServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ForumPostRepository postRepository;

    @InjectMocks
    private AdminService adminService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAllUsers_shouldReturnUserList() {
        List<User> mockUsers = List.of(new User(), new User());
        when(userRepository.findAll()).thenReturn(mockUsers);

        List<User> result = adminService.getAllUsers();

        assertEquals(2, result.size());
        verify(userRepository, times(1)).findAll();
    }

    @Test
    void testGetAllPosts_shouldReturnPostList() {
        List<Post> mockPosts = List.of(new Post(), new Post(), new Post());
        when(postRepository.findAll()).thenReturn(mockPosts);

        List<Post> result = adminService.getAllPosts();

        assertEquals(3, result.size());
        verify(postRepository, times(1)).findAll();
    }

    @Test
    void testDeletePostById_shouldCallRepository() {
        String postId = "abc123";

        adminService.deletePostById(postId);

        verify(postRepository, times(1)).deleteById(postId);
    }
}
