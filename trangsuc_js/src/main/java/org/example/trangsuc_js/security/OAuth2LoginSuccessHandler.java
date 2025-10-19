package org.example.trangsuc_js.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Handler tối thiểu: login xong thì redirect về FE.
 * Bạn có thể bổ sung tạo user, generate JWT, set cookie... sau.
 */
@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    // Có thể @Value("${app.base-url}") để đọc URL FE từ properties
    private static final String DEFAULT_REDIRECT = "http://localhost:4200";

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {

        // TODO: nếu cần, lấy thông tin Google user tại đây:
        // OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        response.sendRedirect(DEFAULT_REDIRECT);
    }
}