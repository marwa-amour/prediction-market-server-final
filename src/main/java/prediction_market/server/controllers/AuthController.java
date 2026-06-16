package prediction_market.server.controllers;

import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import prediction_market.server.entities.UserEntity;
import prediction_market.server.responses.BasicResponse;
import prediction_market.server.responses.UserResponse;
import prediction_market.server.service.Persist;

import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@RestController
public class AuthController extends BasicController {
    private final Persist persist;
    private final Environment env;

    public AuthController(Persist persist, Environment env) {
        this.persist = persist;
        this.env = env;
    }

    public static String generateMD5(String source) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(source.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not found", e);
        }
    }

    @RequestMapping("/register")
    public UserResponse register(String username, String email, String password) {
        if (username == null || username.trim().isEmpty()) {
            return new UserResponse(false, 400, "Missing username", null);
        }
        if (email == null || !email.contains("@")) {
            return new UserResponse(false, 400, "Invalid email", null);
        }
        if (password == null || password.length() < 4) {
            return new UserResponse(false, 400, "Password is too short", null);
        }
        if (persist.getUserByUsername(username) != null) {
            return new UserResponse(false, 409, "Username already exists", null);
        }

        UserEntity userEntity = new UserEntity(username, email, generateMD5(username + password));
        persist.save(userEntity);
        return new UserResponse(true, null, "User registered", userEntity);
    }

    @RequestMapping("/Login")
    public UserResponse login(String username, String password, HttpServletResponse response) {
        UserEntity userEntity = persist.getUserByUsername(username);
        if (userEntity == null) {
            return new UserResponse(false, 404, "User not found", null);
        }

        String hashedPassword = generateMD5(username + password);
        if (!hashedPassword.equals(userEntity.getPassword())) {
            return new UserResponse(false, 403, "Wrong password", null);
        }

        String token = generateMD5(username + System.currentTimeMillis());
        userEntity.setToken(token);
        persist.save(userEntity);

        response.addHeader("Set-Cookie", buildTokenCookie(token, 86400));
        return new UserResponse(true, null, "Login success", userEntity);
    }

    @RequestMapping("/me")
    public UserResponse me(@CookieValue(value = "token", required = false) String token) {
        if (token == null || token.isEmpty()) {
            return new UserResponse(false, 401, "Not signed in", null);
        }
        UserEntity userEntity = persist.getUserByToken(token);
        return new UserResponse(userEntity != null, userEntity == null ? 401 : null, null, userEntity);
    }

    @RequestMapping("/Logout")
    public BasicResponse logout(HttpServletResponse response) {
        response.addHeader("Set-Cookie", buildTokenCookie("", 0));
        return new BasicResponse(true, null, "Logged out");
    }

    private String buildTokenCookie(String token, int maxAgeSeconds) {
        String sameSite = env.getProperty("COOKIE_SAME_SITE", "Lax");
        boolean secure = env.getProperty("COOKIE_SECURE", Boolean.class, false);
        String cookie = "token=" + token + "; Path=/; Max-Age=" + maxAgeSeconds + "; HttpOnly; SameSite=" + sameSite;
        if (secure) {
            cookie += "; Secure";
        }
        return cookie;
    }
}
