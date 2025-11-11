package org.example.garbageclassification.controller;

import org.example.garbageclassification.entity.User;
import org.example.garbageclassification.entity.UserScore;
import org.example.garbageclassification.service.UserService;
import org.example.garbageclassification.service.UserScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserScoreService userScoreService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, Object> userData) {
        try {
            String username = (String) userData.get("username");
            String password = (String) userData.get("password");
            String email = (String) userData.get("email");
            String nickname = (String) userData.get("nickname");

            // 验证必填字段
            if (username == null || username.trim().isEmpty()) {
                throw new IllegalArgumentException("用户名不能为空");
            }
            if (password == null || password.trim().isEmpty()) {
                throw new IllegalArgumentException("密码不能为空");
            }
            if (password.length() < 6) {
                throw new IllegalArgumentException("密码长度至少6位");
            }

            User user = userService.register(username, password, email, nickname);

            // 获取用户积分信息
            UserScore userScore = userScoreService.getUserScore(user.getUserId());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "注册成功");
            response.put("user", Map.of(
                    "userId", user.getUserId(),
                    "username", user.getUsername(),
                    "nickname", user.getNickname(),
                    "email", user.getEmail() != null ? user.getEmail() : ""
            ));
            response.put("userScore", Map.of(
                    "totalScore", userScore.getTotalScore(),
                    "currentScore", userScore.getCurrentScore(),
                    "totalGames", userScore.getTotalGames()
            ));

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "注册失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, Object> loginData) {
        try {
            String username = (String) loginData.get("username");
            String password = (String) loginData.get("password");

            if (username == null || username.trim().isEmpty()) {
                throw new IllegalArgumentException("用户名不能为空");
            }
            if (password == null || password.trim().isEmpty()) {
                throw new IllegalArgumentException("密码不能为空");
            }

            User user = userService.login(username, password);

            // 获取用户积分信息
            UserScore userScore = userScoreService.getUserScore(user.getUserId());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "登录成功");
            response.put("user", Map.of(
                    "userId", user.getUserId(),
                    "username", user.getUsername(),
                    "nickname", user.getNickname(),
                    "email", user.getEmail() != null ? user.getEmail() : ""
            ));
            response.put("userScore", Map.of(
                    "totalScore", userScore.getTotalScore(),
                    "currentScore", userScore.getCurrentScore(),
                    "totalGames", userScore.getTotalGames(),
                    "highestScore", userScore.getHighestScore(),
                    "accuracy", String.format("%.2f", userScore.getAccuracy()) + "%"
            ));

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "登录失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserInfo(@PathVariable Integer userId) {
        try {
            Optional<User> userOpt = userService.findById(userId);
            if (userOpt.isEmpty()) {
                throw new IllegalArgumentException("用户不存在");
            }

            User user = userOpt.get();
            UserScore userScore = userScoreService.getUserScore(userId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("user", Map.of(
                    "userId", user.getUserId(),
                    "username", user.getUsername(),
                    "nickname", user.getNickname(),
                    "email", user.getEmail() != null ? user.getEmail() : ""
            ));
            response.put("userScore", Map.of(
                    "totalScore", userScore.getTotalScore(),
                    "currentScore", userScore.getCurrentScore(),
                    "totalGames", userScore.getTotalGames(),
                    "highestScore", userScore.getHighestScore(),
                    "accuracy", String.format("%.2f", userScore.getAccuracy()) + "%"
            ));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取用户信息失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}

