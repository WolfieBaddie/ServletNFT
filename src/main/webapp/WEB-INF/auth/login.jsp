<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>NFT Login</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <style>
        body {
            background: radial-gradient(circle at 20% 20%, #eef2f9 0%, #dce2f0 60%, #cbd3e0 100%);
            background-attachment: fixed;
            font-family: 'Inter', system-ui, sans-serif;
        }

        main {
            background: rgba(255, 255, 255, 0.65);
            border: 1px solid rgba(255, 255, 255, 0.8);
            backdrop-filter: blur(24px) saturate(160%);
            -webkit-backdrop-filter: blur(24px) saturate(160%);
            box-shadow:
                    0 16px 40px rgba(0, 0, 0, 0.08),
                    inset 0 1px 1px rgba(255, 255, 255, 0.5);
            transition: all 0.3s ease;
        }

        main:hover {
            box-shadow:
                    0 18px 44px rgba(0, 0, 0, 0.1),
                    inset 0 1px 1px rgba(255, 255, 255, 0.65);
        }

        input {
            background: linear-gradient(180deg, #ffffff 0%, #f7f8fa 100%);
            border: 1px solid rgba(226, 232, 240, 0.9);
            transition: all 0.25s ease;
            box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.03);
        }

        input:focus {
            background: linear-gradient(180deg, #ffffff 0%, #eef2ff 100%);
            border-color: #6366f1;
            box-shadow: 0 0 0 4px rgba(99, 102, 241, 0.12);
        }

        button[type="submit"] {
            background: linear-gradient(90deg, #3b82f6 0%, #6366f1 100%);
            box-shadow:
                    inset 0 1px 0 rgba(255, 255, 255, 0.5),
                    0 3px 10px rgba(99, 102, 241, 0.3);
            transition: all 0.25s ease;
        }

        button[type="submit"]:hover {
            background: linear-gradient(90deg, #2563eb 0%, #4f46e5 100%);
            box-shadow:
                    inset 0 1px 0 rgba(255, 255, 255, 0.6),
                    0 5px 14px rgba(99, 102, 241, 0.4);
            transform: translateY(-1px);
        }

        .social-btn {
            background: linear-gradient(180deg, #ffffff 0%, #f4f5f8 100%);
            border: 1px solid rgba(229, 231, 235, 0.9);
            box-shadow: 0 2px 4px rgba(0,0,0,0.04);
            transition: all 0.2s ease;
        }

        .social-btn:hover {
            background: linear-gradient(180deg, #fdfdfd 0%, #f0f1f5 100%);
            box-shadow: 0 3px 6px rgba(0,0,0,0.08);
        }
    </style>
</head>

<body class="min-h-screen flex items-center justify-center text-gray-800">
<main class="w-full max-w-md rounded-2xl p-10 transition">
    <form id="login-form" method="POST" action="${pageContext.request.contextPath}/auth/login" class="space-y-6">
        <div class="text-center mb-2">
            <h2 class="text-3xl font-semibold text-gray-900">Welcome back</h2>
            <p class="text-sm text-gray-500">Sign in to your account</p>
        </div>

        <div class="space-y-4">
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Username</label>
                <input name="username" type="text" class="w-full rounded-xl px-3.5 py-2.5 placeholder-gray-400" placeholder="yourusername" />
            </div>

            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Password</label>
                <input name="password" type="password" class="w-full rounded-xl px-3.5 py-2.5 placeholder-gray-400" placeholder="" />
            </div>
        </div>

        <div class="flex items-center justify-between pt-2">
            <div class="flex items-center gap-2 text-xs text-gray-600">
                <input id="remember" type="checkbox" name="remember" class="accent-blue-600 h-4 w-4 rounded" />
                <label for="remember">Remember me</label>
            </div>
            <a href="#" class="text-xs text-blue-600 hover:underline">Forgot password?</a>
        </div>

        <button type="submit" class="w-full text-white rounded-xl py-2.5 font-semibold shadow-sm hover:shadow-md transition">
            Sign in
        </button>

        <div class="flex items-center justify-center gap-3 py-3 text-sm text-gray-400">
            <div class="h-px flex-1 bg-gray-200"></div>
            <span>Or continue with</span>
            <div class="h-px flex-1 bg-gray-200"></div>
        </div>

        <div class="flex justify-center gap-4">
            <button type="button" class="social-btn flex items-center gap-2 rounded-lg px-5 py-2.5">
                <img src="https://cdn-icons-png.flaticon.com/512/179/179309.png" class="h-4 w-4" />
                <span class="text-sm font-medium">Apple</span>
            </button>
            <button type="button" class="social-btn flex items-center gap-2 rounded-lg px-5 py-2.5">
                <img src="https://cdn-icons-png.flaticon.com/512/281/281764.png" class="h-4 w-4" />
                <span class="text-sm font-medium">Google</span>
            </button>
        </div>

        <p class="text-center text-sm text-gray-500 pt-4">
            Don’t have an account?
            <a href="<%request.getContextPath();%>/auth/register" class="text-blue-600 hover:underline font-medium">Register now</a>
        </p>

        <p id="error-msg" class="hidden text-xs text-red-500 text-center pt-2"></p>
    </form>
</main>

<%--<script>--%>
<%--    const form = document.getElementById('login-form');--%>
<%--    const errMsg = document.getElementById('error-msg');--%>

<%--    form.addEventListener('submit', async (e) => {--%>
<%--        e.preventDefault();--%>
<%--        errMsg.classList.add('hidden');--%>

<%--        const formData = new FormData(form);--%>
<%--        const response = await fetch(form.action, { method: 'POST', body: formData });--%>

<%--        if (response.ok) {--%>
<%--            const result = await response.json().catch(() => ({}));--%>
<%--            if (result.ok) {--%>
<%--                window.location.href = '/dashboard';--%>
<%--            } else {--%>
<%--                errMsg.textContent = result.error || 'Invalid credentials.';--%>
<%--                errMsg.classList.remove('hidden');--%>
<%--            }--%>
<%--        } else {--%>
<%--            errMsg.textContent = 'Login failed. Please check your credentials.';--%>
<%--            errMsg.classList.remove('hidden');--%>
<%--        }--%>
<%--    });--%>
<%--</script>--%>
</body>
</html>
