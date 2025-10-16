<%--
  Created by IntelliJ IDEA.
  User: pc
  Date: 10/16/2025
  Time: 12:20 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <base target="_self">
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Tạo NFT mới - NFT Admin Dashboard</title>
    <meta name="description" content="Trang tạo NFT mới với form đầy đủ các trường">
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.3/css/all.min.css">
    <script>
        tailwind.config = {
            theme: {
                extend: {
                    colors: {
                        primary: "#3B82F6",
                        secondary: "#1E40AF",
                        accent: "#10B981",
                        dark: "#1F2937",
                        light: "#F9FAFB"
                    }
                }
            }
        }
    </script>
</head>
<body class="min-h-screen bg-gray-50">
<!-- Sidebar -->
<div class="flex">
    <div class="w-64 bg-white shadow-lg min-h-screen">
        <div class="p-6">
            <h1 class="text-2xl font-bold text-gray-800">NFT Admin</h1>
        </div>
        <nav class="mt-6">
            <a href="#" class="flex items-center px-6 py-3 text-gray-600 hover:bg-gray-50">
                <i class="fas fa-tachometer-alt mr-3"></i>
                <span>Dashboard</span>
            </a>
            <a href="#" class="flex items-center px-6 py-3 text-gray-700 bg-blue-50 border-r-4 border-blue-500">
                <i class="fas fa-cube mr-3"></i>
                <span>Quản lý NFT</span>
            </a>
            <a href="#" class="flex items-center px-6 py-3 text-gray-600 hover:bg-gray-50">
                <i class="fas fa-plus-circle mr-3"></i>
                <span>Tạo NFT mới</span>
            </a>
            <a href="#" class="flex items-center px-6 py-3 text-gray-600 hover:bg-gray-50">
                <i class="fas fa-users mr-3"></i>
                <span>Người dùng</span>
            </a>
            <a href="#" class="flex items-center px-6 py-3 text-gray-600 hover:bg-gray-50">
                <i class="fas fa-cog mr-3"></i>
                <span>Cài đặt</span>
            </a>
        </nav>
    </div>

    <!-- Main Content -->
    <div class="flex-1">
        <!-- Header -->
        <header class="bg-white shadow-sm">
            <div class="flex items-center justify-between px-6 py-4">
                <div class="flex items-center">
                    <h2 class="text-xl font-semibold text-gray-800">Tạo NFT mới</h2>
                </div>
                <div class="flex items-center space-x-4">
                    <div class="flex items-center space-x-2">
                        <img src="https://picsum.photos/40?random=1" alt="Admin avatar" class="w-8 h-8 rounded-full">
                        <span class="text-gray-700">Admin</span>
                    </div>
                </div>
            </div>
        </header>

        <!-- Main Content Area -->
        <main class="p-6">
            <div class="max-w-4xl mx-auto">
                <!-- Form Container -->
                <div class="bg-white rounded-lg shadow-md p-6">
                    <form id="nftCreateForm" method="POST" action="<%=request.getContextPath()%>/admin/createNft">
                        <!-- Name Field -->
                        <div class="mb-6">
                            <label for="name" class="block text-sm font-medium text-gray-700 mb-2">
                                Tên NFT <span class="text-red-500">*</span>
                            </label>
                            <input
                                    type="text"
                                    id="name"
                                    name="name"
                                    required
                                    class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                                    placeholder="Nhập tên NFT"
                            >
                            <p class="mt-1 text-sm text-gray-500">Tên NFT phải là duy nhất và có ý nghĩa</p>
                        </div>

                        <!-- Description Field -->
                        <div class="mb-6">
                            <label for="description" class="block text-sm font-medium text-gray-700 mb-2">
                                Mô tả
                            </label>
                            <textarea
                                    id="description"
                                    name="description"
                                    rows="4"
                                    class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                                    placeholder="Mô tả chi tiết về NFT"
                            ></textarea>
                            <p class="mt-1 text-sm text-gray-500">Mô tả chi tiết về đặc điểm và giá trị của NFT</p>
                        </div>

                        <!-- Image URL Field -->
                        <div class="mb-6">
                            <label for="image_url" class="block text-sm font-medium text-gray-700 mb-2">
                                URL hình ảnh
                            </label>
                            <div class="flex space-x-4">
                                <input
                                        type="url"
                                        id="image_url"
                                        name="image_url"
                                        class="flex-1 px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                                        placeholder="https://example.com/image.jpg"
                                >
                                <button type="button" class="px-4 py-2 bg-gray-100 text-gray-700 rounded-md hover:bg-gray-200 transition duration-200">
                                    <i class="fas fa-upload mr-2"></i>Tải lên
                                </button>
                            </div>
                            <p class="mt-1 text-sm text-gray-500">URL hình ảnh của NFT, hỗ trợ các định dạng JPG, PNG, GIF</p>
                        </div>

                        <!-- Price and Currency Fields -->
                        <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-6">
                            <!-- Price Field -->
                            <div>
                                <label for="price" class="block text-sm font-medium text-gray-700 mb-2">
                                    Giá <span class="text-red-500">*</span>
                                </label>
                                <input
                                        type="number"
                                        id="price"
                                        name="price"
                                        required
                                        step="0.00000001"
                                        min="0"
                                        class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                                        placeholder="0.00"
                                >
                                <p class="mt-1 text-sm text-gray-500">Giá NFT với độ chính xác 8 số thập phân</p>
                            </div>

                            <!-- Currency Field -->
                            <div>
                                <label for="currency" class="block text-sm font-medium text-gray-700 mb-2">
                                    Loại tiền tệ
                                </label>
                                <select
                                        id="currency"
                                        name="currency"
                                        class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                                >
                                    <option value="ETH" selected>ETH</option>
                                    <option value="BTC">BTC</option>
                                    <option value="USDT">USDT</option>
                                    <option value="BNB">BNB</option>
                                    <option value="MATIC">MATIC</option>
                                </select>
                                <p class="mt-1 text-sm text-gray-500">Loại tiền tệ để định giá NFT</p>
                            </div>
                        </div>
                        <!-- Creator and Owner Fields -->
                        <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-6">
                            <!-- Creator ID Field -->
                            <div>
                                <label for="creator_id" class="block text-sm font-medium text-gray-700 mb-2">
                                    ID Người tạo <span class="text-red-500">*</span>
                                </label>
                                <input
                                        type="number"
                                        id="creator_id"
                                        name="creator_id"
                                        required
                                        min="1"
                                        class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                                        placeholder="Nhập ID người tạo"
                                >
                                <p class="mt-1 text-sm text-gray-500">ID của người dùng đã tạo NFT (thường là admin hoặc artist)</p>
                            </div>

                            <!-- Owner ID Field -->
                            <div>
                                <label for="owner_id" class="block text-sm font-medium text-gray-700 mb-2">
                                    ID Chủ sở hữu
                                </label>
                                <input
                                        type="number"
                                        id="owner_id"
                                        name="owner_id"
                                        min="1"
                                        class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                                        placeholder="Nhập ID chủ sở hữu (nếu có)"
                                >
                                <p class="mt-1 text-sm text-gray-500">Nếu để trống, chủ sở hữu mặc định là người tạo</p>
                            </div>
                        </div>

                        <!-- Category and Status -->
                        <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-6">
                            <!-- Category -->
                            <div>
                                <label for="category" class="block text-sm font-medium text-gray-700 mb-2">
                                    Danh mục
                                </label>
                                <select
                                        id="category"
                                        name="category"
                                        class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                                >
                                    <option value="art">Nghệ thuật</option>
                                    <option value="music">Âm nhạc</option>
                                    <option value="collectible">Sưu tầm</option>
                                    <option value="game">Vật phẩm game</option>
                                    <option value="other">Khác</option>
                                </select>
                                <p class="mt-1 text-sm text-gray-500">Phân loại NFT để dễ quản lý</p>
                            </div>

                            <!-- Status -->
                            <div>
                                <label for="status" class="block text-sm font-medium text-gray-700 mb-2">
                                    Trạng thái
                                </label>
                                <select
                                        id="status"
                                        name="status"
                                        class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                                >
                                    <option value="-1">Đã bán</option>
                                    <option value="0">Không bán</option>
                                    <option value="1">Đang bán</option>
                                </select>
                                <p class="mt-1 text-sm text-gray-500">Trạng thái hiển thị hiện tại của NFT</p>
                            </div>
                        </div>

                        <!-- Image Preview -->
                        <div class="mb-6">
                            <label class="block text-sm font-medium text-gray-700 mb-2">Xem trước hình ảnh</label>
                            <div class="w-full h-64 bg-gray-100 rounded-md flex items-center justify-center overflow-hidden border border-gray-200">
                                <img id="previewImage" src="" alt="Preview" class="hidden w-full h-full object-contain">
                                <span id="previewPlaceholder" class="text-gray-400">Chưa có hình ảnh</span>
                            </div>
                        </div>

                        <!-- Submit Buttons -->
                        <div class="flex justify-end space-x-4">
                            <button
                                    type="reset"
                                    class="px-5 py-2 bg-gray-200 text-gray-700 rounded-md hover:bg-gray-300 transition duration-200"
                            >
                                Hủy
                            </button>
                            <button
                                    type="submit"
                                    class="px-5 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 transition duration-200"
                            >
                                <i class="fas fa-save mr-2"></i>Lưu NFT
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </main>
    </div>
</div>
</body>
</html>
