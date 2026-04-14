package ru.toporkov.NauJava.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.toporkov.NauJava.entity.ReportStatus;
import ru.toporkov.NauJava.service.ReportService;

import java.util.Map;

@RestController
@RequestMapping("/custom/reports")
public class ReportRestController {

    private final ReportService reportService;

    public ReportRestController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/start")
    public Map<String, Long> createAndStartReport() {
        Long reportId = reportService.createReport();
        reportService.generateReportAsync(reportId);
        return Map.of("reportId", reportId);
    }

    @GetMapping(value = "/{id}", produces = MediaType.TEXT_HTML_VALUE)
    public String getReportContent(@PathVariable("id") Long reportId) {
        String status = reportService.getReportStatusValue(reportId);

        if (ReportStatus.CREATED.getValue().equals(status)) {
            return "<html><body><h3>Отчет еще формируется. Статус: создан</h3></body></html>";
        }

        if (ReportStatus.ERROR.getValue().equals(status)) {
            String errorContent = reportService.getReportContent(reportId);
            return "<html><body><h3>Формирование завершилось с ошибкой. Статус: ошибка</h3><p>"
                    + errorContent + "</p></body></html>";
        }

        return reportService.getReportContent(reportId);
    }
}
