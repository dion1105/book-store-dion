-- ============================================
-- FILE SQL - BOOKSTORE DATABASE
-- ============================================

CREATE DATABASE IF NOT EXISTS bookstore_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bookstore_db;

-- Bảng users
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(150),
    full_name VARCHAR(200),
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Bảng books
CREATE TABLE IF NOT EXISTS books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    author VARCHAR(200) NOT NULL,
    price DECIMAL(15,2) NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    cover_image VARCHAR(500),
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Bảng orders
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(15,2) NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING',
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Bảng order_items
CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(15,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (book_id) REFERENCES books(id)
);

-- ============================================
-- DỮ LIỆU MẪU
-- ============================================

-- Admin account: admin / Admin@123
-- User account: user1 / User@123
INSERT INTO users (username, password, email, full_name, role) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'admin@bookstore.com', 'Quản Trị Viên', 'ADMIN'),
('user1', '$2a$10$Nkg5vONeqFpHqhMSoXGOoea.2WKT.g3lx/HL4hEyvovvFMlBqXWfC', 'user1@email.com', 'Nguyễn Văn A', 'USER');

-- Sách mẫu
INSERT INTO books (title, author, price, quantity, description, cover_image) VALUES
('Đắc Nhân Tâm', 'Dale Carnegie', 89000, 50, 'Cuốn sách về nghệ thuật giao tiếp và ảnh hưởng con người', 'https://via.placeholder.com/200x280/4A90D9/ffffff?text=Dac+Nhan+Tam'),
('Nhà Giả Kim', 'Paulo Coelho', 79000, 30, 'Câu chuyện về hành trình theo đuổi ước mơ', 'https://via.placeholder.com/200x280/E67E22/ffffff?text=Nha+Gia+Kim'),
('Tuổi Trẻ Đáng Giá Bao Nhiêu', 'Rosie Nguyễn', 69000, 45, 'Cuốn sách truyền cảm hứng cho giới trẻ Việt Nam', 'https://via.placeholder.com/200x280/27AE60/ffffff?text=Tuoi+Tre'),
('Atomic Habits', 'James Clear', 120000, 25, 'Xây dựng thói quen tốt, phá vỡ thói quen xấu', 'https://via.placeholder.com/200x280/8E44AD/ffffff?text=Atomic+Habits'),
('Sapiens: Lược Sử Loài Người', 'Yuval Noah Harari', 149000, 20, 'Hành trình 100.000 năm của loài người', 'https://via.placeholder.com/200x280/C0392B/ffffff?text=Sapiens'),
('Nghĩ Giàu Làm Giàu', 'Napoleon Hill', 95000, 35, 'Bí quyết tư duy của những người thành công', 'https://via.placeholder.com/200x280/16A085/ffffff?text=Nghi+Giau');
