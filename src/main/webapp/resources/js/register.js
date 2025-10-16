const step1 = document.getElementById('form-step-1');
const step2 = document.getElementById('form-step-2');
const btnBack = document.getElementById('btn-back');
const tempData = {};
// Hàm hiển thị toast
function showToast(message, type = 'success') {
    const container = document.getElementById('toast-container');
    const toast = document.createElement('div');

    const base =
        'px-4 py-3 rounded-xl shadow-md text-sm font-medium flex items-center gap-3 transition-opacity duration-300';
    const color =
        type === 'success'
            ? 'bg-green-100 text-green-800 border border-green-200'
            : type === 'error'
                ? 'bg-red-100 text-red-800 border border-red-200'
                : 'bg-gray-100 text-gray-700 border border-gray-200';

    toast.className = `${base} ${color}`;
    toast.innerHTML = `
        ${type === 'success'
        ? '<svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-green-500" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" /></svg>'
        : '<svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-red-500" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" /></svg>'
    }
        <span>${message}</span>
    `;

    container.appendChild(toast);

    // Ẩn sau 3 giây
    setTimeout(() => {
        toast.style.opacity = '0';
        setTimeout(() => toast.remove(), 300);
    }, 3000);
}

// === Step 1 ===
step1.addEventListener('submit', (e) => {
    e.preventDefault();
    Object.assign(tempData, Object.fromEntries(new FormData(step1).entries()));
    step1.classList.add('hidden');
    step2.classList.remove('hidden');
});

// === Step 2 ===
step2.addEventListener('submit', async (e) => {
    e.preventDefault();
    const profileData = Object.fromEntries(new FormData(step2).entries());
    const payload = {
        account: {
            username: tempData.username,
            password: tempData.password,
            confirm_password: tempData.confirm_password,
            email: tempData.email,
        },
        profile: profileData,
    };

    console.log(payload.profile);

    try {
        const res = await fetch(`${window.ctx}/auth/register`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload),
        });

        if (res.ok) {
            const json = await res.json();
            console.log("📥 Server response:", json);
            showToast("Đăng ký thành công!", "success");
            setTimeout(() => {
                window.location.href = `${window.ctx}/auth/login`;
            }, 2000);
        } else {
            const err = await res.text();
            console.error("Server error:", err);
            showToast("Lỗi đăng ký: " + err, "error");
        }
    } catch (ex) {
        showToast("Không thể kết nối server: " + ex.message, "error");
    }
});

btnBack.addEventListener('click', () => {
    step2.classList.add('hidden');
    step1.classList.remove('hidden');
});