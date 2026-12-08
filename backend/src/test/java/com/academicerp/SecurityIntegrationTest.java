package com.academicerp;

import com.academicerp.security.AuthUser;
import com.academicerp.security.JwtService;
import com.academicerp.security.OAuth2LoginSuccessHandler;
import com.academicerp.security.Role;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Runs against the real local MySQL (academic_erp). @Transactional rolls back every test,
 * so courses created here are never kept.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecurityIntegrationTest {

    private static final String ADMIN_EMAIL = "itsrajputaman1206@gmail.com";
    private static final String VALID_COURSE = """
            {"courseCode":"TS901","name":"Test Course","year":2026,"term":"FALL","credits":3,"capacity":30,
             "specialisationId":1,"schedules":[{"day":"MONDAY","time":"10:00","room":"R1","building":"B1"}],
             "prerequisiteIds":[1]}""";

    @Autowired MockMvc mvc;
    @Autowired JwtService jwtService;
    @Autowired OAuth2LoginSuccessHandler successHandler;
    @Value("${app.jwt.secret}") String secret;

    private String adminToken() {
        return "Bearer " + jwtService.issue(new AuthUser(ADMIN_EMAIL, "Admin", Role.ADMIN));
    }

    private String userToken() {
        return "Bearer " + jwtService.issue(new AuthUser("someone@gmail.com", "User", Role.USER));
    }

    // ---------- 401: not signed in / bad token ----------

    @Test
    void noToken_is401() throws Exception {
        mvc.perform(get("/api/courses"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Please sign in first"));
    }

    @Test
    void tamperedToken_is401() throws Exception {
        String token = adminToken();
        mvc.perform(get("/api/courses").header("Authorization", token.substring(0, token.length() - 3) + "abc"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid authentication token"));
    }

    @Test
    void expiredToken_is401() throws Exception {
        String expired = Jwts.builder().issuer("academic-erp").subject(ADMIN_EMAIL).claim("role", "ADMIN")
                .issuedAt(Date.from(Instant.now().minusSeconds(7200)))
                .expiration(Date.from(Instant.now().minusSeconds(60)))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                .compact();
        mvc.perform(get("/api/courses").header("Authorization", "Bearer " + expired))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Session expired, please sign in again"));
    }

    // ---------- Normal User: read-only ----------

    @Test
    void user_canListCourses() throws Exception {
        mvc.perform(get("/api/courses").header("Authorization", userToken()))
                .andExpect(status().isOk());
        mvc.perform(get("/api/specialisations").header("Authorization", userToken()))
                .andExpect(status().isOk());
    }

    @Test
    void user_cannotCreateCourse_403() throws Exception {
        mvc.perform(post("/api/courses").header("Authorization", userToken())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_COURSE))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void user_cannotListFaculty_403() throws Exception {
        mvc.perform(get("/api/employees/faculty").header("Authorization", userToken()))
                .andExpect(status().isForbidden());
    }

    @Test
    void me_returnsRole() throws Exception {
        mvc.perform(get("/api/auth/me").header("Authorization", userToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("USER"));
    }

    // ---------- Admin ----------

    @Test
    void admin_canCreateCourse_201() throws Exception {
        mvc.perform(post("/api/courses").header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_COURSE))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/courses/")))
                .andExpect(jsonPath("$.courseCode").value("TS901"))
                .andExpect(jsonPath("$.prerequisites[0].courseCode").value("CS501"));
    }

    @Test
    void admin_validationStill400_not500() throws Exception {
        mvc.perform(post("/api/courses").header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"credits\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.credits").value("Credits must be at least 1"));
    }

    @Test
    void admin_canListFaculty() throws Exception {
        mvc.perform(get("/api/employees/faculty").header("Authorization", adminToken()))
                .andExpect(status().isOk());
    }

    // ---------- OAuth2 login wiring ----------

    @Test
    void googleLoginEndpoint_redirectsToGoogle() throws Exception {
        mvc.perform(get("/oauth2/authorization/google"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", containsString("accounts.google.com")))
                .andExpect(header().string("Location", containsString("scope=openid%20profile%20email")));
    }

    @Test
    void successHandler_mapsAdminDepartmentEmployeeToAdmin() throws Exception {
        assertThat(roleAfterGoogleLogin(ADMIN_EMAIL)).isEqualTo(Role.ADMIN);
    }

    @Test
    void successHandler_mapsNonAdminEmployeeToUser() throws Exception {
        assertThat(roleAfterGoogleLogin("ravi.kumar@iiitb.example")).isEqualTo(Role.USER);
    }

    @Test
    void successHandler_mapsUnknownGoogleAccountToUser() throws Exception {
        assertThat(roleAfterGoogleLogin("random.person@gmail.com")).isEqualTo(Role.USER);
    }

    /** Simulates the moment Google hands us a verified user, and reads the role from the JWT we issue. */
    private Role roleAfterGoogleLogin(String email) throws Exception {
        OidcIdToken idToken = new OidcIdToken("id-token", Instant.now(), Instant.now().plusSeconds(60),
                Map.of("sub", "123", "email", email, "email_verified", true, "name", "Test Person"));
        DefaultOidcUser oidcUser = new DefaultOidcUser(List.of(), idToken);
        MockHttpServletResponse response = new MockHttpServletResponse();
        successHandler.onAuthenticationSuccess(new MockHttpServletRequest(), response,
                new TestingAuthenticationToken(oidcUser, null));

        String location = response.getRedirectedUrl();
        assertThat(location).startsWith("http://localhost:5173/oauth/callback#token=");
        return jwtService.parse(location.substring(location.indexOf("#token=") + 7)).role();
    }
}
