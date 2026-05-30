package com.pradita.command;

import com.pradita.service.ILinkedListService;

/**
 * Command: Menghapus node pertama dari linked list.
 */
public class DeleteFirstCommand implements LinkedListCommand {

    private final ILinkedListService service;

    public DeleteFirstCommand(ILinkedListService service) {
        this.service = service;
    }

    @Override
    public void execute() {
        service.deleteFirst();
    }

    @Override
    public String getDescription() {
        return "Delete First";
    }
}
