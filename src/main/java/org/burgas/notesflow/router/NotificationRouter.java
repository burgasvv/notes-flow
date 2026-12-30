package org.burgas.notesflow.router;

import org.burgas.notesflow.filter.NotificationFilter;
import org.burgas.notesflow.handler.ExceptionHandler;
import org.burgas.notesflow.handler.NotificationHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class NotificationRouter {

    @Bean
    public RouterFunction<ServerResponse> notificationRoutes(
            NotificationHandler notificationHandler, ExceptionHandler exceptionHandler, NotificationFilter notificationFilter
    ) {
        return RouterFunctions.route().path(
                "/api/v1/notifications", builder -> builder
                        .filter(notificationFilter)
                        .GET("", notificationHandler::getNotifications)
                        .GET("/by-id", notificationHandler::getNotificationById)
                        .PUT("/read", notificationHandler::markAsRead)
                        .PUT("/read-all", notificationHandler::markAllAsRead)
                        .onError(Throwable.class, exceptionHandler::throwException)
                        .build()
        ).build();
    }
}
