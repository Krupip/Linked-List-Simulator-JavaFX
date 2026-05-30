package com.pradita.command;

import com.pradita.service.ILinkedListService;

/**
 * Command: Menyisipkan node di awal linked list.
 */
public class InsertFirstCommand implements LinkedListCommand {

    private final ILinkedListService service;
    private final int value;

    public InsertFirstCommand(ILinkedListService service, int value) {
        this.service = service;
        this.value = value;
    }

    @Override
    public void execute() {
        service.insertFirst(value);
    }

    @Override
    public String getDescription() {
        return "Insert First: value=" + value;
    }
}
