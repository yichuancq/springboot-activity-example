package com.example.camunda;

import com.example.camunda.service.ProcessService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.TaskService;
import org.camunda.bpm.engine.task.Task;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = CamundaApplication.class)
@AutoConfigureMockMvc
public class CamundaProcessTest {

    @Autowired
    private ProcessService processService;

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testLeaveRequestProcess() {
        System.out.println("=== 测试请假流程 ===");

        // 1. 启动流程
        String processInstanceId = processService.startLeaveRequest("张三", 3L, "年假");
        System.out.println("流程已启动，Process Instance ID: " + processInstanceId);
        assertNotNull(processInstanceId, "流程实例ID不应为空");

        // 2. 验证流程实例存在
        assertNotNull(runtimeService.createProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult(), "流程实例应存在");

        // 3. 查询待办任务（经理审批）- 使用候选组查询
        List<Task> tasks = taskService.createTaskQuery()
                .taskCandidateGroup("manager")
                .processInstanceId(processInstanceId)
                .list();
        
        System.out.println("待办任务数量: " + tasks.size());
        assertEquals(1, tasks.size(), "应有一个待办任务");

        Task managerTask = tasks.get(0);
        System.out.println("待办任务ID: " + managerTask.getId());
        System.out.println("待办任务名称: " + managerTask.getName());

        // 4. 获取任务变量
        Map<String, Object> variables = taskService.getVariables(managerTask.getId());
        System.out.println("任务变量: " + variables);
        assertEquals("张三", variables.get("employeeName"), "员工姓名应为张三");
        assertEquals(3L, variables.get("days"), "请假天数应为3");
        assertEquals("年假", variables.get("reason"), "请假原因应为年假");

        // 5. 完成经理审批（批准）
        processService.completeManagerTask(managerTask.getId(), true);
        System.out.println("经理已批准请假申请");

        // 6. 验证流程已结束
        assertNull(runtimeService.createProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult(), "流程实例应已结束");

        System.out.println("=== 测试完成 ===");
    }

    @Test
    public void testLeaveRequestRejected() {
        System.out.println("=== 测试请假流程（拒绝）===");

        // 启动流程
        String processInstanceId = processService.startLeaveRequest("李四", 5L, "事假");
        System.out.println("流程已启动，Process Instance ID: " + processInstanceId);

        // 查询待办任务
        Task managerTask = taskService.createTaskQuery()
                .taskCandidateGroup("manager")
                .processInstanceId(processInstanceId)
                .singleResult();

        // 完成经理审批（拒绝）
        processService.completeManagerTask(managerTask.getId(), false);
        System.out.println("经理已拒绝请假申请");

        // 验证流程已结束
        assertNull(runtimeService.createProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult(), "流程实例应已结束");

        System.out.println("=== 测试完成 ===");
    }

    @Test
    public void testGetProcessDefinitions() {
        System.out.println("=== 测试获取流程定义 ===");
        List<Map<String, Object>> definitions = processService.getProcessDefinitions();
        System.out.println("流程定义数量: " + definitions.size());
        assertTrue(definitions.size() > 0, "应有流程定义");
        for (Map<String, Object> def : definitions) {
            System.out.println("流程定义: " + def);
        }
        
        System.out.println("=== 测试完成 ===");
    }

    @Test
    public void testStartProcessViaApi() throws Exception {
        System.out.println("=== 测试通过API启动流程（模拟 curl 请求）===");
        
        // 模拟 curl -X POST http://localhost:8082/api/process/start -H "Content-Type: application/json" -d "{\"employeeName\":\"张三\",\"days\":3,\"reason\":\"年假\"}"
        String requestBody = "{\"employeeName\":\"张三\",\"days\":3,\"reason\":\"年假\"}";
        
        MvcResult result = mockMvc.perform(post("/api/process/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("API 响应: " + response);
        
        // 解析响应
        Map<String, Object> responseMap = objectMapper.readValue(response, Map.class);
        String processInstanceId = (String) responseMap.get("processInstanceId");
        System.out.println("流程实例ID: " + processInstanceId);
        
        assertNotNull(processInstanceId, "流程实例ID不应为空");
        
        // 验证流程实例存在
        assertNotNull(runtimeService.createProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult(), "流程实例应存在");
        
        // 查询待办任务
        List<Task> tasks = taskService.createTaskQuery()
                .taskCandidateGroup("manager")
                .processInstanceId(processInstanceId)
                .list();
        
        System.out.println("待办任务数量: " + tasks.size());
        assertEquals(1, tasks.size(), "应有一个待办任务");
        
        System.out.println("=== 测试完成 ===");
    }
}