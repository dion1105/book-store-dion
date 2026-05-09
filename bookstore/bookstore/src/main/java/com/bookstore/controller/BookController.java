package com.bookstore.controller;

import com.bookstore.model.Book;
import com.bookstore.service.BookService;
import com.bookstore.service.OrderService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final OrderService orderService;

    // Trang danh sách sách
    @GetMapping("/books")
    public String listBooks(@RequestParam(required = false) String keyword, Model model) {
        List<Book> books = (keyword != null && !keyword.isEmpty())
                ? bookService.search(keyword) : bookService.findAll();
        model.addAttribute("books", books);
        model.addAttribute("keyword", keyword);
        return "user/books";
    }

    // Xem chi tiết sách
    @GetMapping("/books/{id}")
    public String bookDetail(@PathVariable Long id, Model model) {
        model.addAttribute("book", bookService.findById(id));
        return "user/book-detail";
    }

    // Thêm vào giỏ hàng
    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long bookId,
                            @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session,
                            RedirectAttributes redirectAttrs) {
        @SuppressWarnings("unchecked")
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        if (cart == null) cart = new HashMap<>();
        cart.merge(bookId, quantity, Integer::sum);
        session.setAttribute("cart", cart);
        redirectAttrs.addFlashAttribute("success", "Đã thêm vào giỏ hàng!");
        return "redirect:/books";
    }

    // Xem giỏ hàng
    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        @SuppressWarnings("unchecked")
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        if (cart == null) cart = new HashMap<>();

        List<Map<String, Object>> cartItems = new ArrayList<>();
        double total = 0;

        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            Book book = bookService.findById(entry.getKey());
            Map<String, Object> item = new HashMap<>();
            item.put("book", book);
            item.put("quantity", entry.getValue());
            double subtotal = book.getPrice().doubleValue() * entry.getValue();
            item.put("subtotal", subtotal);
            total += subtotal;
            cartItems.add(item);
        }

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("total", total);
        return "user/cart";
    }

    // Xóa khỏi giỏ
    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam Long bookId, HttpSession session) {
        @SuppressWarnings("unchecked")
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        if (cart != null) cart.remove(bookId);
        return "redirect:/cart";
    }

    // Thanh toán
    @PostMapping("/order/checkout")
    public String checkout(HttpSession session,
                           @AuthenticationPrincipal UserDetails userDetails,
                           RedirectAttributes redirectAttrs) {
        @SuppressWarnings("unchecked")
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");

        if (cart == null || cart.isEmpty()) {
            redirectAttrs.addFlashAttribute("error", "Giỏ hàng trống!");
            return "redirect:/cart";
        }

        try {
            orderService.createOrder(userDetails.getUsername(), cart);
            session.removeAttribute("cart");
            redirectAttrs.addFlashAttribute("success", "Đặt hàng thành công!");
            return "redirect:/order/history";
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/cart";
        }
    }

    // Lịch sử đơn hàng
    @GetMapping("/order/history")
    public String orderHistory(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        model.addAttribute("orders", orderService.getOrdersByUsername(userDetails.getUsername()));
        return "user/order-history";
    }

    // Chi tiết đơn hàng
    @GetMapping("/order/{id}")
    public String orderDetail(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.findById(id));
        return "user/order-detail";
    }
}
