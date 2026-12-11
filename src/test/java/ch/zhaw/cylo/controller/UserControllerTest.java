package ch.zhaw.cylo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.zhaw.cylo.model.Cycle;
import ch.zhaw.cylo.model.CyclePhase;
import ch.zhaw.cylo.model.FriendDTO;
import ch.zhaw.cylo.model.User;
import ch.zhaw.cylo.model.UserDTO;
import ch.zhaw.cylo.security.TestSecurityConfig;
import ch.zhaw.cylo.service.AdminService;
import ch.zhaw.cylo.service.CycleService;
import ch.zhaw.cylo.service.UserService;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestSecurityConfig.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private UserService userService;

    @MockBean
    private CycleService cycleService;

    @MockBean
    private AdminService adminService;

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final String TEST_USER_ID = "test-user-123";
    private static final String TEST_TARGET_USER_ID = "target-user-456";

    @Test
    @Order(1)
    public void testGetCurrentCycleInfo_success() throws Exception {
        when(userService.getCurrentUserId()).thenReturn(TEST_USER_ID);
        when(cycleService.getCurrentDay(TEST_USER_ID)).thenReturn(15);
        when(cycleService.getCurrentPhase(TEST_USER_ID)).thenReturn(CyclePhase.LUTEAL);

        mvc.perform(get("/api/profile/cycleinfo")
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cycleDay").value(15))
                .andExpect(jsonPath("$.cyclePhase").value("LUTEAL"));
    }

    @Test
    @Order(2)
    public void testGetCurrentCycleInfo_unauthorized() throws Exception {
        when(userService.getCurrentUserId()).thenReturn(null);

        mvc.perform(get("/api/profile/cycleinfo")
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(3)
    public void testGetAllCycles_success() throws Exception {
        when(userService.getCurrentUserId()).thenReturn(TEST_USER_ID);
        
        Cycle cycle1 = new Cycle();
        cycle1.setStartDate("2025-05-01");
        cycle1.setCycleLength(28);
        
        Cycle cycle2 = new Cycle();
        cycle2.setStartDate("2025-04-03");
        cycle2.setCycleLength(30);
        
        List<Cycle> cycles = Arrays.asList(cycle1, cycle2);
        when(cycleService.getAllCyclesFromUser(TEST_USER_ID)).thenReturn(cycles);

        mvc.perform(get("/api/user/allcycles")
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].startDate").value("2025-05-01")) // neuester zuerst
                .andExpect(jsonPath("$[1].startDate").value("2025-04-03"));
    }

    @Test
    @Order(4)
    public void testGetAllCycles_unauthorized() throws Exception {
        when(userService.getCurrentUserId()).thenReturn(null);

        mvc.perform(get("/api/user/allcycles")
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(5)
    public void testGetAllCycles_internalServerError() throws Exception {
        when(userService.getCurrentUserId()).thenReturn(TEST_USER_ID);
        when(cycleService.getAllCyclesFromUser(TEST_USER_ID)).thenThrow(new RuntimeException("Database error"));

        mvc.perform(get("/api/user/allcycles")
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

   

    @Test
    @Order(8)
    public void testSearchUsers_success() throws Exception {
        UserDTO user1 = new UserDTO();
        user1.setId("user1");
        user1.setNickname("TestUser1");
        
        UserDTO user2 = new UserDTO();
        user2.setId("user2");
        user2.setNickname("TestUser2");

        List<UserDTO> searchResults = Arrays.asList(user1, user2);
        when(userService.searchUsers("test")).thenReturn(searchResults);

        mvc.perform(get("/api/user/search")
                .param("query", "test")
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nickname").value("TestUser1"))
                .andExpect(jsonPath("$[1].nickname").value("TestUser2"));
    }

    @Test
    @Order(9)
    public void testSearchUsers_emptyResult() throws Exception {
        when(userService.searchUsers("nonexistent")).thenReturn(Collections.emptyList());

        mvc.perform(get("/api/user/search")
                .param("query", "nonexistent")
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @Order(10)
    public void testFollowUser_success() throws Exception {
        when(userService.getCurrentUserId()).thenReturn(TEST_USER_ID);
        doNothing().when(userService).followUser(TEST_USER_ID, TEST_TARGET_USER_ID);

        mvc.perform(post("/api/user/follow/" + TEST_TARGET_USER_ID)
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    @Order(11)
    public void testFollowUser_selfFollow_badRequest() throws Exception {
        when(userService.getCurrentUserId()).thenReturn(TEST_USER_ID);

        mvc.perform(post("/api/user/follow/" + TEST_USER_ID) // Same user ID
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(12)
    public void testFollowUser_unauthorized() throws Exception {
        when(userService.getCurrentUserId()).thenReturn(null);

        mvc.perform(post("/api/user/follow/" + TEST_TARGET_USER_ID)
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(13)
    public void testFollowUser_internalServerError() throws Exception {
        when(userService.getCurrentUserId()).thenReturn(TEST_USER_ID);
        doThrow(new RuntimeException("Database error"))
                .when(userService).followUser(TEST_USER_ID, TEST_TARGET_USER_ID);

        mvc.perform(post("/api/user/follow/" + TEST_TARGET_USER_ID)
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    @Test
    @Order(14)
    public void testUnfollowUser_success() throws Exception {
        when(userService.getCurrentUserId()).thenReturn(TEST_USER_ID);
        doNothing().when(userService).unfollowUser(TEST_USER_ID, TEST_TARGET_USER_ID);

        mvc.perform(post("/api/user/unfollow/" + TEST_TARGET_USER_ID)
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    @Order(15)
    public void testUnfollowUser_selfUnfollow_badRequest() throws Exception {
        when(userService.getCurrentUserId()).thenReturn(TEST_USER_ID);

        mvc.perform(post("/api/user/unfollow/" + TEST_USER_ID) // Same user ID
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(16)
    public void testGetFollowedUsers_success() throws Exception {
        UserDTO followedUser = new UserDTO();
        followedUser.setId("followed-user");
        followedUser.setNickname("FollowedUser");

        List<UserDTO> followedUsers = Arrays.asList(followedUser);
        when(userService.getFollowedUsers()).thenReturn(followedUsers);

        mvc.perform(get("/api/user/following")
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nickname").value("FollowedUser"));
    }

    @Test
    @Order(17)
    public void testGetRequestedUsers_success() throws Exception {
        UserDTO requestedUser = new UserDTO();
        requestedUser.setId("requested-user");
        requestedUser.setNickname("RequestedUser");

        List<UserDTO> requestedUsers = Arrays.asList(requestedUser);
        when(userService.getRequestedUsers()).thenReturn(requestedUsers);

        mvc.perform(get("/api/user/requested")
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nickname").value("RequestedUser"));
    }

    @Test
    @Order(18)
    public void testGetStatus_success() throws Exception {
        when(userService.getCurrentUserId()).thenReturn(TEST_USER_ID);
        
        User user = new User();
        user.setId(TEST_USER_ID);
        user.setStatus("Happy today!");
        
        when(userService.getById(TEST_USER_ID)).thenReturn(user);

        MvcResult result = mvc.perform(get("/api/user/status")
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isOk())
                .andReturn();

        String status = result.getResponse().getContentAsString();
        assertEquals("Happy today!", status);
    }

    @Test
    @Order(19)
    public void testGetStatus_unauthorized() throws Exception {
        when(userService.getCurrentUserId()).thenReturn(null);

        mvc.perform(get("/api/user/status")
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(20)
    public void testGetStatus_internalServerError() throws Exception {
        when(userService.getCurrentUserId()).thenReturn(TEST_USER_ID);
        when(userService.getById(TEST_USER_ID)).thenThrow(new RuntimeException("Database error"));

        mvc.perform(get("/api/user/status")
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    @Test
    @Order(21)
    public void testUpdateStatus_success() throws Exception {
        when(userService.getCurrentUserId()).thenReturn(TEST_USER_ID);
        doNothing().when(userService).updateUserStatus(TEST_USER_ID, "New status");

        String jsonBody = """
                {
                    "status": "New status"
                }
                """;

        mvc.perform(post("/api/user/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonBody)
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    @Order(22)
    public void testUpdateStatus_internalServerError() throws Exception {
        when(userService.getCurrentUserId()).thenReturn(TEST_USER_ID);
        doThrow(new RuntimeException("Update failed"))
                .when(userService).updateUserStatus(anyString(), anyString());

        String jsonBody = """
                {
                    "status": "New status"
                }
                """;

        mvc.perform(post("/api/user/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonBody)
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    @Test
    @Order(23)
    public void testGetUserById_success() throws Exception {
        User user = new User();
        user.setId(TEST_TARGET_USER_ID);
        user.setNickname("TargetUser");
        
        UserDTO userDTO = new UserDTO();
        userDTO.setId(TEST_TARGET_USER_ID);
        userDTO.setNickname("TargetUser");

        when(userService.getById(TEST_TARGET_USER_ID)).thenReturn(user);
        when(userService.toDTO(user)).thenReturn(userDTO);

        mvc.perform(get("/api/user/" + TEST_TARGET_USER_ID)
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TEST_TARGET_USER_ID))
                .andExpect(jsonPath("$.nickname").value("TargetUser"));
    }

    @Test
    @Order(24)
    public void testGetUserById_notFound() throws Exception {
        when(userService.getById("nonexistent")).thenReturn(null);

        mvc.perform(get("/api/user/nonexistent")
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(25)
    public void testGetUserById_internalServerError() throws Exception {
        when(userService.getById(anyString())).thenThrow(new RuntimeException("Database error"));

        mvc.perform(get("/api/user/" + TEST_TARGET_USER_ID)
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    @Test
    @Order(26)
    public void testGetUserStatusById_success() throws Exception {
        User user = new User();
        user.setId(TEST_TARGET_USER_ID);
        user.setStatus("User status");

        when(userService.getById(TEST_TARGET_USER_ID)).thenReturn(user);

        MvcResult result = mvc.perform(get("/api/user/" + TEST_TARGET_USER_ID + "/status")
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isOk())
                .andReturn();

        String status = result.getResponse().getContentAsString();
        assertEquals("User status", status);
    }

    @Test
    @Order(27)
    public void testGetUserStatusById_notFound() throws Exception {
        when(userService.getById("nonexistent")).thenReturn(null);

        mvc.perform(get("/api/user/nonexistent/status")
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(28)
    public void testGetFriend_success() throws Exception {
        Cycle currentCycle = new Cycle();
        currentCycle.setStartDate("2025-05-01");
        
        CyclePhase phase = CyclePhase.FOLLICULAR;
        
        FriendDTO friendDTO = new FriendDTO();
        friendDTO.setId(TEST_TARGET_USER_ID);
        friendDTO.setNickname("FriendUser");

        when(cycleService.getCurrentCycle(TEST_TARGET_USER_ID)).thenReturn(currentCycle);
        when(cycleService.getCurrentPhase(TEST_TARGET_USER_ID)).thenReturn(phase);
        when(userService.getFriend(TEST_TARGET_USER_ID, phase, currentCycle)).thenReturn(friendDTO);

        mvc.perform(get("/api/user/getFriend")
                .param("id", TEST_TARGET_USER_ID)
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TEST_TARGET_USER_ID))
                .andExpect(jsonPath("$.nickname").value("FriendUser"));
    }

    @Test
    @Order(29)
    public void testGetFriend_notFound() throws Exception {
        when(cycleService.getCurrentCycle(TEST_TARGET_USER_ID)).thenReturn(null);
        when(cycleService.getCurrentPhase(TEST_TARGET_USER_ID)).thenReturn(null);
        when(userService.getFriend(anyString(), any(), any())).thenReturn(null);

        mvc.perform(get("/api/user/getFriend")
                .param("id", TEST_TARGET_USER_ID)
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(30)
    public void testGetFriend_internalServerError() throws Exception {
        when(cycleService.getCurrentCycle(anyString())).thenThrow(new RuntimeException("Database error"));

        mvc.perform(get("/api/user/getFriend")
                .param("id", TEST_TARGET_USER_ID)
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    @Test
    @Order(31)
    public void testGetCurrentUser_success() throws Exception {
        when(userService.getCurrentUserId()).thenReturn(TEST_USER_ID);
        
        User user = new User();
        user.setId(TEST_USER_ID);
        user.setNickname("CurrentUser");
        
        UserDTO userDTO = new UserDTO();
        userDTO.setId(TEST_USER_ID);
        userDTO.setNickname("CurrentUser");

        when(userService.getById(TEST_USER_ID)).thenReturn(user);
        when(userService.toDTO(user)).thenReturn(userDTO);

        mvc.perform(get("/api/user/me")
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TEST_USER_ID))
                .andExpect(jsonPath("$.nickname").value("CurrentUser"));
    }

    @Test
    @Order(32)
    public void testGetCurrentUser_unauthorized() throws Exception {
        when(userService.getCurrentUserId()).thenThrow(new RuntimeException("No authentication"));

        mvc.perform(get("/api/user/me")
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }

    // Parametrisierte Tests
    @ParameterizedTest
    @Order(35)
    @ValueSource(strings = {"test", "user", "admin", "friend"})
    public void testSearchUsers_differentQueries(String query) throws Exception {
        UserDTO user = new UserDTO();
        user.setNickname(query + "User");
        
        when(userService.searchUsers(query)).thenReturn(Arrays.asList(user));

        mvc.perform(get("/api/user/search")
                .param("query", query)
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @ParameterizedTest
    @Order(36)
    @ValueSource(strings = {"Happy!", "Feeling great", "Tired today", ""})
    public void testUpdateStatus_differentStatuses(String status) throws Exception {
        when(userService.getCurrentUserId()).thenReturn(TEST_USER_ID);
        doNothing().when(userService).updateUserStatus(TEST_USER_ID, status);

        String jsonBody = String.format("""
                {
                    "status": "%s"
                }
                """, status);

        mvc.perform(post("/api/user/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonBody)
                .header(HttpHeaders.AUTHORIZATION, TestSecurityConfig.USER))
                .andDo(print())
                .andExpect(status().isOk());
    }

    // Unauthorized Tests
    @Test
    @Order(40)
    public void testGetCurrentCycleInfo_noAuthHeader() throws Exception {
        mvc.perform(get("/api/profile/cycleinfo"))
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(41)
    public void testGetAllCycles_noAuthHeader() throws Exception {
        mvc.perform(get("/api/user/allcycles"))
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }

 

    @Test
    @Order(43)
    public void testGetStatus_noAuthHeader() throws Exception {
        mvc.perform(get("/api/user/status"))
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }



    @Test
    @Order(45)
    public void testGetCurrentUser_noAuthHeader() throws Exception {
        mvc.perform(get("/api/user/me"))
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }
}