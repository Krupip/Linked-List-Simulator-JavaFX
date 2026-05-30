package com.pradita.command;

import com.pradita.service.ILinkedListService;

/**
 * Command: Delete the last node from the linked list.
 */
public class DeleteLastCommand implements LinkedListCommand {

    private final ILinkedListService service;

    public DeleteLastCommand(ILinkedListService service) {
        this.service = service;
    }

    @Override
    public void execute() {
        service.deleteLast();
    }

    @Override
    public String getDescription() {
        return "Delete Last";
    }
}
