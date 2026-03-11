package ru.toporkov.NauJava.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.toporkov.NauJava.entity.Note;
import ru.toporkov.NauJava.repository.NoteRepository;

import java.util.List;

@Service
public class NoteServiceImpl implements NoteService {

    private final NoteRepository noteRepository;
    private final List<Note> noteContainer;

    @Autowired
    public NoteServiceImpl(NoteRepository noteRepository, List<Note> noteContainer) {
        this.noteRepository = noteRepository;
        this.noteContainer = noteContainer;
    }

    @Override
    public void createNote(Long id, String title, String content, String tag) {
        Note note = new Note();
        note.setId(id);
        note.setTitle(title);
        note.setContent(content);
        note.setTag(tag);
        noteRepository.create(note);
    }

    @Override
    public Note findById(Long id) {
        return noteRepository.read(id);
    }

    @Override
    public void deleteById(Long id) {
        noteRepository.delete(id);
    }

    @Override
    public void updateTag(Long id, String newTag) {
        Note note = noteRepository.read(id);
        if (note != null) {
            note.setTag(newTag);
            noteRepository.update(note);
        }
    }

    @Override
    public void printAllNotesByTag(String tag) {
        for (Note note : noteContainer) {
            if (tag.equals(note.getTag())) {
                System.out.println(note);
            }
        }
    }
}