package com.example;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@CrossOrigin("*")
public class BookController {

    private final BookRepo repo;

    public BookController(BookRepo repo) {
        this.repo = repo;
    }

    @GetMapping("/welcome")
    public String welcome() {
        return showTable();
    }

    @GetMapping("/form")
    public String showForm() {
        return """
            <html>
            <body>
                <h2>Add Book</h2>

                <form action="/addbookform" method="post">
                    Book ID: <input type="number" name="id"><br><br>
                    Title: <input type="text" name="title"><br><br>
                    Author: <input type="text" name="author"><br><br>
                    Price: <input type="number" step="0.01" name="price"><br><br>

                    <input type="submit" value="Add Book">
                </form>

                <br>
                <a href="/welcome">View Books</a>
            </body>
            </html>
            """;
    }

    @PostMapping("/addbookform")
    public String addBookForm(@RequestParam int id,
                              @RequestParam String title,
                              @RequestParam String author,
                              @RequestParam double price) {

        Book book = new Book(id, title, author, price);
        repo.save(book);

        return """
            <html>
            <body>
                <h3>Book Added Successfully</h3>
                <a href="/form">Add Another Book</a><br><br>
                <a href="/welcome">View Books</a>
            </body>
            </html>
            """;
    }

    @PostMapping("/deletebookform")
    public String deleteBookForm(@RequestParam int id) {
        repo.deleteById(id);

        return """
            <html>
            <body>
                <h3>Book Deleted Successfully</h3>
                <a href="/welcome">Back to Table</a>
            </body>
            </html>
            """;
    }

    @GetMapping("/table")
    public String showTable() {

        List<Book> books = repo.findAll();

        StringBuilder html = new StringBuilder();

        html.append("<html><body>");
        html.append("<h2>Library Books</h2>");
        html.append("<a href='/form'>Add New Book</a><br><br>");

        html.append("<table border='1' cellpadding='10'>");

        html.append("<tr>");
        html.append("<th>Book ID</th>");
        html.append("<th>Title</th>");
        html.append("<th>Author</th>");
        html.append("<th>Price</th>");
        html.append("<th>Action</th>");
        html.append("</tr>");

        for (Book b : books) {
            html.append("<tr>");
            html.append("<td>").append(b.getId()).append("</td>");
            html.append("<td>").append(b.getTitle()).append("</td>");
            html.append("<td>").append(b.getAuthor()).append("</td>");
            html.append("<td>").append(b.getPrice()).append("</td>");

            html.append("<td>");
            html.append("<form action='/deletebookform' method='post'>");
            html.append("<input type='hidden' name='id' value='").append(b.getId()).append("'>");
            html.append("<input type='submit' value='Delete'>");
            html.append("</form>");
            html.append("</td>");

            html.append("</tr>");
        }

        html.append("</table>");
        html.append("</body></html>");

        return html.toString();
    }

    @PostMapping("/addbook")
    public String addBook(@RequestBody Book book) {
        repo.save(book);
        return "Book added successfully";
    }

    @GetMapping("/books")
    public List<Book> getAllBooks() {
        return repo.findAll();
    }

    @GetMapping("/books/{id}")
    public Book getBookById(@PathVariable int id) {
        return repo.findById(id).orElse(null);
    }

    @PutMapping("/updatebook")
    public String updateBook(@RequestBody Book book) {
        repo.save(book);
        return "Book updated successfully";
    }

    @DeleteMapping("/deletebook/{id}")
    public String deleteBook(@PathVariable int id) {
        repo.deleteById(id);
        return "Book deleted successfully";
    }
}