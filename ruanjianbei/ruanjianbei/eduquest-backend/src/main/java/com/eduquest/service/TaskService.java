package com.eduquest.service;

import com.eduquest.dto.TaskDTO;
import com.eduquest.entity.Task;
import com.eduquest.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskService {
    
    @Autowired
    private TaskRepository taskRepository;
    
    public List<TaskDTO> getTasksByWorldId(Long worldId) {
        return taskRepository.findByWorldIdOrderByTaskOrder(worldId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public TaskDTO getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        return convertToDTO(task);
    }
    
    public TaskDTO createTask(TaskDTO taskDTO) {
        Task task = convertToEntity(taskDTO);
        task = taskRepository.save(task);
        return convertToDTO(task);
    }
    
    public TaskDTO updateTask(Long id, TaskDTO taskDTO) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        
        task.setName(taskDTO.getName());
        task.setDescription(taskDTO.getDescription());
        task.setTaskType(taskDTO.getTaskType());
        task.setDifficulty(taskDTO.getDifficulty());
        
        task = taskRepository.save(task);
        return convertToDTO(task);
    }
    
    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }
    
    private TaskDTO convertToDTO(Task task) {
        TaskDTO dto = new TaskDTO();
        dto.setId(task.getId());
        dto.setWorldId(task.getWorldId());
        dto.setName(task.getName());
        dto.setDescription(task.getDescription());
        dto.setTaskType(task.getTaskType());
        dto.setTaskOrder(task.getTaskOrder());
        dto.setRequiredLevel(task.getRequiredLevel());
        dto.setIsCompleted(task.getIsCompleted());
        dto.setIsUnlocked(task.getIsUnlocked());
        dto.setDifficulty(task.getDifficulty());
        dto.setRewardExperience(task.getRewardExperience());
        dto.setRewardGold(task.getRewardGold());
        dto.setEstimatedTime(task.getEstimatedTime());
        dto.setContentUrl(task.getContentUrl());
        dto.setPassingScore(task.getPassingScore());
        return dto;
    }
    
    private Task convertToEntity(TaskDTO dto) {
        Task task = new Task();
        task.setWorldId(dto.getWorldId());
        task.setName(dto.getName());
        task.setDescription(dto.getDescription());
        task.setTaskType(dto.getTaskType());
        task.setTaskOrder(dto.getTaskOrder());
        task.setRequiredLevel(dto.getRequiredLevel());
        task.setIsCompleted(dto.getIsCompleted());
        task.setIsUnlocked(dto.getIsUnlocked());
        task.setDifficulty(dto.getDifficulty());
        task.setRewardExperience(dto.getRewardExperience());
        task.setRewardGold(dto.getRewardGold());
        task.setEstimatedTime(dto.getEstimatedTime());
        task.setContentUrl(dto.getContentUrl());
        task.setPassingScore(dto.getPassingScore());
        return task;
    }
}
