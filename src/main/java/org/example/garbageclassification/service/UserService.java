package org.example.garbageclassification.service;

import org.example.garbageclassification.entity.User;
import org.example.garbageclassification.entity.UserScore;
import org.example.garbageclassification.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

/**
 * 用户服务类
 * 负责用户注册、登录等功能
 */
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserScoreService userScoreService;

    /**
     * 简单的密码哈希（MD5，实际项目中应使用BCrypt等更安全的方式）
     */
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("密码加密失败", e);
        }
    }

    /**
     * 用户注册
     */
    @Transactional
    public User register(String username, String password, String email, String nickname) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("用户名已存在");
        }

        // 检查邮箱是否已存在（如果提供了邮箱）
        if (email != null && !email.isEmpty() && userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("邮箱已被使用");
        }

        // 设置默认昵称
        String finalNickname = (nickname != null && !nickname.isEmpty()) ? nickname : username;

        // 检查昵称是否已存在
        if (userRepository.existsByNickname(finalNickname)) {
            throw new IllegalArgumentException("昵称已存在，请更换昵称");
        }

        // 创建新用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(hashPassword(password)); // 密码加密
        user.setEmail(email);
        user.setNickname(finalNickname);

        User savedUser = userRepository.save(user);

        // 自动创建用户积分记录
        userScoreService.getOrCreateUserScore(savedUser.getUserId(), savedUser.getNickname());

        return savedUser;
    }

    /**
     * 用户登录
     */
    public User login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        User user = userOpt.get();
        String hashedPassword = hashPassword(password);

        if (!user.getPassword().equals(hashedPassword)) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        return user;
    }

    /**
     * 根据用户ID查找用户
     */
    public Optional<User> findById(Integer userId) {
        return userRepository.findById(userId);
    }

    /**
     * 根据用户名查找用户
     */
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * 更新用户信息
     */
    @Transactional
    public User updateUser(Integer userId, String nickname, String email) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("用户不存在");
        }

        User user = userOpt.get();
        if (nickname != null && !nickname.isEmpty()) {
            // 检查昵称是否被其他用户占用
            Optional<User> nicknameUser = userRepository.findByNickname(nickname);
            if (nicknameUser.isPresent() && !nicknameUser.get().getUserId().equals(userId)) {
                throw new IllegalArgumentException("昵称已存在，请更换昵称");
            }
            user.setNickname(nickname);
            // 同时更新用户积分记录中的玩家名称
            UserScore userScore = userScoreService.getUserScore(userId);
            userScore.setPlayerName(nickname);
            userScoreService.getOrCreateUserScore(userId, nickname); // 确保保存更新
        }
        if (email != null && !email.isEmpty()) {
            // 检查邮箱是否已被其他用户使用
            Optional<User> emailUser = userRepository.findByEmail(email);
            if (emailUser.isPresent() && !emailUser.get().getUserId().equals(userId)) {
                throw new IllegalArgumentException("邮箱已被使用");
            }
            user.setEmail(email);
        }

        return userRepository.save(user);
    }

    /**
     * 修改密码
     */
    @Transactional
    public boolean changePassword(Integer userId, String oldPassword, String newPassword) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("用户不存在");
        }

        User user = userOpt.get();
        String hashedOldPassword = hashPassword(oldPassword);

        if (!user.getPassword().equals(hashedOldPassword)) {
            throw new IllegalArgumentException("原密码错误");
        }

        user.setPassword(hashPassword(newPassword));
        userRepository.save(user);
        return true;
    }
}
