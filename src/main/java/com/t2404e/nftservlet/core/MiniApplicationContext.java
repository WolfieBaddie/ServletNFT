package com.t2404e.nftservlet.core;
import com.t2404e.nftservlet.annotation.*;
import java.io.*;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MiniApplicationContext {
    private final Map<Class<?>, Object> singletons = new ConcurrentHashMap<>();
    private final Set<Class<?>> candidates = new HashSet<>();

    public MiniApplicationContext(String... basePackages) {
        for (String p : basePackages) scanPackage(p.trim());
        instantiateCandidates();
        performInjection();
    }

    public <T> T getBean(Class<T> type) { return type.cast(singletons.get(type)); }
    public Collection<Object> getAllBeans() { return singletons.values(); }

    private void scanPackage(String basePackage) {
        String path = basePackage.replace('.', '/');
        try {
            Enumeration<URL> resources = Thread.currentThread().getContextClassLoader().getResources(path);
            while (resources.hasMoreElements()) {
                URL url = resources.nextElement();
                if (url.getProtocol().equals("file")) scanDirectory(basePackage, new File(url.toURI()));
                // JAR scanning can be added if needed.
            }
        } catch (Exception e) { throw new RuntimeException("Scan failed for " + basePackage, e); }
    }

    private void scanDirectory(String basePackage, File dir) {
        File[] files = dir.listFiles(); if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) scanDirectory(basePackage + "." + f.getName(), f);
            else if (f.getName().endsWith(".class")) {
                String className = basePackage + '.' + f.getName().substring(0, f.getName().length()-6);
                try {
                    Class<?> c = Class.forName(className);
                    if (isComponent(c)) candidates.add(c);
                } catch (ClassNotFoundException ignored) {}
            }
        }
    }

    private boolean isComponent(Class<?> c) {
        return c.isAnnotationPresent(Component.class) ||
                c.isAnnotationPresent(Service.class) ||
                c.isAnnotationPresent(Controller.class) ||
                c.isAnnotationPresent(RestController.class);
    }

    private void instantiateCandidates() {
        for (Class<?> c : candidates) {
            try {
                Constructor<?> ctor = Arrays.stream(c.getDeclaredConstructors())
                        .min(Comparator.comparingInt(Constructor::getParameterCount)).orElseThrow();
                ctor.setAccessible(true);
                Object[] args = Arrays.stream(ctor.getParameterTypes())
                        .map(this::resolveDependencyOrNull).toArray();
                Object instance = ctor.newInstance(args);
                singletons.put(c, instance);
            } catch (Exception e) {
                throw new RuntimeException("Failed to instantiate bean: " + c.getName(), e);
            }
        }
    }

    private Object resolveDependencyOrNull(Class<?> t) { return singletons.get(t); }

    private void performInjection() {
        for (Object bean : singletons.values()) {
            for (Field f : bean.getClass().getDeclaredFields()) {
                if (f.isAnnotationPresent(Autowired.class)) {
                    Object dep = singletons.get(f.getType());
                    if (dep == null) throw new RuntimeException("Unsatisfied dependency: " + f.getType());
                    f.setAccessible(true);
                    try { f.set(bean, dep); } catch (IllegalAccessException e) { throw new RuntimeException(e); }
                }
            }
        }
    }
}
