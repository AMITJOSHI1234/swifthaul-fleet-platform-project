package com.swifthaul.trip.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.*;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.Components;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI tripServiceOpenAPI() {

        ObjectSchema problemDetailSchema = (ObjectSchema) new ObjectSchema()
                .addProperty("type", new StringSchema()
                        .description("URI identifying the problem type"))
                .addProperty("title", new StringSchema()
                        .description("Short description of the error"))
                .addProperty("status", new Schema<Integer>()
                        .type("integer")
                        .description("HTTP status code"))
                .addProperty("detail", new StringSchema()
                        .description("Detailed explanation of the error"))
                .addProperty("instance", new StringSchema()
                        .description("URI identifying the specific occurrence"));


        return new OpenAPI()
                .info(new Info()
                .title("SwiftHaul Trip Service API")
                .description("REST API documentation for SwiftHaul Fleet and Trip Management")
                .version("1.0.0"))
                .components(new Components()
                        .addSchemas("ProblemDetail", problemDetailSchema));
    }

    @Bean
    public OperationCustomizer requestHeaderCustomizer() {
        return ((operation, handlerMethod) -> {

            operation.addParametersItem(
                    new Parameter()
                            .name("x-request-id")
                            .in("header")
                            .description("Optional unique ID used to track the request")
                            .required(false)
                            .schema(new StringSchema())
            );

            ApiResponses responses = operation.getResponses();

            if(responses == null){
                responses = new ApiResponses();
                operation.setResponses(responses);
            }

            String[] errorCodes = {"400","404","409","500"};

            for(String code: errorCodes){
                if(!responses.containsKey(code)){
                    responses.addApiResponse(
                            code,
                            new ApiResponse()
                                    .description("Error response")
                                    .content(
                                            new Content().addMediaType(
                                                    "application/problem+json",
                                                    new MediaType().schema(
                                                            new Schema<>()
                                                                    .$ref("#/components/schemas/ProblemDetail")
                                                    )
                                            )
                                    )
                    );
                }
            }

            return operation;
        });
    }
}
