package com.qorix.taskmanager.domain;

import java.util.Calendar;

public final class TaskValidator {

    public static final class Result {
        private final boolean valid;
        private final String titleError;
        private final String serviceError;
        private final String employeeError;
        private final String clientError;
        private final String deadlineError;

        private Result(boolean valid, String titleError, String serviceError,
                       String employeeError, String clientError, String deadlineError) {
            this.valid = valid;
            this.titleError = titleError;
            this.serviceError = serviceError;
            this.employeeError = employeeError;
            this.clientError = clientError;
            this.deadlineError = deadlineError;
        }

        public static Result valid() {
            return new Result(true, null, null, null, null, null);
        }

        public static Result invalid(String titleError, String serviceError,
                                     String employeeError, String clientError,
                                     String deadlineError) {
            return new Result(false, titleError, serviceError, employeeError,
                    clientError, deadlineError);
        }

        public boolean isValid() {
            return valid;
        }

        public String getTitleError() {
            return titleError;
        }

        public String getServiceError() {
            return serviceError;
        }

        public String getEmployeeError() {
            return employeeError;
        }

        public String getClientError() {
            return clientError;
        }

        public String getDeadlineError() {
            return deadlineError;
        }
    }

    private TaskValidator() {
    }

    public static Result validate(String title, String service, int employeePosition,
                                  int clientPosition, int employeeCount, int clientCount,
                                  Calendar selectedDate) {
        String titleError = null;
        String serviceError = null;
        String employeeError = null;
        String clientError = null;
        String deadlineError = null;

        if (title == null || title.trim().isEmpty()) {
            titleError = "Введите название задачи";
        }
        if (service == null || service.isEmpty()) {
            serviceError = "Выберите услугу";
        }
        if (employeeCount == 0 || employeePosition < 0) {
            employeeError = "Выберите исполнителя";
        }
        if (clientCount == 0 || clientPosition < 0) {
            clientError = "Выберите клиента";
        }
        if (selectedDate == null
                || !TaskStatusResolver.isDeadlineValid(
                selectedDate.getTimeInMillis(), System.currentTimeMillis())) {
            deadlineError = "Выберите корректную дату";
        }

        if (titleError == null && serviceError == null && employeeError == null
                && clientError == null && deadlineError == null) {
            return Result.valid();
        }
        return Result.invalid(titleError, serviceError, employeeError, clientError, deadlineError);
    }
}
