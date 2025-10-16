async function loadViewerNFTs() {
    try {
        const res = await fetch(`${ctx}/client/nftListJson`);
        if (!res.ok) throw new Error("Không thể tải dữ liệu từ server");
        const data = await res.json();

        if ($.fn.DataTable.isDataTable('#viewerTable')) {
            $('#viewerTable').DataTable().clear().destroy();
        }

        $('#viewerTable').DataTable({
            data: data,
            responsive: true,
            pageLength: 10,
            order: [[0, 'desc']],
            columns: [
                { data: 'id' },
                {
                    data: 'image_url',
                    render: d => `<img src="${d || 'https://via.placeholder.com/80'}" width="80" height="80" class="thumb">`
                },
                { data: 'name' },
                {
                    data: null,
                    render: d => `${d.price} ${d.currency || ''}`
                },
                { data: 'creator_username', defaultContent: 'Ẩn danh' },
                { data: 'category', defaultContent: '-' },
                {
                    data: 'status',
                    render: function (s) {
                        if (s === 1) return '<span style="color:green;font-weight:bold;">Đang bán</span>';
                        if (s === -1) return '<span style="color:gray;">Đã bán</span>';
                        return '<span style="color:orange;">Không bán</span>';
                    }
                },
                {
                    data: 'created_at',
                    render: d => d ? new Date(d).toLocaleDateString('vi-VN') : ''
                },
                {
                    data: null,
                    render: (d, t, r) =>
                        `<button class="btn-view" data-id="${r.id}" style="background:#2563eb;color:#fff;border:none;padding:6px 10px;border-radius:6px;cursor:pointer;">
                                <i class="fa fa-eye"></i> Xem
                            </button>`
                }
            ],
            language: {
                search: "Tìm kiếm:",
                lengthMenu: "Hiển thị _MENU_ bản ghi mỗi trang",
                info: "Hiển thị _START_ đến _END_ của _TOTAL_ bản ghi",
                paginate: {
                    first: "Đầu", last: "Cuối", next: "Tiếp", previous: "Trước"
                }
            }
        });

        setupViewModal(data);
    } catch (err) {
        console.error("Lỗi tải NFT:", err);
        alert("Không thể tải danh sách NFT: " + err.message);
    }
}

function setupViewModal(data) {
    const modal = document.getElementById('viewModal');
    const modalBody = document.getElementById('modalBody');
    const closeBtn = document.querySelector('.close-btn');

    $(document).on('click', '.btn-view', function () {
        const id = $(this).data('id');
        const nft = data.find(n => n.id == id);
        if (!nft) return;

        modalBody.innerHTML = `
                <img src="${nft.image_url || 'https://via.placeholder.com/400'}"
                     alt="${nft.name}" style="width:100%;border-radius:8px;margin-bottom:10px;">
                <p><strong>Tên:</strong> ${nft.name}</p>
                <p><strong>Mô tả:</strong> ${nft.description || '(Không có)'}</p>
                <p><strong>Giá:</strong> ${nft.price} ${nft.currency || ''}</p>
                <p><strong>Người tạo:</strong> ${nft.creator_username || 'Ẩn danh'}</p>
                <p><strong>Danh mục:</strong> ${nft.category || '—'}</p>
                <p><strong>Trạng thái:</strong> ${
            nft.status === 1 ? 'Đang bán' : nft.status === -1 ? 'Đã bán' : 'Không bán'
        }</p>
                <p><strong>Ngày tạo:</strong> ${new Date(nft.created_at).toLocaleString('vi-VN')}</p>
            `;
        modal.style.display = 'flex';
    });

    closeBtn.onclick = () => modal.style.display = 'none';
    window.onclick = e => { if (e.target === modal) modal.style.display = 'none'; };
}

document.addEventListener('DOMContentLoaded', loadViewerNFTs);