package ru.toporkov.NauJava.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.toporkov.NauJava.entity.Category;
import ru.toporkov.NauJava.entity.Note;
import ru.toporkov.NauJava.repository.CategoryRepository;
import ru.toporkov.NauJava.repository.NoteRepository;
import java.util.List;
import java.util.Optional;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final NoteRepository noteRepository;

    @Autowired
    public CategoryServiceImpl(CategoryRepository categoryRepository, NoteRepository noteRepository) {
        this.categoryRepository = categoryRepository;
        this.noteRepository = noteRepository;
    }

    @Override
    @Transactional
    public void deleteCategoryAndNotes(String categoryName) {
        Optional<Category> categoryOptional = categoryRepository.findByName(categoryName);
        if (categoryOptional.isEmpty()) {
            return;
        }

        Category category = categoryOptional.get();
        List<Note> notes = noteRepository.findByCategoryName(categoryName);
        noteRepository.deleteAll(notes);
        categoryRepository.delete(category);
    }
}