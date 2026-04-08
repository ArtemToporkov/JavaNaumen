package ru.toporkov.NauJava.service;

import java.util.concurrent.CompletableFuture;

public interface ReportService {

    Long createReport();

    CompletableFuture<Void> generateReportAsync(Long reportId);

    String getReportContent(Long reportId);

    String getReportStatusValue(Long reportId);
}
