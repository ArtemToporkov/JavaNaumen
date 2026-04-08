package ru.toporkov.NauJava.repository;

import org.springframework.data.repository.CrudRepository;
import ru.toporkov.NauJava.entity.Report;

public interface ReportRepository extends CrudRepository<Report, Long> {
}
