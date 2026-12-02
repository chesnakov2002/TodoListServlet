package ru.academits.todolistservlet.data;

import java.util.List;

public interface TodoItemRepository {
    List<TodoItem> getAll();

    void create(String text);

    void update(TodoItem todoItem);

    void delete(int id);
}
