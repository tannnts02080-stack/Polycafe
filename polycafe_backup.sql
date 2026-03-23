-- ==========================================================
-- SCRIPT TẠO LẠI CƠ SỞ DỮ LIỆU: POLYCAFE (DÀNH CHO SQL SERVER)
-- ==========================================================

USE [master];
GO

-- 1. Tạo Database mới (Nếu chưa có)
IF DB_ID('PolyCafeDB') IS NULL
BEGIN
    CREATE DATABASE [PolyCafeDB];
END
GO

USE [PolyCafeDB];
GO

-- ==========================================================
-- 2. TẠO CẤU TRÚC BẢNG (TABLES)
-- ==========================================================

-- Bảng Người dùng (Users)
CREATE TABLE [users] (
    [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
    [email] VARCHAR(255) NOT NULL UNIQUE,
    [full_name] NVARCHAR(255) NOT NULL,
    [password] VARCHAR(255) NOT NULL,
    [phone] VARCHAR(20),
    [role] VARCHAR(50) NOT NULL, -- USER, STAFF, ADMIN
    [is_active] BIT DEFAULT 1
);
GO

-- Bảng Danh mục Sản phẩm (Categories)
CREATE TABLE [categories] (
    [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
    [name] NVARCHAR(255) NOT NULL,
    [description] NVARCHAR(MAX),
    [is_active] BIT DEFAULT 1
);
GO

-- Bảng Sản phẩm (Products)
CREATE TABLE [products] (
    [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
    [category_id] BIGINT,
    [name] NVARCHAR(255) NOT NULL,
    [description] NVARCHAR(MAX),
    [price] FLOAT NOT NULL,
    [image_url] VARCHAR(MAX),
    [is_active] BIT DEFAULT 1,
    CONSTRAINT [FK_Products_Categories] FOREIGN KEY ([category_id]) REFERENCES [categories]([id]) ON DELETE SET NULL
);
GO

-- Bảng Mã giảm giá (Vouchers)
CREATE TABLE [vouchers] (
    [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
    [code] VARCHAR(50) NOT NULL UNIQUE,
    [discount_percent] FLOAT NOT NULL,
    [max_discount_amount] FLOAT,
    [min_order_amount] FLOAT,
    [start_date] DATETIME,
    [end_date] DATETIME,
    [usage_limit] INT,
    [used_count] INT DEFAULT 0,
    [is_active] BIT DEFAULT 1
);
GO

-- Bảng Đơn hàng (Orders)
CREATE TABLE [orders] (
    [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
    [user_id] BIGINT NOT NULL,
    [voucher_id] BIGINT,
    [order_date] DATETIME DEFAULT GETDATE(),
    [total_amount] FLOAT NOT NULL,
    [status] VARCHAR(50) NOT NULL, -- PENDING, PROCESSING, SHIPPED, DELIVERED, CANCELLED
    [shipping_address] NVARCHAR(MAX),
    [payment_method] VARCHAR(50),
    CONSTRAINT [FK_Orders_Users] FOREIGN KEY ([user_id]) REFERENCES [users]([id]) ON DELETE CASCADE,
    CONSTRAINT [FK_Orders_Vouchers] FOREIGN KEY ([voucher_id]) REFERENCES [vouchers]([id]) ON DELETE SET NULL
);
GO

-- Bảng Chi tiết Đơn hàng (OrderDetails)
CREATE TABLE [order_details] (
    [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
    [order_id] BIGINT NOT NULL,
    [product_id] BIGINT NOT NULL,
    [quantity] INT NOT NULL,
    [unit_price] FLOAT NOT NULL,
    CONSTRAINT [FK_OrderDetails_Orders] FOREIGN KEY ([order_id]) REFERENCES [orders]([id]) ON DELETE CASCADE,
    CONSTRAINT [FK_OrderDetails_Products] FOREIGN KEY ([product_id]) REFERENCES [products]([id]) ON DELETE CASCADE
);
GO

-- ==========================================================
-- 3. INSERT DỮ LIỆU MẪU (TEST DATA)
-- Chú ý: Mật khẩu "123" mã hóa BCrypt là: $2a$10$wT0/K4o7t0bJWeK6i/jSjebF36T5K7Q13s30MvV20fA7Bf2HnO9S6
-- ==========================================================

INSERT INTO [users] ([email], [full_name], [password], [phone], [role], [is_active])
VALUES 
('admin@test.com', N'Quản Trị Viên', '$2a$10$wT0/K4o7t0bJWeK6i/jSjebF36T5K7Q13s30MvV20fA7Bf2HnO9S6', '0987654321', 'ADMIN', 1),
('staff@test.com', N'Nhân Viên Phục Vụ', '$2a$10$wT0/K4o7t0bJWeK6i/jSjebF36T5K7Q13s30MvV20fA7Bf2HnO9S6', '0123456789', 'STAFF', 1),
('user@test.com', N'Khách Hàng', '$2a$10$wT0/K4o7t0bJWeK6i/jSjebF36T5K7Q13s30MvV20fA7Bf2HnO9S6', '0888888888', 'USER', 1);
GO

INSERT INTO [categories] ([name], [description], [is_active])
VALUES 
(N'Cà Phê', N'Các loại cà phê pha máy và truyền thống', 1),
(N'Trà', N'Các loại trà trái cây tươi mát', 1),
(N'Bánh Ngọt', N'Bánh ăn kèm', 1);
GO

INSERT INTO [products] ([category_id], [name], [description], [price], [image_url], [is_active])
VALUES 
(1, N'Cà Phê Sữa Đá', N'Cà phê đặc trưng của Việt Nam', 29000, 'https://example.com/caphe.jpg', 1),
(1, N'Bạc Xỉu', N'Sự hòa quyện của sữa tươi và một chút cà phê', 35000, 'https://example.com/bacxiu.jpg', 1),
(2, N'Trà Đào Cam Sả', N'Món trà giải khát xua tan cái nóng', 45000, 'https://example.com/tradao.jpg', 1),
(3, N'Tiramisu', N'Bánh ngọt phong cách Ý', 39000, 'https://example.com/tiramisu.jpg', 1);
GO

PRINT 'Tạo thành công toàn bộ Cơ sở dữ liệu, Bảng và chèn Dữ liệu mẫu.'
