package com.t2404e.nftservlet.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.t2404e.nftservlet.annotation.*;

import javax.servlet.http.*;
import java.io.BufferedReader;
import java.lang.annotation.Annotation;
import java.lang.reflect.*;
import java.util.*;

public class HandlerInvoker {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static Object invoke(RouterRegistry.RouteDefinition def,
                                Map<String, String> pathVars,
                                HttpServletRequest req,
                                HttpServletResponse resp) throws Exception {
        Method m = def.handler;
        Object target = def.controller;
        Object[] args = resolveParameters(m, pathVars, req, resp);
        Object ret = m.invoke(target, args);

        if (m.isAnnotationPresent(ResponseStatus.class)) {
            resp.setStatus(m.getAnnotation(ResponseStatus.class).value());
        }

        return ret;
    }

    private static Object[] resolveParameters(Method m,
                                              Map<String, String> pathVars,
                                              HttpServletRequest req,
                                              HttpServletResponse resp) throws Exception {
        Parameter[] params = m.getParameters();
        Object[] result = new Object[params.length];

        for (int i = 0; i < params.length; i++) {
            Parameter p = params[i];
            Class<?> t = p.getType();

            if (t.equals(HttpServletRequest.class)) {
                result[i] = req;
                continue;
            }
            if (t.equals(HttpServletResponse.class)) {
                result[i] = resp;
                continue;
            }

            Annotation[] anns = p.getAnnotations();
            Object val = null;

            for (Annotation a : anns) {
                if (a instanceof PathVariable pv) {
                    val = convert(pathVars.get(pv.value()), t);
                    break;
                }
                if (a instanceof RequestParam rp) {
                    String raw = Optional.ofNullable(req.getParameter(rp.value()))
                            .orElse(rp.required() ? null : rp.defaultValue());
                    if (raw == null)
                        throw new IllegalArgumentException("Missing request param: " + rp.value());
                    val = convert(raw, t);
                    break;
                }
            }

            if (val == null) {
                // Nếu là String và có body
                if (t.equals(String.class) && req.getMethod().matches("POST|PUT|PATCH")) {
                    StringBuilder sb = new StringBuilder();
                    String line;
                    try (BufferedReader br = req.getReader()) {
                        while ((line = br.readLine()) != null) sb.append(line);
                    }
                    val = sb.toString();
                }

                // ✅ Nếu là JSON body
                else if (req.getContentType() != null &&
                        req.getContentType().contains("application/json")) {

                    StringBuilder body = new StringBuilder();
                    String line;
                    try (BufferedReader reader = req.getReader()) {
                        while ((line = reader.readLine()) != null)
                            body.append(line);
                    }

                    String json = body.toString();
                    if (json.isBlank()) {
                        result[i] = null;
                        continue;
                    }

                    try {
                        // Nếu là Map thì đọc thành Map<String, Object>
                        if (Map.class.isAssignableFrom(t)) {
                            result[i] = mapper.readValue(json, Map.class);
                        } else {
                            // Nếu là custom class thì map thẳng
                            result[i] = mapper.readValue(json, t);
                        }
                    } catch (Exception e) {
                        throw new RuntimeException("JSON parse error: " + e.getMessage(), e);
                    }
                    continue;
                }
            }

            result[i] = val;
        }

        return result;
    }

    private static Object convert(String raw, Class<?> t) {
        if (raw == null) return null;
        if (t.equals(String.class)) return raw;
        if (t.equals(int.class) || t.equals(Integer.class)) return Integer.parseInt(raw);
        if (t.equals(long.class) || t.equals(Long.class)) return Long.parseLong(raw);
        if (t.equals(boolean.class) || t.equals(Boolean.class)) return Boolean.parseBoolean(raw);
        if (t.equals(double.class) || t.equals(Double.class)) return Double.parseDouble(raw);
        // extend thêm: enums, LocalDate, LocalDateTime, ...
        return raw;
    }
}
