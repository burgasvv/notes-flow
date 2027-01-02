package org.burgas.notesflow.router;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.burgas.notesflow.dto.identity.IdentityRequest;
import org.burgas.notesflow.dto.identity.IdentityResponse;
import org.burgas.notesflow.filter.IdentityFilter;
import org.burgas.notesflow.handler.ExceptionHandler;
import org.burgas.notesflow.handler.IdentityHandler;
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
public class IdentityRouter {

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = "/api/v1/identities",
                    method = RequestMethod.GET,
                    produces = MediaType.APPLICATION_JSON_VALUE,
                    beanClass = IdentityHandler.class,
                    beanMethod = "getIdentities",
                    operation = @Operation(
                            operationId = "getIdentities",
                            summary = "Получить всех пользователей (ADMIN)",
                            tags = {"Identities"},
                            responses = @ApiResponse(
                                    responseCode = "200",
                                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = IdentityResponse.class)))
                            )
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/identities/by-id",
                    method = RequestMethod.GET,
                    produces = MediaType.APPLICATION_JSON_VALUE,
                    beanClass = IdentityHandler.class,
                    beanMethod = "getIdentityById",
                    operation = @Operation(
                            operationId = "getIdentityById",
                            summary = "Получить пользователя по ID",
                            tags = {"Identities"},
                            parameters = @Parameter(name = "identityId", in = ParameterIn.QUERY, required = true, schema = @Schema(type = "string", format = "uuid")),
                            responses = @ApiResponse(
                                    responseCode = "200",
                                    content = @Content(schema = @Schema(implementation = IdentityResponse.class))
                            )
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/identities/create",
                    method = RequestMethod.POST,
                    consumes = MediaType.APPLICATION_JSON_VALUE,
                    produces = MediaType.APPLICATION_JSON_VALUE,
                    beanClass = IdentityHandler.class,
                    beanMethod = "createIdentity",
                    operation = @Operation(
                            operationId = "createIdentity",
                            summary = "Регистрация нового пользователя",
                            tags = {"Identities"},
                            requestBody = @RequestBody(required = true, content = @Content(schema = @Schema(implementation = IdentityRequest.class))),
                            responses = @ApiResponse(
                                    responseCode = "200",
                                    content = @Content(schema = @Schema(implementation = IdentityResponse.class))
                            )
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/identities/update",
                    method = RequestMethod.PUT,
                    consumes = MediaType.APPLICATION_JSON_VALUE,
                    produces = MediaType.APPLICATION_JSON_VALUE,
                    beanClass = IdentityHandler.class,
                    beanMethod = "updateIdentity",
                    operation = @Operation(
                            operationId = "updateIdentity",
                            summary = "Обновить данные пользователя",
                            tags = {"Identities"},
                            requestBody = @RequestBody(required = true, content = @Content(schema = @Schema(implementation = IdentityRequest.class))),
                            responses = @ApiResponse(
                                    responseCode = "200",
                                    content = @Content(schema = @Schema(implementation = IdentityResponse.class))
                            )
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/identities/delete",
                    method = RequestMethod.DELETE,
                    beanClass = IdentityHandler.class,
                    beanMethod = "deleteIdentity",
                    operation = @Operation(
                            operationId = "deleteIdentity",
                            summary = "Удалить пользователя по ID",
                            tags = {"Identities"},
                            parameters = @Parameter(name = "identityId", in = ParameterIn.QUERY, required = true, schema = @Schema(type = "string", format = "uuid")),
                            responses = @ApiResponse(responseCode = "204", description = "Пользователь удалён")
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/identities/change-password",
                    method = RequestMethod.PUT,
                    consumes = MediaType.APPLICATION_JSON_VALUE,
                    beanClass = IdentityHandler.class,
                    beanMethod = "changeIdentityPassword",
                    operation = @Operation(
                            operationId = "changeIdentityPassword",
                            summary = "Изменить пароль пользователя",
                            tags = {"Identities"},
                            requestBody = @RequestBody(required = true, content = @Content(schema = @Schema(implementation = IdentityRequest.class))),
                            responses = @ApiResponse(responseCode = "200", description = "Пароль изменён")
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/identities/change-status",
                    method = RequestMethod.PUT,
                    consumes = MediaType.APPLICATION_JSON_VALUE,
                    beanClass = IdentityHandler.class,
                    beanMethod = "changeIdentityStatus",
                    operation = @Operation(
                            operationId = "changeIdentityStatus",
                            summary = "Изменить статус активности пользователя (ADMIN)",
                            tags = {"Identities"},
                            requestBody = @RequestBody(required = true, content = @Content(schema = @Schema(implementation = IdentityRequest.class))),
                            responses = @ApiResponse(responseCode = "200", description = "Статус изменён")
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/identities/upload-image",
                    method = RequestMethod.POST,
                    consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
                    beanClass = IdentityHandler.class,
                    beanMethod = "uploadIdentityImage",
                    operation = @Operation(
                            operationId = "uploadIdentityImage",
                            summary = "Загрузить аватар пользователя",
                            tags = {"Identities"},
                            parameters = @Parameter(name = "identityId", in = ParameterIn.QUERY, required = true, schema = @Schema(type = "string", format = "uuid")),
                            requestBody = @RequestBody(
                                    required = true,
                                    content = @Content(
                                            mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                                            schema = @Schema(implementation = ImageUploadSchema.class)
                                    )
                            ),
                            responses = @ApiResponse(responseCode = "200", description = "Изображение загружено")
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/identities/remove-image",
                    method = RequestMethod.DELETE,
                    beanClass = IdentityHandler.class,
                    beanMethod = "removeIdentityImage",
                    operation = @Operation(
                            operationId = "removeIdentityImage",
                            summary = "Удалить аватар пользователя",
                            tags = {"Identities"},
                            parameters = @Parameter(name = "identityId", in = ParameterIn.QUERY, required = true, schema = @Schema(type = "string", format = "uuid")),
                            responses = @ApiResponse(responseCode = "200", description = "Изображение удалено")
                    )
            )
    })
    public RouterFunction<ServerResponse> identityRoutes(
            IdentityHandler identityHandler, ExceptionHandler exceptionHandler, IdentityFilter identityFilter
    ) {
        return RouterFunctions.route().path(
                "/api/v1/identities", builder -> builder
                        .filter(identityFilter)
                        .GET("", identityHandler::getIdentities)
                        .GET("/by-id", identityHandler::getIdentityById)
                        .POST("/create", identityHandler::createIdentity)
                        .PUT("/update", identityHandler::updateIdentity)
                        .DELETE("/delete", identityHandler::deleteIdentity)
                        .PUT("/change-password", identityHandler::changeIdentityPassword)
                        .PUT("/change-status", identityHandler::changeIdentityStatus)
                        .POST("/upload-image", identityHandler::uploadIdentityImage)
                        .DELETE("/remove-image", identityHandler::removeIdentityImage)
                        .onError(Throwable.class, exceptionHandler::throwException)
                        .build()
        ).build();
    }

    private static class ImageUploadSchema {
        @Schema(type = "string", format = "binary", description = "Файл изображения")
        public Object image;
    }
}
