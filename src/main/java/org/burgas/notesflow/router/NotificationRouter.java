package org.burgas.notesflow.router;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.burgas.notesflow.dto.notification.NotificationResponse;
import org.burgas.notesflow.filter.NotificationFilter;
import org.burgas.notesflow.handler.ExceptionHandler;
import org.burgas.notesflow.handler.NotificationHandler;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class NotificationRouter {

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = "/api/v1/notifications",
                    method = RequestMethod.GET,
                    produces = MediaType.APPLICATION_JSON_VALUE,
                    beanClass = NotificationHandler.class,
                    beanMethod = "getNotifications",
                    operation = @Operation(
                            operationId = "getNotifications",
                            summary = "Получить все оповещения (ADMIN)",
                            tags = {"Notifications"},
                            responses = @ApiResponse(
                                    responseCode = "200",
                                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = NotificationResponse.class)))
                            )
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/notifications/by-id",
                    method = RequestMethod.GET,
                    produces = MediaType.APPLICATION_JSON_VALUE,
                    beanClass = NotificationHandler.class,
                    beanMethod = "getNotificationById",
                    operation = @Operation(
                            operationId = "getNotificationById",
                            summary = "Получить оповещение по ID",
                            tags = {"Notifications"},
                            parameters = @Parameter(name = "notificationId", in = ParameterIn.QUERY, required = true, schema = @Schema(type = "string", format = "uuid")),
                            responses = @ApiResponse(
                                    responseCode = "200",
                                    content = @Content(schema = @Schema(implementation = NotificationResponse.class))
                            )
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/notifications/read",
                    method = RequestMethod.PUT,
                    produces = MediaType.APPLICATION_JSON_VALUE,
                    beanClass = NotificationHandler.class,
                    beanMethod = "markAsRead",
                    operation = @Operation(
                            operationId = "markAsRead",
                            summary = "Отметить оповещение как прочитанное",
                            tags = {"Notifications"},
                            parameters = @Parameter(name = "notificationId", in = ParameterIn.QUERY, required = true, schema = @Schema(type = "string", format = "uuid")),
                            responses = @ApiResponse(
                                    responseCode = "200",
                                    content = @Content(schema = @Schema(implementation = NotificationResponse.class))
                            )
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/notifications/read-all",
                    method = RequestMethod.PUT,
                    beanClass = NotificationHandler.class,
                    beanMethod = "markAllAsRead",
                    operation = @Operation(
                            operationId = "markAllAsRead",
                            summary = "Отметить все оповещения пользователя как прочитанные",
                            tags = {"Notifications"},
                            parameters = @Parameter(name = "identityId", in = ParameterIn.QUERY, required = true, schema = @Schema(type = "string", format = "uuid")),
                            responses = @ApiResponse(responseCode = "200", description = "Все оповещения отмечены прочитанными")
                    )
            )
    })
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
