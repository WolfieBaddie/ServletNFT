<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>NFT Admin Dashboard</title>
    <meta name="description" content="Trang quản lý NFT với giao diện admin hiện đại">
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.3/css/all.min.css">
    <link rel="stylesheet" type="text/css" href="https://cdn.datatables.net/1.13.4/css/jquery.dataTables.min.css">
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="https://cdn.datatables.net/1.13.4/js/jquery.dataTables.min.js"></script>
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
            <a href="#" class="flex items-center px-6 py-3 text-gray-700 bg-blue-50 border-r-4 border-blue-500">
                <i class="fas fa-tachometer-alt mr-3"></i>
                <span>Dashboard</span>
            </a>
            <a href="#" class="flex items-center px-6 py-3 text-gray-600 hover:bg-gray-50">
                <i class="fas fa-cube mr-3"></i>
                <span>Quản lý NFT</span>
            </a>
            <a href="#" class="flex items-center px-6 py-3 text-gray-600 hover:bg-gray-50">
                <i class="fas fa-users mr-3"></i>
                <span>Người dùng</span>
            </a>
            <a href="#" class="flex items-center px-6 py-3 text-gray-600 hover:bg-gray-50">
                <i class="fas fa-chart-bar mr-3"></i>
                <span>Thống kê</span>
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
                    <h2 class="text-xl font-semibold text-gray-800">Quản lý NFT</h2>
                </div>
                <div class="flex items-center space-x-4">
                    <div class="relative">
                        <input type="text" placeholder="Tìm kiếm..." class="pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500">
                        <i class="fas fa-search absolute left-3 top-3 text-gray-400"></i>
                    </div>
                    <div class="flex items-center space-x-2">
                        <img src="https://picsum.photos/40?random=1" alt="Admin avatar" class="w-8 h-8 rounded-full">
                        <span class="text-gray-700">Admin</span>
                    </div>
                </div>
            </div>
        </header>

        <!-- Stats Cards -->
        <div class="p-6 grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
            <div class="bg-white rounded-lg shadow p-6">
                <div class="flex items-center">
                    <div class="p-3 rounded-full bg-blue-100 text-blue-600">
                        <i class="fas fa-cube text-lg"></i>
                    </div>
                    <div class="ml-4">
                        <h3 class="text-sm font-medium text-gray-500">Tổng số NFT</h3>
                        <p class="text-2xl font-semibold text-gray-800">1,248</p>
                    </div>
                </div>
            </div>
            <div class="bg-white rounded-lg shadow p-6">
                <div class="flex items-center">
                    <div class="p-3 rounded-full bg-green-100 text-green-600">
                        <i class="fas fa-dollar-sign text-lg"></i>
                    </div>
                    <div class="ml-4">
                        <h3 class="text-sm font-medium text-gray-500">Doanh thu</h3>
                        <p class="text-2xl font-semibold text-gray-800">$45.2K</p>
                    </div>
                </div>
            </div>
            <div class="bg-white rounded-lg shadow p-6">
                <div class="flex items-center">
                    <div class="p-3 rounded-full bg-purple-100 text-purple-600">
                        <i class="fas fa-users text-lg"></i>
                    </div>
                    <div class="ml-4">
                        <h3 class="text-sm font-medium text-gray-500">Người dùng</h3>
                        <p class="text-2xl font-semibold text-gray-800">892</p>
                    </div>
                </div>
            </div>
            <div class="bg-white rounded-lg shadow p-6">
                <div class="flex items-center">
                    <div class="p-3 rounded-full bg-yellow-100 text-yellow-600">
                        <i class="fas fa-chart-line text-lg"></i>
                    </div>
                    <div class="ml-4">
                        <h3 class="text-sm font-medium text-gray-500">Tăng trưởng</h3>
                        <p class="text-2xl font-semibold text-gray-800">+12.5%</p>
                    </div>
                </div>
            </div>
        </div>

        <!-- Main Content Area -->
        <main class="p-6">
            <!-- Action Bar -->
            <div class="flex justify-between items-center mb-6">
                <h3 class="text-lg font-semibold text-gray-800">Danh sách NFT</h3>
                <div class="flex space-x-3">
                    <button class="bg-blue-500 hover:bg-blue-600 text-white px-4 py-2 rounded-lg transition duration-200">
                        <i class="fas fa-plus mr-2"></i>
                        <a href="<%=request.getContextPath()%>/admin/createNft">
                        Thêm NFT mới
                        </a>
                    </button>
                    <button class="border border-gray-300 hover:bg-gray-50 text-gray-700 px-4 py-2 rounded-lg transition duration-200">
                        <i class="fas fa-filter mr-2"></i>
                        Lọc
                    </button>
                </div>
            </div>

            <!-- DataTable -->
            <div class="bg-white rounded-lg shadow overflow-hidden">
                <table id="nftTable" class="min-w-full divide-y divide-gray-200">
                    <thead class="bg-gray-50">
                    <tr>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">ID</th>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Hình ảnh</th>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Tên NFT</th>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Mô Tả</th>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Giá</th>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Tên Người tạo</th>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Địa chỉ ví</th>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Trạng thái</th>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Ngày tạo</th>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Thao tác</th>
                    </tr>
                    </thead>
                    <tbody class="bg-white divide-y divide-gray-200">
                    <!-- Data will be populated by DataTable -->
                    </tbody>
                </table>
            </div>

            <!-- NFT Grid View -->
            <div class="mt-8">
                <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6" id="nftGrid">
                    <!-- NFT cards will be populated by JavaScript -->
                </div>
            </div>

        </main>

        <!-- Edit NFT Popup -->
        <div id="editModal" class="fixed inset-0 bg-black bg-opacity-40 hidden items-center justify-center z-50">
            <div class="bg-white rounded-lg shadow-xl w-full max-w-2xl p-6 relative">
                <!-- Header -->
                <h3 class="text-xl font-bold mb-4 text-gray-800">Chỉnh sửa NFT</h3>
                <button id="closeModal" class="absolute top-3 right-3 text-gray-400 hover:text-gray-700">
                    <i class="fas fa-times text-lg"></i>
                </button>

                <!-- Form -->
                <form id="editForm" class="space-y-4">
                    <input type="hidden" id="edit_id">

                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Tên NFT</label>
                        <input type="text" id="edit_name" class="w-full border rounded-md px-3 py-2 focus:ring-blue-500 focus:border-blue-500">
                    </div>

                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Mô tả</label>
                        <textarea id="edit_description" rows="3" class="w-full border rounded-md px-3 py-2 focus:ring-blue-500 focus:border-blue-500"></textarea>
                    </div>

                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">URL hình ảnh</label>
                        <input type="text" id="edit_image_url" class="w-full border rounded-md px-3 py-2 focus:ring-blue-500 focus:border-blue-500">
                    </div>

                    <div class="grid grid-cols-2 gap-4">
                        <div>
                            <label class="block text-sm font-medium text-gray-700 mb-1">Giá</label>
                            <input type="number" id="edit_price" class="w-full border rounded-md px-3 py-2 focus:ring-blue-500 focus:border-blue-500">
                        </div>
                        <div>
                            <label class="block text-sm font-medium text-gray-700 mb-1">Loại tiền</label>
                            <select id="edit_currency" class="w-full border rounded-md px-3 py-2 focus:ring-blue-500 focus:border-blue-500">
                                <option value="ETH">ETH</option>
                                <option value="BTC">BTC</option>
                                <option value="USDT">USDT</option>
                                <option value="BNB">BNB</option>
                            </select>
                        </div>
                    </div>

                    <div class="grid grid-cols-2 gap-4">
                        <div>
                            <label class="block text-sm font-medium text-gray-700 mb-1">Trạng thái</label>
                            <select id="edit_status" class="w-full border rounded-md px-3 py-2 focus:ring-blue-500 focus:border-blue-500">
                                <option value="1">Đang bán</option>
                                <option value="0">Không bán</option>
                                <option value="-1">Đã bán</option>
                            </select>
                        </div>
                    </div>

                    <div class="grid grid-cols-2 gap-4">
                        <div>
                            <label class="block text-sm font-medium text-gray-700 mb-1">ID Người tạo</label>
                            <input type="number" id="edit_creator_id"
                                   class="w-full border rounded-md px-3 py-2 focus:ring-blue-500 focus:border-blue-500"
                                   placeholder="Nhập ID người tạo (creator_id)">
                        </div>
                        <div>
                            <label for="edit_category" class="block text-sm font-medium text-gray-700 mb-2">
                                Danh mục
                            </label>
                            <select
                                    id="edit_category"
                                    name="edit_category"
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

                    <div class="flex justify-end mt-6 space-x-3">
                        <button type="button" id="cancelEdit"
                                class="px-4 py-2 bg-gray-200 text-gray-700 rounded-md hover:bg-gray-300">
                            Hủy
                        </button>
                        <button type="submit"
                                class="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700">
                            <i class="fas fa-save mr-2"></i>Lưu thay đổi
                        </button>
                    </div>
                    </div>
                </form>
            </div>
        </div>

    </div>
</div>
<!-- === Script xử lý fetch dữ liệu NFT === -->
<script>
    window.ctx = "<%=request.getContextPath()%>";
</script>
<script type="module" src="<%=request.getContextPath()%>/resources/js/dashboard.js"></script>
</body>
</html>