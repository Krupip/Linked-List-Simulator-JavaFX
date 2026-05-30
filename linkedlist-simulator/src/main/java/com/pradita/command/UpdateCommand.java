package com.pradita.command;

import com.pradita.service.ILinkedListService;

/**
 * Command: Memperbarui nilai node pada indeks tertentu.
 */
public class UpdateCommand implements LinkedListCommand {

    private final ILinkedListService service;
    private final int index;
    private final int newValue;

    public UpdateCommand(ILinkedListService service, int index, int newValue) {
        this.service = service;
        this.index = index;
        this.newValue = newValue;
    }

    @Override
    public void execute() {
        service.update(index, newValue);
    }

    @Override
    public String getDescription() {
        return "Update: index=" + index + ", newValue=" + newValue;
    }
}
