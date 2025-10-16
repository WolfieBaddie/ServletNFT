<%@ page import="java.util.HashMap" %><%
    HashMap<String, String> errors = new HashMap<>();
    if(request.getAttribute("errors")!=null){
        errors = (HashMap<String, String>) request.getAttribute("errors");
    }
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>NFT Register</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <style>
        /* Subtle gradient + light bloom background */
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

        input, textarea, select {
            background: linear-gradient(180deg, #ffffff 0%, #f7f8fa 100%);
            border: 1px solid rgba(226, 232, 240, 0.9);
            transition: all 0.25s ease;
            box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.03);
        }

        input:focus, textarea:focus, select:focus {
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

        input, textarea, select {
            background: linear-gradient(180deg, #ffffff 0%, #f7f8fa 100%);
            border: 1px solid rgba(226, 232, 240, 0.9);
            transition: all 0.25s ease;
            box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.03);
        }

        input:focus, textarea:focus, select:focus {
            background: linear-gradient(180deg, #ffffff 0%, #eef2ff 100%);
            border-color: #6366f1; /* Indigo-500 */
            box-shadow:
                    0 0 0 4px rgba(99, 102, 241, 0.12),  /* outer glow */
                    inset 0 0 2px rgba(99, 102, 241, 0.1); /* inner subtle glow */
            outline: none;
            transform: translateY(-1px);
        }

        .msg-error {
            color:red;
        }

    </style>
</head>

<body class="min-h-screen flex items-center justify-center text-gray-800">
<main class="w-full max-w-2xl rounded-2xl p-10 transition">
    <!-- STEP 1 -->
    <form id="form-step-1" method="POST" action="<%=request.getContextPath()%>/auth/register" class="space-y-6 transition-all duration-500">
        <div class="text-center mb-2">
            <h2 class="text-3xl font-semibold text-gray-900">Create your account</h2>
            <p class="text-sm text-gray-500">All fields are required.</p>
        </div>

        <div class="space-y-4">
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Username</label>
                <input name="username" type="text" class="w-full rounded-xl px-3.5 py-2.5 placeholder-gray-400" placeholder="yourusername" required/>
            </div>

            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Password</label>
                <input name="password" type="password" class="w-full rounded-xl px-3.5 py-2.5 placeholder-gray-400" placeholder="" required/>
            </div>

            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Confirm Password</label>
                <input name="confirm_password" type="password" class="w-full rounded-xl px-3.5 py-2.5 placeholder-gray-400" placeholder="" required/>
            </div>

            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Email</label>
                <input name="email" type="email" class="w-full rounded-xl px-3.5 py-2.5 placeholder-gray-400" placeholder="you@example.com" required/>
            </div>
        </div>

        <div class="flex items-center gap-2 pt-2">
            <input id="tos" type="checkbox" name="tos" class="accent-blue-600 h-4 w-4 rounded" />
            <label for="tos" class="text-sm text-gray-700">I agree to <a href="#" class="text-blue-600 hover:underline">Terms</a> and <a href="#" class="text-blue-600 hover:underline">Privacy</a>.</label>
        </div>

        <button type="submit" class="w-full text-white rounded-xl py-2.5 font-semibold shadow-sm hover:shadow-md transition">
            Continue
        </button>

        <div class="flex items-center justify-center gap-3 py-3 text-sm text-gray-400">
            <div class="h-px flex-1 bg-gray-200"></div>
            <span>Or register with</span>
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
    </form>

    <!-- STEP 2 -->
    <form id="form-step-2" method="POST" action="/auth/register" class="space-y-6 hidden transition-all duration-500">
        <div class="text-center mb-2">
            <h2 class="text-3xl font-semibold text-gray-900">Profile details</h2>
            <p class="text-sm text-gray-500">Optional fields can be left blank.</p>
        </div>

        <div class="space-y-4">
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Display name</label>
                <input name="display_name" type="text" class="w-full rounded-xl px-3.5 py-2.5 placeholder-gray-400" placeholder="Display name" />
            </div>

            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Bio</label>
                <textarea name="bio" rows="3" class="w-full rounded-xl px-3.5 py-2.5 placeholder-gray-400" placeholder="Tell people about yourself (optional)"></textarea>
            </div>

            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Location</label>
                    <input name="location" type="text" class="w-full rounded-xl px-3.5 py-2.5 placeholder-gray-400" placeholder="City, Country" />
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Website URL</label>
                    <input name="website_url" type="text" class="w-full rounded-xl px-3.5 py-2.5 placeholder-gray-400" placeholder="https://example.com" />
                </div>
            </div>

            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Social links</label>
                    <input name="social_links" type="text" class="w-full rounded-xl px-3.5 py-2.5 placeholder-gray-400" placeholder="https://x.com/you, https://t.me/you" />
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Wallet address</label>
                    <input name="wallet_address" type="text" class="w-full rounded-xl px-3.5 py-2.5 placeholder-gray-400" placeholder="0x..." />
                    <%if(errors.containsKey("wallet_address")){%>
                    <span class="msg-error">
                    <%= errors.get("wallet_address")%>
                    </span>
                    <%}%>
                </div>
            </div>

            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Account type</label>
                <div class="relative group">
                    <select
                            name="role_id" id="role_id"
                            class="w-full appearance-none rounded-xl px-4 py-3 pr-10 bg-gradient-to-b from-white to-gray-50
             border border-gray-200 text-gray-700 font-medium shadow-sm
             hover:border-indigo-400 hover:ring-2 hover:ring-indigo-50
             focus:outline-none focus:ring-4 focus:ring-indigo-100 focus:border-indigo-500
             transition-all duration-200"
                    >
                        <option disabled selected class="text-gray-400">Select your account type</option>
                        <option value="2" class="py-2 font-medium">Creator</option>
                        <option value="3" class="py-2 font-medium">Viewer</option>
                    </select>

                    <!-- Custom arrow -->
                    <div class="pointer-events-none absolute inset-y-0 right-3 flex items-center text-gray-400 group-hover:text-indigo-500 transition-colors">
                        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
                        </svg>
                    </div>
                </div>
                <p class="text-xs text-gray-400 mt-1">Choose your preferred role on the platform.</p>
            </div>
        </div>

        <div class="flex justify-between pt-3">
            <button type="button" id="btn-back" class="px-4 py-2 border border-gray-300 text-gray-700 rounded-lg hover:bg-gray-100 transition">Back</button>
            <button type="submit" class="px-6 py-2 text-white rounded-lg font-semibold shadow-sm hover:shadow-md transition">Create account</button>
        </div>
    </form>
</main>
<div id="toast-container"
     class="fixed top-5 left-1/2 -translate-x-1/2 z-50 space-y-3 flex flex-col items-center"></div>
<script>
    window.ctx = "<%=request.getContextPath()%>";
</script>
<script type="module" src="<%=request.getContextPath()%>/resources/js/register.js"></script>
</body>
</html>
`