package ch.zhaw.cylo.controller;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import ch.zhaw.cylo.model.Post;
import ch.zhaw.cylo.model.User;
import ch.zhaw.cylo.service.AdminService;
import ch.zhaw.cylo.service.UserService;

@WebMvcTest(AdminController.class)
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdminService adminService;

    @MockBean
    private UserService userService;

    private User createAdmin() {
        User admin = new User();
        admin.setId("admin123");
        admin.setRole("ADMIN");
        return admin;
    }

    private User createUser() {
        User user = new User();
        user.setId("user456");
        user.setRole("USER");
        return user;
    }

    @Test
    @WithMockUser(username = "admin123", roles = { "ADMIN" })
    void shouldReturnAllUsersAsAdmin() throws Exception {
        when(userService.getCurrentUserId()).thenReturn("admin123");
        when(userService.getById("admin123")).thenReturn(createAdmin());
        when(adminService.getAllUsers()).thenReturn(List.of(createAdmin(), createUser()));

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser(username = "user456", roles = { "USER" })
    void shouldReturnForbiddenForUsersWhenGettingAllUsers() throws Exception {
        when(userService.getCurrentUserId()).thenReturn("user456");
        when(userService.getById("user456")).thenReturn(createUser());

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin123", roles = { "ADMIN" })
    void shouldReturnAllPostsAsAdmin() throws Exception {
        when(userService.getCurrentUserId()).thenReturn("admin123");
        when(userService.getById("admin123")).thenReturn(createAdmin());

        Post examplePost = new Post("1", "Text", "Nickname", "authorId", 0, null, LocalDateTime.now(), List.of());
        when(adminService.getAllPosts()).thenReturn(List.of(examplePost));

        mockMvc.perform(get("/api/admin/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].text").value("Text"));
    }

    @Test
    @WithMockUser(username = "user456", roles = { "USER" })
    void shouldReturnForbiddenForUsersWhenGettingAllPosts() throws Exception {
        when(userService.getCurrentUserId()).thenReturn("user456");
        when(userService.getById("user456")).thenReturn(createUser());

        mockMvc.perform(get("/api/admin/posts"))
                .andExpect(status().isForbidden());
    }

 

    @Test
    @WithMockUser(username = "user456", roles = { "USER" })
    void shouldNotDeletePostAsUser() throws Exception {
        when(userService.getCurrentUserId()).thenReturn("user456");
        when(userService.getById("user456")).thenReturn(createUser());

        mockMvc.perform(delete("/api/admin/posts/post123"))
                .andExpect(status().isForbidden());

        verify(adminService, never()).deletePostById(anyString());
    }

    @Test
    @WithMockUser(username = "admin123", roles = { "ADMIN" })
    void shouldDeletePostAsAdmin() throws Exception {
        when(userService.getCurrentUserId()).thenReturn("admin123");
        when(userService.getById("admin123")).thenReturn(createAdmin());

        doNothing().when(adminService).deletePostById("post123");

        mockMvc.perform(delete("/api/admin/posts/post123").with(csrf()))
                .andExpect(status().isNoContent());
    }

}
