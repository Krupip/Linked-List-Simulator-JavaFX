package com.pradita.command;

import com.pradita.service.ILinkedListService;

/**
 * Command: Insert a node at a specific index in the linked list.
 */
public class InsertAtCommand implements LinkedListCommand {

    private final ILinkedListService service;
    private final int value;
    private final int index;

    public InsertAtCommand(ILinkedListService service, int value, int index) {
        this.service = service;
        this.value = value;
        this.index = index;
    }

    @Override
    public void execute() {
        service.insertAt(value, index);
    }

    @Override
    public String getDescription() {
        return "Insert At: value=" + value + ", index=" + index;
    }
}
