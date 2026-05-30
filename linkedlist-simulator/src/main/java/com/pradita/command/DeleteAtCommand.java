package com.pradita.command;

import com.pradita.service.ILinkedListService;

/**
 * Command: Delete the node at a specific index in the linked list.
 */
public class DeleteAtCommand implements LinkedListCommand {

    private final ILinkedListService service;
    private final int index;

    public DeleteAtCommand(ILinkedListService service, int index) {
        this.service = service;
        this.index = index;
    }

    @Override
    public void execute() {
        service.deleteAt(index);
    }

    @Override
    public String getDescription() {
        return "Delete At: index=" + index;
    }
}
