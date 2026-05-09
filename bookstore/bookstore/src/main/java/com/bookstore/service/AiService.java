package com.bookstore.service;

import com.bookstore.model.Book;
import com.bookstore.model.Order;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiService {

    private final ChatClient.Builder chatClientBuilder;
    private final BookRepository bookRepository;
    private final OrderRepository orderRepository;

    public String chat(String userMessage) {
        try {
            // Lấy dữ liệu từ CSDL để cung cấp context cho AI
            List<Book> books = bookRepository.findAll();
            long totalOrders = orderRepository.count();
            long paidOrders = orderRepository.countByStatus("PAID");

            // Tạo context từ database
            String dbContext = buildDatabaseContext(books, totalOrders, paidOrders);

            String systemPrompt = """
                    Bạn là trợ lý AI thông minh của Nhà sách BookStore.
                    Bạn có thể trả lời các câu hỏi về sách, đơn hàng và tư vấn mua sách.
                    Hãy trả lời bằng tiếng Việt, thân thiện và hữu ích.
                    
                    Dưới đây là thông tin thực tế từ hệ thống (cơ sở dữ liệu):
                    """ + dbContext;

            ChatClient chatClient = chatClientBuilder.build();

            String response = chatClient.prompt()
                    .system(systemPrompt)
                    .user(userMessage)
                    .call()
                    .content();

            return response;

        } catch (Exception e) {
            log.error("AI Service error: {}", e.getMessage());
            return "Xin lỗi, AI đang gặp sự cố. Vui lòng thử lại sau. (Lỗi: " + e.getMessage() + ")";
        }
    }

    private String buildDatabaseContext(List<Book> books, long totalOrders, long paidOrders) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== DANH SÁCH SÁCH HIỆN CÓ ===\n");

        for (Book book : books) {
            sb.append(String.format("- %s (Tác giả: %s) | Giá: %,.0f đ | Còn: %d cuốn\n",
                    book.getTitle(), book.getAuthor(),
                    book.getPrice().doubleValue(), book.getQuantity()));
        }

        sb.append(String.format("\n=== THỐNG KÊ ===\n"));
        sb.append(String.format("Tổng số đầu sách: %d\n", books.size()));
        sb.append(String.format("Tổng đơn hàng: %d\n", totalOrders));
        sb.append(String.format("Đơn đã thanh toán: %d\n", paidOrders));

        return sb.toString();
    }
}
