package ru.toporkov.NauJava.service;

import ru.toporkov.NauJava.entity.Note;

public interface NoteService {
    void createNote(Long id, String title, String content, String tag);
    Note findById(Long id);
    void deleteById(Long id);
    void updateTag(Long id, String newTag);
    void printAllNotesByTag(String tag);
}