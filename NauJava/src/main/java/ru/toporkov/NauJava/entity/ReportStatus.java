package ru.toporkov.NauJava.entity;

public enum ReportStatus {
    CREATED("создан"),
    COMPLETED("завершен"),
    ERROR("ошибка");

    private final String value;

    ReportStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
