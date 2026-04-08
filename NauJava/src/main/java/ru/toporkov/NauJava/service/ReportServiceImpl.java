package ru.toporkov.NauJava.service;

import org.springframework.stereotype.Service;
import ru.toporkov.NauJava.entity.Note;
import ru.toporkov.NauJava.entity.Report;
import ru.toporkov.NauJava.entity.ReportStatus;
import ru.toporkov.NauJava.exception.ResourceNotFoundException;
import ru.toporkov.NauJava.repository.NoteRepository;
import ru.toporkov.NauJava.repository.ReportRepository;
import ru.toporkov.NauJava.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class ReportServiceImpl implements ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final NoteRepository noteRepository;

    public ReportServiceImpl(ReportRepository reportRepository,
                             UserRepository userRepository,
                             NoteRepository noteRepository) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.noteRepository = noteRepository;
    }

    @Override
    public Long createReport() {
        Report report = new Report();
        report.setStatus(ReportStatus.CREATED);
        report.setContent("Отчет создан и ожидает формирования");
        return reportRepository.save(report).getId();
    }

    @Override
    public CompletableFuture<Void> generateReportAsync(Long reportId) {
        return CompletableFuture.runAsync(() -> generateReport(reportId))
                .exceptionally(ex -> {
                    markReportAsError(reportId, ex);
                    return null;
                });
    }

    @Override
    public String getReportContent(Long reportId) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found by id: " + reportId));
        return report.getContent();
    }

    @Override
    public String getReportStatusValue(Long reportId) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found by id: " + reportId));
        return report.getStatus().getValue();
    }

    private void generateReport(Long reportId) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found by id: " + reportId));

        long totalStartTime = System.currentTimeMillis();

        ReportComputationState state = new ReportComputationState();

        Thread usersThread = new Thread(() -> {
            long startTime = System.currentTimeMillis();
            try {
                state.usersCount = userRepository.count();
            } catch (Throwable t) {
                state.setErrorIfAbsent(t);
            } finally {
                state.usersElapsed = System.currentTimeMillis() - startTime;
            }
        }, "report-users-counter");

        Thread notesThread = new Thread(() -> {
            long startTime = System.currentTimeMillis();
            try {
                noteRepository.findAll().forEach(state.notes::add);
            } catch (Throwable t) {
                state.setErrorIfAbsent(t);
            } finally {
                state.notesElapsed = System.currentTimeMillis() - startTime;
            }
        }, "report-notes-loader");

        usersThread.start();
        notesThread.start();

        try {
            usersThread.join();
            notesThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Report generation was interrupted", e);
        }

        if (state.error != null) {
            throw new IllegalStateException("Unable to calculate report", state.error);
        }

        long totalElapsed = System.currentTimeMillis() - totalStartTime;

        String html = buildHtmlReport(state.usersCount, state.notes, state.usersElapsed, state.notesElapsed, totalElapsed);
        report.setContent(html);
        report.setStatus(ReportStatus.COMPLETED);
        reportRepository.save(report);
    }

    private static class ReportComputationState {
        private long usersCount;
        private long usersElapsed;
        private long notesElapsed;
        private final List<Note> notes = new ArrayList<>();
        private Throwable error;

        private synchronized void setErrorIfAbsent(Throwable throwable) {
            if (error == null) {
                error = throwable;
            }
        }
    }

    private void markReportAsError(Long reportId, Throwable ex) {
        reportRepository.findById(reportId).ifPresent(report -> {
            report.setStatus(ReportStatus.ERROR);
            report.setContent("Ошибка формирования отчета: " + ex.getMessage());
            reportRepository.save(report);
        });
    }

    private String buildHtmlReport(long usersCount,
                                   List<Note> notes,
                                   long usersElapsed,
                                   long notesElapsed,
                                   long totalElapsed) {
        StringBuilder html = new StringBuilder();

        html.append("<!DOCTYPE html>")
                .append("<html lang=\"ru\">")
                .append("<head>")
                .append("<meta charset=\"UTF-8\">")
                .append("<title>Отчет по приложению</title>")
                .append("</head>")
                .append("<body>")
                .append("<h1>Статистический отчет приложения</h1>")
                .append("<table class=\"meta\">")
                .append("<tr><td>Количество пользователей</td><td>").append(usersCount).append("</td></tr>")
                .append("<tr><td>Время вычисления количества пользователей, мс</td><td>").append(usersElapsed).append("</td></tr>")
                .append("<tr><td>Время получения списка заметок, мс</td><td>").append(notesElapsed).append("</td></tr>")
                .append("<tr><td>Общее время формирования отчета, мс</td><td>").append(totalElapsed).append("</td></tr>")
                .append("</table>")
                .append("<h2>Список заметок</h2>")
                .append("<table>")
                .append("<tr><th>ID</th><th>Заголовок</th><th>Статус</th></tr>");

        if (notes.isEmpty()) {
            html.append("<tr><td colspan=\"3\">Нет данных</td></tr>");
        } else {
            for (Note note : notes) {
                html.append("<tr>")
                        .append("<td>").append(note.getId()).append("</td>")
                        .append("<td>").append(escapeHtml(note.getTitle())).append("</td>")
                        .append("<td>").append(escapeHtml(note.getStatus())).append("</td>")
                        .append("</tr>");
            }
        }

        html.append("</table>")
                .append("</body>")
                .append("</html>");

        return html.toString();
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
