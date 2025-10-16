<%--
  Created by IntelliJ IDEA.
  User: pc
  Date: 10/16/2025
  Time: 3:06 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Danh sách NFT</title>
    <link rel="stylesheet" href="https://cdn.datatables.net/1.13.5/css/jquery.dataTables.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
    <script src="https://cdn.datatables.net/1.13.5/js/jquery.dataTables.min.js"></script>
    <style>
        body { font-family: "Segoe UI", sans-serif; background-color: #f7f8fa; padding: 2rem; }
        h2 { text-align: center; margin-bottom: 1rem; color: #333; }
        .nft-container {
            margin: auto; max-width: 1200px; background: #fff;
            padding: 1.5rem; border-radius: 12px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        img.thumb { border-radius: 6px; object-fit: cover; }
        #viewModal {
            display: none; position: fixed; inset: 0;
            background: rgba(0,0,0,0.5); justify-content: center; align-items: center;
            z-index: 100;
        }
        .modal-content {
            background: #fff; padding: 20px; border-radius: 10px;
            max-width: 600px; width: 90%; box-shadow: 0 5px 20px rgba(0,0,0,0.2);
        }
        .modal-header {
            display: flex; justify-content: space-between; align-items: center;
        }
        .modal-header h3 { margin: 0; }
        .close-btn {
            cursor: pointer; color: #999; font-size: 22px;
        }
        .close-btn:hover { color: #333; }
    </style>
</head>
<body>
<div class="nft-container">
    <h2><i class="fa-brands fa-ethereum"></i> Danh sách NFT</h2>
    <table id="viewerTable" class="display nowrap" style="width:100%">
        <thead>
        <tr>
            <th>ID</th>
            <th>Hình ảnh</th>
            <th>Tên</th>
            <th>Giá</th>
            <th>Người tạo</th>
            <th>Danh mục</th>
            <th>Trạng thái</th>
            <th>Ngày tạo</th>
            <th>Hành động</th>
        </tr>
        </thead>
        <tbody></tbody>
    </table>
</div>

<!-- Modal xem chi tiết -->
<div id="viewModal">
    <div class="modal-content">
        <div class="modal-header">
            <h3>Thông tin NFT</h3>
            <span class="close-btn">&times;</span>
        </div>
        <div id="modalBody"></div>
    </div>
</div>

<script>
    window.ctx = "<%=request.getContextPath()%>";
</script>
<script type="module" src="<%=request.getContextPath()%>/resources/js/list.js"></script>
</body>
</html>
