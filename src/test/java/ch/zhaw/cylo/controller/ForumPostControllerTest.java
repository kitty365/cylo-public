package ch.zhaw.cylo.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.zhaw.cylo.model.CommentCreateDTO;
import ch.zhaw.cylo.model.CyclePhase;
import ch.zhaw.cylo.model.Post;
import ch.zhaw.cylo.model.PostCreateDTO;
import ch.zhaw.cylo.service.ForumPostService;
import ch.zhaw.cylo.service.UserService;

@SpringBootTest
@AutoConfigureMockMvc
public class ForumPostControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockBean
        private ForumPostService forumPostService;

        @MockBean
        private UserService userService;

        @Autowired
        private ObjectMapper objectMapper;

        @Test
        void getFriendPosts_returnsOk() throws Exception {
                when(userService.getCurrentUserId()).thenReturn("test-user");
                when(forumPostService.getFriendPosts("test-user")).thenReturn(Collections.emptyList());

                mockMvc.perform(get("/api/forum/posts")
                                .with(jwt().jwt(jwt -> jwt.subject("test-user"))))
                                .andExpect(status().isOk());
        }

        @Test
        void createPost_returnsCreated() throws Exception {
                when(userService.getCurrentUserId()).thenReturn("test-user");

                PostCreateDTO dto = new PostCreateDTO();
                dto.setText("Hallo Welt");
                dto.setNickname("Testerin");

                Post post = new Post("123", "Hallo Welt", "Testerin", "test-user", 1, CyclePhase.FOLLICULAR,
                                LocalDateTime.now(), Collections.emptyList());
                when(forumPostService.createPost(any(PostCreateDTO.class))).thenReturn(post);

                mockMvc.perform(post("/api/forum/posts")
                                .with(jwt().jwt(jwt -> jwt.subject("test-user")))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                                .andExpect(status().isCreated());
        }

        @Test
        void addComment_returnsOk() throws Exception {
                when(userService.getCurrentUserId()).thenReturn("test-user");

                CommentCreateDTO dto = new CommentCreateDTO();
                dto.setText("Kommentar");
                dto.setNickname("Testerin");

                Post updatedPost = new Post(); // Dummy
                when(forumPostService.addComment(Mockito.eq("123"), any(CommentCreateDTO.class)))
                                .thenReturn(Optional.of(updatedPost));

                mockMvc.perform(post("/api/forum/posts/123/comments")
                                .with(jwt().jwt(jwt -> jwt.subject("test-user")))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                                .andExpect(status().isOk());
        }

        @Test
        void addComment_returnsNotFound() throws Exception {
                when(userService.getCurrentUserId()).thenReturn("test-user");

                CommentCreateDTO dto = new CommentCreateDTO();
                dto.setText("Kommentar");
                dto.setNickname("Testerin");

                when(forumPostService.addComment(Mockito.eq("123"), any(CommentCreateDTO.class)))
                                .thenReturn(Optional.empty());

                mockMvc.perform(post("/api/forum/posts/123/comments")
                                .with(jwt().jwt(jwt -> jwt.subject("test-user")))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                                .andExpect(status().isNotFound());
        }

        @WithMockUser // falls du Security hast, sonst entfernen
        @Test
        void getFriendPosts_returnsUnauthorized_whenUserIsNull() throws Exception {
                when(userService.getCurrentUserId()).thenReturn(null);

                mockMvc.perform(get("/api/forum/posts"))
                                .andExpect(status().isUnauthorized());
        }

        @WithMockUser
        @Test
        void createPost_returnsUnauthorized_whenUserIsNull() throws Exception {
                when(userService.getCurrentUserId()).thenReturn(null);

                PostCreateDTO dto = new PostCreateDTO();
                dto.setText("Test");

                mockMvc.perform(post("/api/forum/posts")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                                .andExpect(status().isUnauthorized());
        }

        @WithMockUser
        @Test
        void addComment_returnsUnauthorized_whenUserIsNull() throws Exception {
                when(userService.getCurrentUserId()).thenReturn(null);

                CommentCreateDTO commentDTO = new CommentCreateDTO();
                commentDTO.setText("Nice post!");

                mockMvc.perform(post("/api/forum/posts/123/comments")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(commentDTO)))
                                .andExpect(status().isUnauthorized());
        }

        @Test
        void deletePost_returnsNoContent_whenAuthorizedAndPostExists() throws Exception {
                String userId = "test-user";
                String postId = "post123";

                Post post = new Post();
                post.setId(postId);
                post.setUserId(userId);

                when(userService.getCurrentUserId()).thenReturn(userId);
                when(forumPostService.getPostById(postId)).thenReturn(Optional.of(post));

                mockMvc.perform(delete("/api/forum/posts/{postId}", postId)
                                .with(jwt().jwt(jwt -> jwt.subject(userId))))
                                .andExpect(status().isNoContent());
        }

        @Test
        void deletePost_returnsForbidden_whenPostNotOwned() throws Exception {
                String userId = "test-user";
                String postId = "post123";

                Post post = new Post();
                post.setId(postId);
                post.setUserId("other-user");

                when(userService.getCurrentUserId()).thenReturn(userId);
                when(forumPostService.getPostById(postId)).thenReturn(Optional.of(post));

                mockMvc.perform(delete("/api/forum/posts/{postId}", postId)
                                .with(jwt().jwt(jwt -> jwt.subject(userId))))
                                .andExpect(status().isForbidden());
        }

        @WithMockUser
        @Test
        void deletePost_returnsUnauthorized_whenUserNull() throws Exception {
                when(userService.getCurrentUserId()).thenReturn(null);

                mockMvc.perform(delete("/api/forum/posts/123")
                                .with(csrf()))
                                .andExpect(status().isUnauthorized());
        }

        @Test
        void deleteComment_returnsNoContent_whenAuthorizedAndRemoved() throws Exception {
                String userId = "test-user";
                String postId = "post123";
                int commentIndex = 0;

                Post post = new Post();
                post.setId(postId);

                when(userService.getCurrentUserId()).thenReturn(userId);
                when(forumPostService.getPostById(postId)).thenReturn(Optional.of(post));
                when(forumPostService.deleteComment(post, commentIndex, userId)).thenReturn(true);

                mockMvc.perform(delete("/api/forum/posts/{postId}/comments/{index}", postId, commentIndex)
                                .with(jwt().jwt(jwt -> jwt.subject(userId))))
                                .andExpect(status().isNoContent());
        }

        @Test
        void deleteComment_returnsForbidden_whenNotAllowed() throws Exception {
                String userId = "test-user";
                String postId = "post123";
                int commentIndex = 1;

                Post post = new Post();
                post.setId(postId);

                when(userService.getCurrentUserId()).thenReturn(userId);
                when(forumPostService.getPostById(postId)).thenReturn(Optional.of(post));
                when(forumPostService.deleteComment(post, commentIndex, userId)).thenReturn(false);

                mockMvc.perform(delete("/api/forum/posts/{postId}/comments/{index}", postId, commentIndex)
                                .with(jwt().jwt(jwt -> jwt.subject(userId))))
                                .andExpect(status().isForbidden());
        }

        @Test
        void deleteComment_returnsNotFound_whenPostMissing() throws Exception {
                String userId = "test-user";

                when(userService.getCurrentUserId()).thenReturn(userId);
                when(forumPostService.getPostById("missing")).thenReturn(Optional.empty());

                mockMvc.perform(delete("/api/forum/posts/missing/comments/0")
                                .with(jwt().jwt(jwt -> jwt.subject(userId))))
                                .andExpect(status().isNotFound());
        }

        @WithMockUser
        @Test
        void deleteComment_returnsUnauthorized_whenUserNull() throws Exception {
                when(userService.getCurrentUserId()).thenReturn(null);

                mockMvc.perform(delete("/api/forum/posts/post123/comments/0")
                                .with(csrf()))
                                .andExpect(status().isUnauthorized());
        }

}
