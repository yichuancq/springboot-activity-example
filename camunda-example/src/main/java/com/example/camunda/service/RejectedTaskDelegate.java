package com.example.camunda.service;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RejectedTaskDelegate implements JavaDelegate {

    private static final Logger logger = LoggerFactory.getLogger(RejectedTaskDelegate.class);

    @Override
    public void execute(DelegateExecution execution) {
        String employeeName = (String) execution.getVariable("employeeName");
        Long days = (Long) execution.getVariable("days");

        logger.info("========== Leave Request Rejected ==========");
        logger.info("Employee: {}'s leave request for {} days has been rejected", employeeName, days);
        logger.info("Process Instance ID: {}", execution.getProcessInstanceId());
        logger.info("==============================================");
    }
}