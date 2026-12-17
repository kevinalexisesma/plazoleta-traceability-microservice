package com.pragma.plazoleta.traceability.api.router;

import com.pragma.plazoleta.traceability.api.config.OpenApiConfig;
import com.pragma.plazoleta.traceability.api.dto.OrderEfficiencyResponse;
import com.pragma.plazoleta.traceability.api.dto.OrderTraceResponse;
import com.pragma.plazoleta.traceability.api.error.GlobalErrorHandler;
import com.pragma.plazoleta.traceability.api.handler.OrderTraceHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class OrderTraceRouterRest {

    public static final String TRACES_PATH = "/api/v1/traces";
    public static final String EFFICIENCY_PATH = TRACES_PATH + "/efficiency";
    public static final String ORDER_ID_PARAMETER = "orderId";
    public static final String RESTAURANT_ID_PARAMETER = "restaurantId";

    private static final String TRACES_TAG = "Traces";

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = TRACES_PATH,
                    method = RequestMethod.GET,
                    operation = @Operation(
                            operationId = "listOrderTraces",
                            summary = "List the status changes of an order, oldest first",
                            tags = TRACES_TAG,
                            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME),
                            parameters = @Parameter(
                                    name = ORDER_ID_PARAMETER,
                                    in = ParameterIn.QUERY,
                                    required = true,
                                    description = "Order id",
                                    schema = @Schema(type = "integer", format = "int64")
                            ),
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Status changes of the order in chronological order, "
                                                    + "empty when there are none",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    array = @ArraySchema(
                                                            schema = @Schema(implementation = OrderTraceResponse.class)
                                                    )
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Missing or non-numeric order id",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "401",
                                            description = "Missing, invalid or expired access token",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "403",
                                            description = "The caller is not a client",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "500",
                                            description = "Unexpected error",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "503",
                                            description = "The traceability storage is not available",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    )
                            }
                    )
            ),
            @RouterOperation(
                    path = EFFICIENCY_PATH,
                    method = RequestMethod.GET,
                    operation = @Operation(
                            operationId = "getOrderEfficiency",
                            summary = "Show how long each delivered order of a restaurant took and rank the "
                                    + "employees by their average time",
                            tags = TRACES_TAG,
                            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME),
                            parameters = @Parameter(
                                    name = RESTAURANT_ID_PARAMETER,
                                    in = ParameterIn.QUERY,
                                    required = true,
                                    description = "Restaurant id",
                                    schema = @Schema(type = "integer", format = "int64")
                            ),
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Delivered orders from the slowest to the fastest and "
                                                    + "employees from the lowest to the highest average time",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = OrderEfficiencyResponse.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Missing or non-numeric restaurant id",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "401",
                                            description = "Missing, invalid or expired access token",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "403",
                                            description = "The caller is not an owner",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "500",
                                            description = "Unexpected error",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "503",
                                            description = "The traceability storage is not available",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    )
                            }
                    )
            )
    })
    public RouterFunction<ServerResponse> orderTraceRoutes(OrderTraceHandler orderTraceHandler,
                                                           GlobalErrorHandler globalErrorHandler) {
        return route()
                .GET(TRACES_PATH, orderTraceHandler::listOrderTraces)
                .GET(EFFICIENCY_PATH, orderTraceHandler::getOrderEfficiency)
                .onError(Exception.class, globalErrorHandler::handle)
                .build();
    }
}
