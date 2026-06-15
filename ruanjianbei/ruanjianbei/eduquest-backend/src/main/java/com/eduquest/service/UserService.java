package com.eduquest.service;

import com.eduquest.dto.*;
import com.eduquest.entity.User;
import com.eduquest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtService jwtService;
    
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        user.setLevel(1);
        user.setExperiencePoints(0);
        user.setHealthPoints(100);
        user.setManaPoints(100);
        user.setGold(100); // Starting gold
        
        user = userRepository.save(user);
        
        UserDTO userDTO = convertToDTO(user);
        String token = jwtService.generateToken(user);
        
        return new AuthResponse(token, userDTO);
    }
    
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Invalid username or password"));
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid username or password");
        }
        
        UserDTO userDTO = convertToDTO(user);
        String token = jwtService.generateToken(user);
        
        return new AuthResponse(token, userDTO);
    }
    
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return convertToDTO(user);
    }
    
    public UserDTO updateUser(Long id, UserDTO userDTO) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (userDTO.getNickname() != null) {
            user.setNickname(userDTO.getNickname());
        }
        if (userDTO.getAvatarUrl() != null) {
            user.setAvatarUrl(userDTO.getAvatarUrl());
        }
        if (userDTO.getSelectedCharacter() != null) {
            user.setSelectedCharacter(userDTO.getSelectedCharacter());
        }
        
        user = userRepository.save(user);
        return convertToDTO(user);
    }
    
    public UserDTO updateUserProgress(Long userId, Integer experienceGained, Integer goldGained) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setExperiencePoints(user.getExperiencePoints() + experienceGained);
        user.setGold(user.getGold() + goldGained);
        
        // Level up logic
        int expForNextLevel = user.getLevel() * 100;
        while (user.getExperiencePoints() >= expForNextLevel) {
            user.setExperiencePoints(user.getExperiencePoints() - expForNextLevel);
            user.setLevel(user.getLevel() + 1);
            user.setHealthPoints(user.getHealthPoints() + 10);
            user.setManaPoints(user.getManaPoints() + 5);
        }
        
        user = userRepository.save(user);
        return convertToDTO(user);
    }
    
    private UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setNickname(user.getNickname());
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setExperiencePoints(user.getExperiencePoints());
        dto.setLevel(user.getLevel());
        dto.setHealthPoints(user.getHealthPoints());
        dto.setManaPoints(user.getManaPoints());
        dto.setGold(user.getGold());
        dto.setCurrentWorldId(user.getCurrentWorldId());
        dto.setCurrentTaskId(user.getCurrentTaskId());
        dto.setSelectedCharacter(user.getSelectedCharacter());
        return dto;
    }
}
