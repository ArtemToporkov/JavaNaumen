package ru.toporkov.NauJava.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.toporkov.NauJava.entity.Note;

import java.util.List;

@Component
public class NoteRepository implements CrudRepository<Note, Long> {

    private final List<Note> noteContainer;

    @Autowired
    public NoteRepository(List<Note> noteContainer) {
        this.noteContainer = noteContainer;
    }

    @Override
    public void create(Note entity) {
        noteContainer.add(entity);
    }

    @Override
    public Note read(Long id) {
        for (Note note : noteContainer) {
            if (note.getId().equals(id)) {
                return note;
            }
        }
        return null;
    }

    @Override
    public void update(Note entity) {
        Note existingNote = read(entity.getId());
        if (existingNote != null) {
            existingNote.setTitle(entity.getTitle());
            existingNote.setContent(entity.getContent());
            existingNote.setTag(entity.getTag());
        }
    }

    @Override
    public void delete(Long id) {
        Note existingNote = read(id);
        if (existingNote != null) {
            noteContainer.remove(existingNote);
        }
    }
}