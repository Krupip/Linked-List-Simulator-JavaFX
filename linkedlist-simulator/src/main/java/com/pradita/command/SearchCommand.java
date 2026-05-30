package com.pradita.command;

import com.pradita.service.ILinkedListService;

/**
 * Command: Search for a value in the linked list.
 * Stores the result index after execution (-1 if not found).
 */
public class SearchCommand implements LinkedListCommand {

    private final ILinkedListService service;
    private final int value;
    private int resultIndex = -1;

    public SearchCommand(ILinkedListService service, int value) {
        this.service = service;
        this.value = value;
    }

    @Override
    public void execute() {
        resultIndex = service.search(value);
    }

    @Override
    public String getDescription() {
        return "Search: value=" + value;
    }

    /**
     * Returns the index where the value was found, or -1 if not found.
     * Only meaningful after {@link #execute()} has been called.
     */
    public int getResultIndex() {
        return resultIndex;
    }
}
