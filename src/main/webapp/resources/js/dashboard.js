document.addEventListener('DOMContentLoaded', async function () {
    const nftGrid = document.getElementById('nftGrid');
    const btnReload = document.getElementById('btnReload');

    // === Fetch NFT data ===
    async function fetchNftData() {
        try {
            const res = await fetch(`${ctx}/admin/nftListJson`);
            const text = await res.text();
            console.log("Response raw:", text);
            return JSON.parse(text);
        } catch (err) {
            console.error("Fetch error:", err);
            nftGrid.innerHTML = `<div class="col-span-full text-center text-red-500">
                Lỗi tải dữ liệu: ${err.message}
            </div>`;
            return [];
        }
    }

    // === Create NFT Card ===
    function createNFTCard(nft) {
        let statusLabel, statusColor;
        if (nft.status === 1 || nft.status === "Đang bán") {
            statusLabel = "Đang bán"; statusColor = "bg-green-100 text-green-800";
        } else if (nft.status === -1 || nft.status === "Đã bán") {
            statusLabel = "Đã bán"; statusColor = "bg-gray-100 text-gray-800";
        } else {
            statusLabel = "Không bán"; statusColor = "bg-yellow-100 text-yellow-800";
        }

        return `
        <div class="bg-white rounded-lg shadow-md overflow-hidden hover:shadow-lg transition duration-200">
            <img src="${nft.image_url || 'https://via.placeholder.com/300'}"
                 alt="${nft.name}" class="w-full h-48 object-cover" loading="lazy">
            <div class="p-4">
                <h4 class="font-semibold text-gray-800 mb-1">${nft.name}</h4>
                <p class="text-sm text-gray-600 mb-2">${nft.description || ''}</p>

                <div class="text-xs text-gray-500 mb-2">
                    <i class="fas fa-user mr-1"></i> <b>${nft.creator_username || 'Ẩn danh'}</b><br>
                    <i class="fas fa-wallet mr-1"></i> 
                    <span class="break-all text-gray-700">${nft.creator_wallet || 'Chưa có ví'}</span>
                </div>

                <div class="flex justify-between items-center mb-3">
                    <span class="text-lg font-bold text-blue-600">${nft.price} ${nft.currency || ''}</span>
                    <span class="px-2 py-1 rounded-full text-xs font-medium ${statusColor}">${statusLabel}</span>
                </div>

                <div class="flex justify-between text-sm text-gray-500 mb-1">
                    <span>ID: ${nft.id}</span>
                    <span>${new Date(nft.created_at || nft.created_date).toLocaleDateString('vi-VN')}</span>
                </div>

                <div class="border-t border-gray-200 pt-3 flex justify-between">
                    <button class="flex-1 bg-blue-500 hover:bg-blue-600 text-white py-2 rounded transition duration-200">
                        <i class="fas fa-shopping-cart mr-1"></i> Mua
                    </button>
                    <button class="w-10 h-10 border border-gray-300 hover:bg-gray-50 rounded transition duration-200 ml-2">
                        <i class="fas fa-heart"></i>
                    </button>
                </div>
            </div>
        </div>`;
    }

    // === Initialize DataTable ===
    function initDataTable(data) {
        if ($.fn.DataTable.isDataTable('#nftTable')) {
            $('#nftTable').DataTable().clear().rows.add(data).draw();
            return;
        }

        $('#nftTable').DataTable({
            data: data,
            destroy: true,
            autoWidth: false,
            responsive: true,
            columns: [
                { data: 'id' },
                {
                    data: 'image_url',
                    render: d => `<img src="${d || 'https://via.placeholder.com/100'}" 
                        class="w-12 h-12 rounded object-cover">`
                },
                { data: 'name' },
                { data: 'description' },
                {
                    data: null,
                    render: d => `${d.price} ${d.currency || ''}`
                },
                {
                    data: 'creator_username',
                    render: d => `<span class="font-medium text-gray-800">${d || 'Ẩn danh'}</span>`
                },
                {
                    data: 'creator_wallet',
                    render: d => `<code class="text-gray-700 text-xs break-all">${d || '—'}</code>`
                },
                {
                    data: 'status',
                    render: function (data) {
                        let colorClass = "";
                        let label = "";
                        if (data === 1 || data === "Đang bán") {
                            colorClass = "bg-green-100 text-green-800"; label = "Đang bán";
                        } else if (data === -1 || data === "Đã bán") {
                            colorClass = "bg-gray-100 text-gray-800"; label = "Đã bán";
                        } else {
                            colorClass = "bg-yellow-100 text-yellow-800"; label = "Không bán";
                        }
                        return `<span class="px-2 py-1 rounded-full text-xs font-medium ${colorClass}">${label}</span>`;
                    }
                },
                {
                    data: 'created_at',
                    render: d => new Date(d).toLocaleDateString('vi-VN')
                },
                {
                    data: null,
                    render: (data, type, row) => `
                        <div class="flex space-x-2 justify-center">
                            <button class="btn-edit text-blue-600 hover:text-blue-900" data-id="${row.id}">
                                <i class="fas fa-edit"></i>
                            </button>
                            <button class="btn-delete text-red-600 hover:text-red-900" data-id="${row.id}">
                                <i class="fas fa-trash"></i>
                            </button>
                            <button class="btn-view text-gray-600 hover:text-gray-900" data-id="${row.id}">
                                <i class="fas fa-eye"></i>
                            </button>
                        </div>`
                }
            ],
            order: [[0, 'desc']],
            language: {
                search: "Tìm kiếm:",
                lengthMenu: "Hiển thị _MENU_ bản ghi",
                info: "Hiển thị _START_ đến _END_ của _TOTAL_ bản ghi",
                paginate: {
                    first: "Đầu",
                    last: "Cuối",
                    next: "Tiếp",
                    previous: "Trước"
                }
            }
        });
    }

    // === Setup Edit Popup ===
    function setupEditPopup() {
        const modal = document.getElementById('editModal');
        const closeModal = document.getElementById('closeModal');
        const cancelEdit = document.getElementById('cancelEdit');
        const editForm = document.getElementById('editForm');

        // === Mở popup khi bấm nút Edit ===
        $('#nftTable').on('click', '.btn-edit', function () {
            const rowData = $('#nftTable').DataTable().row($(this).parents('tr')).data();

            document.getElementById('edit_id').value = rowData.id;
            document.getElementById('edit_name').value = rowData.name;
            document.getElementById('edit_description').value = rowData.description || '';
            document.getElementById('edit_image_url').value = rowData.image_url || '';
            document.getElementById('edit_price').value = rowData.price || 0;
            document.getElementById('edit_currency').value = rowData.currency || 'ETH';
            document.getElementById('edit_status').value = rowData.status;
            document.getElementById('edit_category').value = rowData.category || '';
            document.getElementById('edit_creator_id').value = rowData.creator_id ;

            modal.classList.remove('hidden');
            modal.classList.add('flex');
        });

        // === Đóng popup ===
        [closeModal, cancelEdit].forEach(btn => btn.addEventListener('click', () => {
            modal.classList.add('hidden');
        }));

        // === Submit form ===
        editForm.addEventListener('submit', async function (e) {
            e.preventDefault();
            const updatedNFT = {
                id: document.getElementById('edit_id').value,
                name: document.getElementById('edit_name').value,
                description: document.getElementById('edit_description').value,
                image_url: document.getElementById('edit_image_url').value,
                price: parseFloat(document.getElementById('edit_price').value),
                currency: document.getElementById('edit_currency').value,
                status: parseInt(document.getElementById('edit_status').value),
                category: document.getElementById('edit_category').value,
                creator_id: parseInt(document.getElementById('edit_creator_id').value)
            };

            try {
                const res = await fetch(`${ctx}/admin/updateNft`, {
                    method: 'PUT',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(updatedNFT)
                });

                if (!res.ok) throw new Error("Cập nhật thất bại");
                alert("Đã cập nhật NFT thành công!");
                modal.classList.add('hidden');
                await loadNFTs();
            } catch (err) {
                alert("Lỗi: " + err.message);
            }
        });
    }

    // === Setup Soft Delete ===
    function setupSoftDelete() {
        $('#nftTable').on('click', '.btn-delete', async function () {
            const nftId = $(this).data('id');

            if (!confirm(`Bạn có chắc chắn muốn xóa mềm NFT ID=${nftId}?`)) {
                return;
            }

            try {
                const res = await fetch(`${ctx}/admin/softDeleteNft`, {
                    method: 'PUT',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ id: nftId })
                });

                // Không cần parse JSON
                console.log("[DEBUG] softDelete status:", res.status);

                if (res.ok) {
                    alert("Đã xóa mềm NFT thành công!");
                    await loadNFTs(); // reload lại danh sách
                } else {
                    alert("Xóa mềm thất bại! Mã lỗi: " + res.status);
                }
            } catch (err) {
                console.error("Soft delete error:", err);
                alert("Lỗi khi xóa mềm: " + err.message);
            }
        });
    }



    // === Load Data ===
    async function loadNFTs() {
        nftGrid.innerHTML = `<div class="col-span-full text-center text-gray-400">Đang tải dữ liệu...</div>`;
        const nftData = await fetchNftData();

        if (nftData.length === 0) {
            nftGrid.innerHTML = `<div class="col-span-full text-center text-gray-400">Không có NFT nào</div>`;
            return;
        }

        nftGrid.innerHTML = nftData.map(nft => createNFTCard(nft)).join('');
        initDataTable(nftData);
        setupEditPopup();
        setupSoftDelete();
    }

    if (btnReload) {
        btnReload.addEventListener('click', async () => await loadNFTs());
    }

    await loadNFTs();
});
