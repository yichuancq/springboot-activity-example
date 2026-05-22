package com.example.flowable.controller;

import com.example.flowable.service.ProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/process")
public class ProcessController {

    @Autowired
    private ProcessService processService;

    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> startProcess(@RequestBody Map<String, Object> request) {
        String employeeName = (String) request.get("employeeName");
        Long days = ((Number) request.get("days")).longValue();
        String reason = (String) request.get("reason");

        String processInstanceId = processService.startLeaveRequest(employeeName, days, reason);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("processInstanceId", processInstanceId);
        response.put("message", "流程已启动");

        return ResponseEntity.ok(response);
    }

    @PostMapping("/complete/{taskId}")
    public ResponseEntity<Map<String, Object>> completeTask(@PathVariable String taskId,
                                                            @RequestBody Map<String, Object> request) {
        Boolean approved = (Boolean) request.get("approved");

        processService.completeManagerTask(taskId, approved);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "任务已完成");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/tasks/{assignee}")
    public ResponseEntity<List<Map<String, Object>>> getTasks(@PathVariable String assignee) {
        List<Map<String, Object>> tasks = processService.getTasksByAssignee(assignee);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/processes")
    public ResponseEntity<List<Map<String, Object>>> getProcessInstances() {
        List<Map<String, Object>> processes = processService.getAllProcessInstances();
        return ResponseEntity.ok(processes);
    }

    @GetMapping("/definitions")
    public ResponseEntity<List<Map<String, Object>>> getProcessDefinitions() {
        List<Map<String, Object>> definitions = processService.getProcessDefinitions();
        return ResponseEntity.ok(definitions);
    }
}