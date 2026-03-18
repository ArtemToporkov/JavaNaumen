package ru.toporkov.NauJava.repository;

import org.springframework.data.repository.CrudRepository;
import ru.toporkov.NauJava.entity.Attachment;

public interface AttachmentRepository extends CrudRepository<Attachment, Long> {
}