package ru.academits.todolistservlet.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.commons.text.StringEscapeUtils;
import ru.academits.todolistservlet.data.TodoItem;
import ru.academits.todolistservlet.data.TodoItemInMemoryRepository;
import ru.academits.todolistservlet.data.TodoItemRepository;

import java.io.IOException;
import java.io.Serial;
import java.util.List;

@WebServlet("")
public class TodoListServlet extends HttpServlet {
    @Serial
    private static final long serialVersionUID = 324L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/html");

        HttpSession session = req.getSession();
        String createError = (String) session.getAttribute("createError");

        String createErrorHtml = "";

        if (createError != null) {
            createErrorHtml = "<div style=\"color: red\">" + StringEscapeUtils.escapeHtml4(createError) + "</div>";
        }

        session.removeAttribute("createError");

        String changeError = (String) session.getAttribute("changeError");
        Integer changeErrorItemId = (Integer) session.getAttribute("changeErrorItemId");

        session.removeAttribute("changeError");
        session.removeAttribute("changeErrorItemId");

        TodoItemRepository todoItemRepository = new TodoItemInMemoryRepository();
        List<TodoItem> todoItems = todoItemRepository.getAll();

        String baseUrl = req.getContextPath();

        StringBuilder todoItemsHtml = new StringBuilder();

        for (TodoItem todoItem : todoItems) {
            String itemErrorHtml = "";

            if (changeError != null && changeErrorItemId.equals(todoItem.getId())) {
                itemErrorHtml = "<div style=\"color: red\">" + StringEscapeUtils.escapeHtml4(changeError) + "</div>";
            }


            todoItemsHtml.append("""
                    <li>
                        <form method="post" action="%s">
                        <input type="hidden" name="todoItemId" value="%s">
                        <input type="text" name="todoItemText" value="%s">
                        <button type="submit" name="action" value="save">Save</button>
                        <button type="submit" name="action" value="delete">Delete</button>
                        %s
                        </form>
                    </li>
                    """.formatted(baseUrl, todoItem.getId(), StringEscapeUtils.escapeHtml4(todoItem.getText()), itemErrorHtml));
        }

        resp.getWriter().println("""
                <!DOCTYPE html>
                <html>
                <head>
                    <title>TODO List</title>
                    <meta charset="utf-8">
                </head>
                <body>
                    <h1>TODO List</h1>
                
                    <form method="post" action="%s">
                        <input type="hidden" name="action" value="create">
                
                        <label>Enter text:</label>
                        <input type="text" name="todoItemText">
                        <button type="submit">Create</button>
                        %s
                    </form>
                
                    <ul>
                        %s
                    </ul>
                
                </body>
                </html>
                """.formatted(baseUrl, createErrorHtml, todoItemsHtml.toString()));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        switch (action) {
            case "create" -> {
                String todoItemText = req.getParameter("todoItemText");

                if (todoItemText == null || todoItemText.isBlank()) {
                    HttpSession session = req.getSession();
                    session.setAttribute("createError", "text must be not empty");
                } else {

                    TodoItemRepository todoItemRepository = new TodoItemInMemoryRepository();
                    todoItemRepository.create(todoItemText.trim());
                }
            }
            case "save" -> {
                int todoItemId = Integer.parseInt(req.getParameter("todoItemId"));
                String todoItemText = req.getParameter("todoItemText");

                if (todoItemText == null || todoItemText.isBlank()) {
                    HttpSession session = req.getSession();
                    session.setAttribute("changeError", "text must be not empty");
                    session.setAttribute("changeErrorItemId", todoItemId);
                } else {
                    TodoItem todoItem = new TodoItem(todoItemId, todoItemText.trim());

                    TodoItemRepository todoItemRepository = new TodoItemInMemoryRepository();
                    todoItemRepository.update(todoItem);
                }
            }
            case "delete" -> {
                int todoItemId = Integer.parseInt(req.getParameter("todoItemId"));

                TodoItemRepository todoItemRepository = new TodoItemInMemoryRepository();
                todoItemRepository.delete(todoItemId);
            }
            default -> {
            }
        }

        resp.sendRedirect(req.getContextPath() + "/");
    }
}
