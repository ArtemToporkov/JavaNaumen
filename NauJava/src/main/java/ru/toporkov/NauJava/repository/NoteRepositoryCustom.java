package ru.toporkov.NauJava.repository;

import ru.toporkov.NauJava.entity.Note;
import java.util.List;

public interface NoteRepositoryCustom {
    List<Note> findByTitleAndContentCriteria(String title, String contentPart);
    List<Note> findByCategoryNameCriteria(String categoryName);
}