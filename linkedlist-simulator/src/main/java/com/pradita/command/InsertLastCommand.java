package com.pradita.command;

import com.pradita.service.ILinkedListService;

/**
 * Command: Insert a node at the end of the linked list.
 */
public class InsertLastCommand implements LinkedListCommand {

    private final ILinkedListService service;
    private final int value;

    public InsertLastCommand(ILinkedListService service, int value) {
        this.service = service;
        this.value = value;
    }

    @Override
    public void execute() {
        service.insertLast(value);
    }

    @Override
    public String getDescription() {
        return "Insert Last: value=" + value;
    }
}
