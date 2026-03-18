package ru.toporkov.NauJava.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import ru.toporkov.NauJava.entity.Category;
import ru.toporkov.NauJava.entity.Note;
import ru.toporkov.NauJava.repository.CategoryRepository;
import ru.toporkov.NauJava.repository.NoteRepository;
import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final NoteRepository noteRepository;
    private final PlatformTransactionManager transactionManager;

    @Autowired
    public CategoryServiceImpl(CategoryRepository categoryRepository, NoteRepository noteRepository, PlatformTransactionManager transactionManager) {
        this.categoryRepository = categoryRepository;
        this.noteRepository = noteRepository;
        this.transactionManager = transactionManager;
    }

    @Override
    public void deleteCategoryAndNotes(String categoryName) {
        TransactionStatus status = transactionManager.getTransaction(new DefaultTransactionDefinition());
        try {
            if ("Тест отката транзакции".equals(categoryName)) {
                throw new RuntimeException("Тест отката транзакции");
            }

            Category category = null;
            for (Category cat : categoryRepository.findAll()) {
                if (categoryName.equals(cat.getName())) {
                    category = cat;
                    break;
                }
            }

            if (category != null) {
                List<Note> notes = noteRepository.findByCategoryName(categoryName);
                noteRepository.deleteAll(notes);
                categoryRepository.delete(category);
            }

            transactionManager.commit(status);
        } catch (Exception ex) {
            transactionManager.rollback(status);
            throw ex;
        }
    }
}