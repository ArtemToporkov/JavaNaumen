package ru.toporkov.NauJava.ui;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.toporkov.NauJava.entity.Note;
import ru.toporkov.NauJava.service.NoteService;

@Component
public class CommandProcessor {

    private final NoteService noteService;

    @Autowired
    public CommandProcessor(NoteService noteService) {
        this.noteService = noteService;
    }

    public void processCommand(String input) {
        String[] cmd = input.split(" ");
        if (cmd.length == 0 || cmd[0].isBlank()) {
            return;
        }

        switch (cmd[0]) {
            case "create" -> {
                if (cmd.length >= 5) {
                    noteService.createNote(Long.valueOf(cmd[1]), cmd[2], cmd[3], cmd[4]);
                    System.out.println("Заметка создана");
                }
            }
            case "read" -> {
                if (cmd.length >= 2) {
                    Note note = noteService.findById(Long.valueOf(cmd[1]));
                    System.out.println(note != null ? note : "Заметка не найдена");
                }
            }
            case "update-tag" -> {
                if (cmd.length >= 3) {
                    noteService.updateTag(Long.valueOf(cmd[1]), cmd[2]);
                    System.out.println("Тэг обновлён");
                }
            }
            case "delete" -> {
                if (cmd.length >= 2) {
                    noteService.deleteById(Long.valueOf(cmd[1]));
                    System.out.println("Заметка удалена");
                }
            }
            case "filter" -> {
                if (cmd.length >= 2) {
                    noteService.printAllNotesByTag(cmd[1]);
                }
            }
            default -> System.out.println("Введена неизвестная команда");
        }
    }
}