package com.t2404e.nftservlet.core;
import com.t2404e.nftservlet.annotation.*;
import javax.servlet.http.*;
import java.lang.reflect.*;
import java.net.URL;
import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.*;

public final class RouterRegistry {
    private final Map<RouteKey, RouteDefinition> routes = new LinkedHashMap<>();

    public void registerController(Object controller) {
        Class<?> clazz = controller.getClass();
        String base = "/";
        if (clazz.isAnnotationPresent(RequestMapping.class)) {
            base = normalizePath(clazz.getAnnotation(RequestMapping.class).value());
        }
        for (Method m : clazz.getDeclaredMethods()) {
            RouteInfo info = extractRouteInfo(base, m);
            if (info == null) continue;
            RouteDefinition def = new RouteDefinition(info.httpMethod, info.pattern, info.varNames, controller, m);
            routes.put(new RouteKey(info.httpMethod, info.pattern.pattern()), def);
        }
    }

        public Optional<RouteMatch> match(String httpMethod, String path) {
            if (path != null) {
                path = path.trim();
                if (path.length() > 1 && path.endsWith("/"))
                    path = path.substring(0, path.length() - 1);
                if (!path.startsWith("/"))
                    path = "/" + path;
                // Nếu người dùng gõ // hoặc ///, hợp nhất lại
                while (path.contains("//"))
                    path = path.replace("//", "/");
            }
            httpMethod = httpMethod.toUpperCase(Locale.ROOT);
            for (Map.Entry<RouteKey, RouteDefinition> e : routes.entrySet()) {
                RouteDefinition def = e.getValue();
                if (!def.httpMethod.equals(httpMethod)) continue;
                Matcher matcher = def.pattern.matcher(path);
                if (matcher.matches()) {
                    Map<String,String> pathVars = new HashMap<>();
                    for (int i = 0; i < def.varNames.size(); i++) {
                        pathVars.put(def.varNames.get(i), decode(matcher.group(i+1)));
                    }
                    return Optional.of(new RouteMatch(def, pathVars));
                }
            }
            System.out.println("[Router] Matching: " + httpMethod + " " + path);
            for (var e : routes.entrySet()) {
                System.out.println("   Candidate: " + e.getValue().httpMethod + " " + e.getValue().pattern);
            }
            return Optional.empty();
        }

    private static String decode(String s) {
        try { return java.net.URLDecoder.decode(s, java.nio.charset.StandardCharsets.UTF_8.name()); }
        catch (UnsupportedEncodingException e) { return s; }
    }

    private static RouteInfo extractRouteInfo(String base, Method m) {
        String method = null; String path = null;
        if (m.isAnnotationPresent(GetMapping.class)) { method = "GET"; path = m.getAnnotation(GetMapping.class).value(); }
        else if (m.isAnnotationPresent(PostMapping.class)) { method = "POST"; path = m.getAnnotation(PostMapping.class).value(); }
        else if (m.isAnnotationPresent(PutMapping.class)) { method = "PUT"; path = m.getAnnotation(PutMapping.class).value(); }
        else if (m.isAnnotationPresent(DeleteMapping.class)) { method = "DELETE"; path = m.getAnnotation(DeleteMapping.class).value(); }
        else if (m.isAnnotationPresent(RequestMapping.class)) {
            RequestMapping rm = m.getAnnotation(RequestMapping.class);
            path = rm.value();
            method = rm.method().isEmpty() ? "GET" : rm.method().toUpperCase(Locale.ROOT);
        }
        if (method == null || path == null) return null;
        String full = normalizePath(base) + normalizePath(path);
        List<String> varNames = new ArrayList<>();
        Pattern p = compilePathPattern(full, varNames);
        return new RouteInfo(method, p, varNames);
    }

    private static String normalizePath(String p) {
        if (p == null || p.isBlank()) return "/";
        String s = p.trim();
        if (!s.startsWith("/")) s = "/" + s;
        if (s.endsWith("/") && s.length() > 1) s = s.substring(0, s.length()-1);
        return s;
    }

    private static Pattern compilePathPattern(String templ, List<String> varNames) {
        // e.g. /users/{id}/orders/{orderId}
        StringBuilder sb = new StringBuilder();
        sb.append("^");
        int i = 0;
        while (i < templ.length()) {
            char c = templ.charAt(i);
            if (c == '{') {
                int j = templ.indexOf('}', i);
                String var = templ.substring(i+1, j);
                varNames.add(var);
                sb.append("([^/]+)");
                i = j + 1;
            } else {
                if (".[]{}()+-*^$|\\".indexOf(c) >= 0) sb.append('\\');
                sb.append(c);
                i++;
            }
        }if (sb.charAt(sb.length() - 1) == '/') {
            sb.setLength(sb.length() - 1);
        }
        sb.append("/?$");
        return Pattern.compile(sb.toString());

    }

    // Support classes
    private record RouteKey(String method, String regex) { }
    public static final class RouteDefinition {
        public final String httpMethod;
        public final Pattern pattern;
        public final List<String> varNames;
        public final Object controller;
        public final Method handler;
        RouteDefinition(String m, Pattern p, List<String> v, Object c, Method h) {
            this.httpMethod = m; this.pattern = p; this.varNames = v; this.controller = c; this.handler = h;
        }
    }
    public static final class RouteMatch {
        public final RouteDefinition def; public final Map<String,String> pathVars;
        public RouteMatch(RouteDefinition d, Map<String,String> pv) { this.def = d; this.pathVars = pv; }
    }
    private static final class RouteInfo { final String httpMethod; final Pattern pattern; final List<String> varNames; RouteInfo(String m, Pattern p, List<String> v){httpMethod=m;pattern=p;varNames=v;} }
}
