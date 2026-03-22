package ru.toporkov.NauJava.repository;

import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.data.repository.CrudRepository;
import ru.toporkov.NauJava.entity.Attachment;

@RepositoryRestResource(path = "attachments")
public interface AttachmentRepository extends CrudRepository<Attachment, Long> {
}