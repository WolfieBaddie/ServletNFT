package com.t2404e.nftservlet.web;
import com.t2404e.nftservlet.annotation.*;
import com.t2404e.nftservlet.core.*;
import javax.servlet.*;
public class MiniContextLoaderListener implements ServletContextListener{
    @Override public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        String pkgs = ctx.getInitParameter("mini.basePackages");
        if (pkgs == null || pkgs.isBlank()) throw new IllegalStateException("Missing context-param 'mini.basePackages'");


        String[] base = pkgs.split(",");
        MiniApplicationContext app = new MiniApplicationContext(base);
        RouterRegistry registry = new RouterRegistry();


        for (Object bean : app.getAllBeans()) {
            Class<?> c = bean.getClass();
            if (c.isAnnotationPresent(Controller.class) || c.isAnnotationPresent(RestController.class)) {
                registry.registerController(bean);
            }
        }
        ctx.setAttribute("__appContext", app);
        ctx.setAttribute("__routerRegistry", registry);
        System.out.println("RouterRegistry registered successfully");
    }


    @Override public void contextDestroyed(ServletContextEvent sce) { }
}
