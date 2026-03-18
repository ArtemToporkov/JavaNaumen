package ru.toporkov.NauJava.repository;

import org.springframework.data.repository.CrudRepository;
import ru.toporkov.NauJava.entity.Tag;

public interface TagRepository extends CrudRepository<Tag, Long> {
}