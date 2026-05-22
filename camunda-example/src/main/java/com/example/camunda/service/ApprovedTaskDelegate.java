package com.example.camunda.service;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ApprovedTaskDelegate implements JavaDelegate {

    private static final Logger logger = LoggerFactory.getLogger(ApprovedTaskDelegate.class);

    @Override
    public void execute(DelegateExecution execution) {
        String employeeName = (String) execution.getVariable("employeeName");
        Long days = (Long) execution.getVariable("days");

        logger.info("========== Leave Request Approved ==========");
        logger.info("Employee: {} has been approved for {} days of leave", employeeName, days);
        logger.info("Process Instance ID: {}", execution.getProcessInstanceId());
        logger.info("=============================================");
    }
}