package com.example.flowable.listener;

import org.flowable.task.service.delegate.DelegateTask;
import org.flowable.task.service.delegate.TaskListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ManagerApprovalListener implements TaskListener {

    private static final Logger logger = LoggerFactory.getLogger(ManagerApprovalListener.class);

    @Override
    public void notify(DelegateTask delegateTask) {
        String employeeName = (String) delegateTask.getVariable("employeeName");
        Long days = (Long) delegateTask.getVariable("days");
        String reason = (String) delegateTask.getVariable("reason");

        logger.info("========== Manager Approval Task Created ==========");
        logger.info("Employee: {}", employeeName);
        logger.info("Days: {}", days);
        logger.info("Reason: {}", reason);
        logger.info("Task ID: {}", delegateTask.getId());
        logger.info("Process Instance ID: {}", delegateTask.getProcessInstanceId());
        logger.info("====================================================");
    }
}