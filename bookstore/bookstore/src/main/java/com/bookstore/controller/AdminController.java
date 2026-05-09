package com.bookstore.controller;

import com.bookstore.model.Book;
import com.bookstore.service.BookService;
import com.bookstore.service.OrderService;
import com.bookstore.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final BookService bookService;
    private final OrderService orderService;

    // Dashboard
    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("totalBooks", bookService.count());
        model.addAttribute("totalOrders", orderService.countAll());
        return "admin/dashboard";
    }

    // Danh sách sách
    @GetMapping("/books")
    public String listBooks(Model model) {
        model.addAttribute("books", bookService.findAll());
        return "admin/books";
    }

    // Form thêm sách
    @GetMapping("/books/add")
    public String addBookForm(Model model) {
        model.addAttribute("book", new Book());
        return "admin/book-form";
    }

    // Lưu sách mới
    @PostMapping("/books/add")
    public String addBook(@ModelAttribute Book book, RedirectAttributes redirectAttrs) {
        bookService.save(book);
        redirectAttrs.addFlashAttribute("success", "Thêm sách thành công!");
        return "redirect:/admin/books";
    }

    // Form sửa sách
    @GetMapping("/books/edit/{id}")
    public String editBookForm(@PathVariable Long id, Model model) {
        model.addAttribute("book", bookService.findById(id));
        return "admin/book-form";
    }

    // Cập nhật sách
    @PostMapping("/books/edit/{id}")
    public String updateBook(@PathVariable Long id, @ModelAttribute Book book,
                             RedirectAttributes redirectAttrs) {
        book.setId(id);
        bookService.save(book);
        redirectAttrs.addFlashAttribute("success", "Cập nhật sách thành công!");
        return "redirect:/admin/books";
    }

    // Xóa sách
    @PostMapping("/books/delete/{id}")
    public String deleteBook(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        bookService.delete(id);
        redirectAttrs.addFlashAttribute("success", "Xóa sách thành công!");
        return "redirect:/admin/books";
    }
}
