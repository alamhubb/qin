package com.qin.runtime.core;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.function.support.RouterFunctionMapping;

import java.util.Collections;
import java.util.Enumeration;

/** One replaceable MVC application inside the long-lived Tomcat server. */
final class QinSpringMvcApplication implements AutoCloseable {
    private final AnnotationConfigWebApplicationContext context;
    private final DispatcherServlet dispatcher;

    QinSpringMvcApplication(QinHttpApp app, QinSpringMvcHost host,
                            ApplicationContext parent, ServletContext servletContext) throws Exception {
        context = new AnnotationConfigWebApplicationContext();
        context.setParent(parent);
        context.setServletContext(servletContext);
        context.setClassLoader(app.springComponents().isEmpty() ? QinHttpApp.class.getClassLoader()
                : app.springComponents().getFirst().getClassLoader());
        context.register(MvcConfiguration.class);
        context.addBeanFactoryPostProcessor(beanFactory -> {
            beanFactory.registerSingleton("qinRoutes", app.springRoutes());
            RootBeanDefinition frontendMapping = new RootBeanDefinition(RouterFunctionMapping.class, () -> {
                RouterFunctionMapping mapping = new RouterFunctionMapping(host.frontendRoutes(app));
                mapping.setOrder(Integer.MAX_VALUE - 1);
                return mapping;
            });
            ((BeanDefinitionRegistry) beanFactory).registerBeanDefinition("qinFrontendMapping", frontendMapping);
        });
        for (Class<?> component : app.springComponents()) {
            context.register(component);
        }
        dispatcher = new DispatcherServlet(context);
        try {
            dispatcher.init(new ServletConfig() {
                public String getServletName() { return "qinMvc"; }
                public ServletContext getServletContext() { return servletContext; }
                public String getInitParameter(String name) { return null; }
                public Enumeration<String> getInitParameterNames() { return Collections.emptyEnumeration(); }
            });
        } catch (Exception | Error failure) {
            context.close();
            throw failure;
        }
    }

    void service(HttpServletRequest request, HttpServletResponse response) throws Exception {
        dispatcher.service(request, response);
    }

    @Override
    public void close() {
        dispatcher.destroy();
        context.close();
    }

    @Configuration(proxyBeanMethods = false)
    @EnableWebMvc
    static class MvcConfiguration {
    }
}
