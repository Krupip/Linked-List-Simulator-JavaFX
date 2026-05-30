package com.pradita.command;

import com.pradita.service.ILinkedListService;

/**
 * Command: Delete all nodes from the linked list.
 */
public class DeleteAllCommand implements LinkedListCommand {

    private final ILinkedListService service;

    public DeleteAllCommand(ILinkedListService service) {
        this.service = service;
    }

    @Override
    public void execute() {
        service.deleteAll();
    }

    @Override
    public String getDescription() {
        return "Delete All";
    }
}
