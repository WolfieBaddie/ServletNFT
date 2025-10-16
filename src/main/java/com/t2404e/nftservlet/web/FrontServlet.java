package com.t2404e.nftservlet.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.t2404e.nftservlet.core.*;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Set;

public class FrontServlet extends HttpServlet {
    private RouterRegistry registry;
    private final ObjectMapper mapper = new ObjectMapper();

    // Danh sách prefix các static resource
    private static final Set<String> STATIC_PATHS = Set.of(
            "/resources/", "/static/", "/assets/", "/js/", "/css/", "/img/",
            "/images/", "/fonts/", "/favicon", "/.well-known"
    );

    @Override
    public void init() {
        this.registry = (RouterRegistry) getServletContext().getAttribute("__routerRegistry");
        System.out.println("FrontServlet init(): " + getServletContext().getAttribute("__routerRegistry"));
        if (this.registry == null)
            throw new IllegalStateException("RouterRegistry not initialized");

        mapper.findAndRegisterModules();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String method = req.getMethod();
        String path = req.getRequestURI();
        String ctx = req.getContextPath();

        if (ctx != null && !ctx.isEmpty())
            path = path.substring(ctx.length());
        if (path.length() > 1 && path.endsWith("/"))
            path = path.substring(0, path.length() - 1);
        if (!path.startsWith("/"))
            path = "/" + path;

        // Bỏ qua file tĩnh — để (Tomcat) tự xử lý
        if (isStaticResource(path)) {
            System.out.println("[Static Intercept] " + path);
            serveStaticFile(path, resp);
            return;
        }

        var match = registry.match(method, path);
        if (match.isEmpty()) {
            resp.setStatus(404);
            writeJson(resp, new ErrorResponse("Not Found: " + path));
            return;
        }

        try {
            var def = match.get().def;
            Object result = HandlerInvoker.invoke(def, match.get().pathVars, req, resp);

            // Nếu controller trả về view JSP
            if (def.controller.getClass().isAnnotationPresent(com.t2404e.nftservlet.annotation.Controller.class)
                    && result instanceof String viewName) {

                if (viewName.startsWith("redirect:")) {
                    String redirectUrl = viewName.substring("redirect:".length());
                    resp.sendRedirect(req.getContextPath() + redirectUrl);
                    return;
                }

                String jspPath;
                if (viewName.contains("/") || viewName.contains("\\")) {
                    jspPath = "/WEB-INF" + viewName + (viewName.endsWith(".jsp") ? "" : ".jsp");
                } else {
                    jspPath = "/WEB-INF/views/" + viewName + ".jsp";
                }

                RequestDispatcher rd = req.getRequestDispatcher(jspPath);
                rd.forward(req, resp);
                return;
            }

            // Nếu chưa commit thì trả JSON
            if (!resp.isCommitted()) {
                if (result != null) {
                    writeJson(resp, result);
                } else {
                    resp.setStatus(resp.getStatus() == 200 ? 204 : resp.getStatus());
                }
            }

        } catch (Exception e) {
            resp.setStatus(500);
            writeJson(resp, new ErrorResponse(e.getMessage()));
        }
    }

    /** Kiểm tra xem có phải file static không */
    private boolean isStaticResource(String path) {
        for (String prefix : STATIC_PATHS) {
            if (path.startsWith(prefix)) return true;
        }
        // Ngoài ra bỏ qua luôn các file có phần mở rộng tĩnh
        return path.matches(".*\\.(js|css|png|jpg|jpeg|gif|svg|ico|webp|woff2?|ttf|map)$");
    }

    //Xử lý file tài nguyên tĩnh
    private void serveStaticFile(String path, HttpServletResponse resp) throws IOException {
        String mime = getServletContext().getMimeType(path);
        if (mime == null) mime = "application/octet-stream";
        resp.setContentType(mime);

        try (var in = getServletContext().getResourceAsStream(path);
             var out = resp.getOutputStream()) {
            if (in == null) {
                resp.setStatus(404);
                out.write(("// Not Found: " + path).getBytes());
                return;
            }

            byte[] buf = new byte[4096];
            int len;
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
            }
        }
    }

    /** Ghi JSON response bằng Jackson */
    private void writeJson(HttpServletResponse resp, Object obj) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        mapper.writeValue(resp.getWriter(), obj);
        resp.getWriter().flush();
    }

    /** Định nghĩa nhỏ gọn cho lỗi JSON */
    public static class ErrorResponse {
        public final String error;
        public ErrorResponse(String error) {
            this.error = error;
        }
    }
}
