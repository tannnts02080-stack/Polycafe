package com.polycafe.api.security;

import com.polycafe.api.entity.Role;
import com.polycafe.api.entity.User;
import com.polycafe.api.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;

    public OAuth2LoginSuccessHandler(UserRepository userRepository, JwtUtils jwtUtils) {
        this.userRepository = userRepository;
        this.jwtUtils = jwtUtils;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        OAuth2User oauthUser = oauthToken.getPrincipal();

        String email = oauthUser.getAttribute("email");
        String name = oauthUser.getAttribute("name");
        String picture = oauthUser.getAttribute("picture"); // Ảnh đại diện Google

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            // User mới → tạo tài khoản tự động
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            user = User.builder()
                    .email(email)
                    .fullName(name)
                    .password(encoder.encode(UUID.randomUUID().toString()))
                    .avatarUrl(picture) // Lưu ảnh Google ngay khi tạo
                    .role(Role.USER)
                    .isActive(true)
                    .build();
        } else {
            // User cũ → cập nhật ảnh nếu chưa có hoặc đổi ảnh
            if (picture != null && (user.getAvatarUrl() == null || user.getAvatarUrl().isBlank())) {
                user.setAvatarUrl(picture);
            }
        }
        user = userRepository.save(user);

        CustomUserDetails userDetails = new CustomUserDetails(user);
        Authentication customAuth = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        
        String jwt = jwtUtils.generateJwtToken(customAuth);

        // Truyền token + fullName + avatarUrl về Frontend (Lấy từ DB để giữ ảnh đã upload)
        String encodedName = java.net.URLEncoder.encode(user.getFullName() != null ? user.getFullName() : "", java.nio.charset.StandardCharsets.UTF_8);
        String encodedAvatar = java.net.URLEncoder.encode(user.getAvatarUrl() != null ? user.getAvatarUrl() : "", java.nio.charset.StandardCharsets.UTF_8);
        String frontendUrl = "http://localhost:5173/login?token=" + jwt
                + "&name=" + encodedName
                + "&avatarUrl=" + encodedAvatar;
        getRedirectStrategy().sendRedirect(request, response, frontendUrl);
    }
}
