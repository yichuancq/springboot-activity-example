package com.example.camunda.service;

import org.camunda.bpm.engine.*;
import org.camunda.bpm.engine.history.HistoricProcessInstance;
import org.camunda.bpm.engine.repository.ProcessDefinition;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.camunda.bpm.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProcessService {

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private HistoryService historyService;

    @Transactional
    public String startLeaveRequest(String employeeName, Long days, String reason) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("employeeName", employeeName);
        variables.put("days", days);
        variables.put("reason", reason);

        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey("leaveRequest", variables);
        return processInstance.getId();
    }

    @Transactional
    public void completeManagerTask(String taskId, Boolean approved) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("approved", approved);
        taskService.complete(taskId, variables);
    }

    public List<Map<String, Object>> getTasksByAssignee(String assignee) {
        List<Task> tasks = taskService.createTaskQuery()
                .taskAssignee(assignee)
                .list();

        return tasks.stream()
                .map(task -> {
                    Map<String, Object> taskMap = new HashMap<>();
                    taskMap.put("id", task.getId());
                    taskMap.put("name", task.getName());
                    taskMap.put("assignee", task.getAssignee());
                    taskMap.put("processInstanceId", task.getProcessInstanceId());
                    taskMap.put("createTime", task.getCreateTime());

                    Map<String, Object> variables = taskService.getVariables(task.getId());
                    taskMap.put("variables", variables);
                    return taskMap;
                })
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getAllProcessInstances() {
        List<ProcessInstance> instances = runtimeService.createProcessInstanceQuery()
                .list();

        return instances.stream()
                .map(instance -> {
                    Map<String, Object> instanceMap = new HashMap<>();
                    instanceMap.put("id", instance.getId());
                    instanceMap.put("processDefinitionId", instance.getProcessDefinitionId());
                    instanceMap.put("businessKey", instance.getBusinessKey());
                    instanceMap.put("variables", runtimeService.getVariables(instance.getId()));
                    return instanceMap;
                })
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getProcessDefinitions() {
        List<ProcessDefinition> definitions = repositoryService.createProcessDefinitionQuery()
                .list();

        return definitions.stream()
                .map(definition -> {
                    Map<String, Object> definitionMap = new HashMap<>();
                    definitionMap.put("id", definition.getId());
                    definitionMap.put("name", definition.getName());
                    definitionMap.put("key", definition.getKey());
                    definitionMap.put("version", definition.getVersion());
                    definitionMap.put("resourceName", definition.getResourceName());
                    return definitionMap;
                })
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getHistoricProcessInstances() {
        List<HistoricProcessInstance> instances = historyService.createHistoricProcessInstanceQuery()
                .list();

        return instances.stream()
                .map(instance -> {
                    Map<String, Object> instanceMap = new HashMap<>();
                    instanceMap.put("id", instance.getId());
                    instanceMap.put("processDefinitionId", instance.getProcessDefinitionId());
                    instanceMap.put("startTime", instance.getStartTime());
                    instanceMap.put("endTime", instance.getEndTime());
                    instanceMap.put("durationInMillis", instance.getDurationInMillis());
                    return instanceMap;
                })
                .collect(Collectors.toList());
    }

    public String getProcessXml(String processDefinitionId) {
        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                .processDefinitionId(processDefinitionId)
                .singleResult();
        
        if (processDefinition == null) {
            throw new RuntimeException("流程定义不存在: " + processDefinitionId);
        }
        
        String resourceName = processDefinition.getResourceName();
        String bpmnFileName = resourceName;
        if (bpmnFileName.contains("\\")) {
            bpmnFileName = bpmnFileName.substring(bpmnFileName.lastIndexOf("\\") + 1);
        } else if (bpmnFileName.contains("/")) {
            bpmnFileName = bpmnFileName.substring(bpmnFileName.lastIndexOf("/") + 1);
        }
        
        String classpathResource = "processes/" + bpmnFileName;
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(classpathResource)) {
            if (inputStream != null) {
                byte[] bytes = IOUtils.toByteArray(inputStream);
                return new String(bytes, "UTF-8");
            }
        } catch (IOException e) {
            // 忽略，继续尝试其他方式
        }
        
        String deploymentId = processDefinition.getDeploymentId();
        String[] possibleResourceNames = {
            resourceName,
            bpmnFileName,
            "processes/" + bpmnFileName,
            "process-definitions/" + bpmnFileName
        };
        
        for (String name : possibleResourceNames) {
            try (InputStream inputStream = repositoryService.getResourceAsStream(deploymentId, name)) {
                if (inputStream != null) {
                    byte[] bytes = IOUtils.toByteArray(inputStream);
                    return new String(bytes, "UTF-8");
                }
            } catch (IOException e) {
                continue;
            }
        }
        
        throw new RuntimeException("无法找到流程定义资源: " + resourceName);
    }
}