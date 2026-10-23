package com.bgroceries.mapping.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.mock.web.MockServletContext;
import org.springframework.stereotype.Controller;
import org.springframework.web.context.support.StaticWebApplicationContext;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import static org.junit.jupiter.api.Assertions.*;

class ControllerMappingsTest {
    @Test
    void allControllersRegisterWithoutConflictingRoutes() {
        // Inspect every controller together without needing a running database.
        var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(Controller.class));
        try (var context = new StaticWebApplicationContext()) {
            context.setServletContext(new MockServletContext());
            for (var definition : scanner.findCandidateComponents("com.bgroceries.mapping.controller")) {
                ((AbstractBeanDefinition) definition).setLazyInit(true);
                context.registerBeanDefinition(definition.getBeanClassName(), definition);
            }
            var mappings = new RequestMappingHandlerMapping();
            mappings.setApplicationContext(context);
            assertDoesNotThrow(mappings::afterPropertiesSet);
            assertTrue(mappings.getHandlerMethods().values().stream().anyMatch(handler ->
                    handler.getBeanType() == AdminReceiveDocumentController.class));
            assertTrue(mappings.getHandlerMethods().values().stream().anyMatch(handler ->
                    handler.getBeanType() == AdminIssueDocumentController.class));
        }
    }
}
