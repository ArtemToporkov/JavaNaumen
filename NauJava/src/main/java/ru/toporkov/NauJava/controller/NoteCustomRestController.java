package ru.toporkov.NauJava.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.toporkov.NauJava.entity.Note;
import ru.toporkov.NauJava.exception.ResourceNotFoundException;
import ru.toporkov.NauJava.repository.NoteRepository;

import java.util.List;

@RestController
@RequestMapping("/custom/notes")
public class NoteCustomRestController {

	private final NoteRepository noteRepository;

	public NoteCustomRestController(NoteRepository noteRepository) {
		this.noteRepository = noteRepository;
	}

	@GetMapping("/findByTitleAndContent")
	public List<Note> findByTitleAndContent(@RequestParam String title, @RequestParam String contentPart) {
		List<Note> notes = noteRepository.findByTitleAndContentContaining(title, contentPart);
		if (notes.isEmpty()) {
			throw new ResourceNotFoundException("Notes not found for title/content filters");
		}
		return notes;
	}

	@GetMapping("/findByCategoryName")
	public List<Note> findByCategoryName(@RequestParam String categoryName) {
		List<Note> notes = noteRepository.findByCategoryName(categoryName);
		if (notes.isEmpty()) {
			throw new ResourceNotFoundException("Notes not found for category: " + categoryName);
		}
		return notes;
	}

	@GetMapping("/findByTitleAndContentCriteria")
	public List<Note> findByTitleAndContentCriteria(@RequestParam String title, @RequestParam String contentPart) {
		List<Note> notes = noteRepository.findByTitleAndContentCriteria(title, contentPart);
		if (notes.isEmpty()) {
			throw new ResourceNotFoundException("Notes not found for criteria title/content filters");
		}
		return notes;
	}

	@GetMapping("/findByCategoryNameCriteria")
	public List<Note> findByCategoryNameCriteria(@RequestParam String categoryName) {
		List<Note> notes = noteRepository.findByCategoryNameCriteria(categoryName);
		if (notes.isEmpty()) {
			throw new ResourceNotFoundException("Notes not found for criteria category: " + categoryName);
		}
		return notes;
	}
}
