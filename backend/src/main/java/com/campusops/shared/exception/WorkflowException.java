package com.campusops.shared.exception;

public class WorkflowException extends BusinessException {

    public WorkflowException(String message) {
        super(ErrorCode.WORKFLOW_TRANSITION_DENIED, message);
    }
}
