package com.academicerp.security;

import com.academicerp.entity.Department;
import com.academicerp.repository.EmployeeRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

/**
 * Runs once Google has authenticated the user. Google tells us WHO the user is;
 * our employees table decides WHAT they may do (RBAC):
 * email of an employee in the Admin department -> ADMIN, any other Google account -> USER.
 * Then issues our JWT and sends the browser back to the React app.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final EmployeeRepository employeeRepository;
    private final JwtService jwtService;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Override
    @Transactional(readOnly = true)
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OidcUser oidcUser = (OidcUser) authentication.getPrincipal();
        String email = oidcUser.getEmail();

        if (email == null || !Boolean.TRUE.equals(oidcUser.getEmailVerified())) {
            redirect(response, "/login?error=" + "unverified_email");
            return;
        }

        Role role = employeeRepository.findByEmailWithDepartment(email)
                .filter(e -> Department.ADMIN.equalsIgnoreCase(e.getDepartment().getName()))
                .map(e -> Role.ADMIN)
                .orElse(Role.USER);
        String name = oidcUser.getFullName() != null ? oidcUser.getFullName() : email;

        String token = jwtService.issue(new AuthUser(email.toLowerCase(), name, role));
        log.info("Login: {} as {}", email, role);

        // The session was only needed for the OAuth2 handshake (state parameter). The API is stateless.
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        // Token in the URL FRAGMENT (#): browsers never send the fragment to any server or Referer header.
        redirect(response, "/oauth/callback#token=" + token);
    }

    private void redirect(HttpServletResponse response, String pathAndFragment) throws IOException {
        response.sendRedirect(UriComponentsBuilder.fromUriString(frontendUrl).build().toUriString() + pathAndFragment);
    }
}
