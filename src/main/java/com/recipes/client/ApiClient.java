package com.recipes.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recipes.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Клиент нашего REST API (ПР6). Все страницы сайта получают и сохраняют данные
 * только через него — веб-контроллеры не обращаются к базе напрямую.
 *
 * Чтобы API знало, кто вошёл на сайт, в каждый запрос передаётся cookie сессии (JSESSIONID)
 * текущего пользователя.
 */
@Component
public class ApiClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public ApiClient(RestClient.Builder builder, ObjectMapper objectMapper,
                     @Value("${app.api.base-url}") String baseUrl) {
        this.objectMapper = objectMapper;
        this.restClient = builder
                .baseUrl(baseUrl)
                .requestInterceptor(ApiClient::forwardSessionCookie)
                .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {
                    throw toApiException(response);
                })
                .build();
    }

    // ---------- GET ----------

    public <T> T get(String path, Class<T> type, Object... uriVars) {
        return restClient.get().uri(path, uriVars).retrieve().body(type);
    }

    /** GET списка. params — query-параметры (пустые и null пропускаются). */
    public <T> List<T> getList(String path, Map<String, ?> params, Class<T[]> arrayType, Object... uriVars) {
        T[] array = restClient.get()
                .uri(builder -> {
                    builder.path(path);
                    params.forEach((name, value) -> {
                        if (value != null && !value.toString().isBlank()) {
                            builder.queryParam(name, value);
                        }
                    });
                    return builder.build(uriVars);
                })
                .retrieve()
                .body(arrayType);
        return array == null ? List.of() : Arrays.asList(array);
    }

    // ---------- POST / PUT / DELETE ----------

    public <T> T post(String path, Object body, Class<T> type, Object... uriVars) {
        return restClient.post().uri(path, uriVars)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(type);
    }

    public void postEmpty(String path, Object... uriVars) {
        restClient.post().uri(path, uriVars).retrieve().toBodilessEntity();
    }

    public <T> T put(String path, Object body, Class<T> type, Object... uriVars) {
        return restClient.put().uri(path, uriVars)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(type);
    }

    public void delete(String path, Object... uriVars) {
        restClient.delete().uri(path, uriVars).retrieve().toBodilessEntity();
    }

    /** Удобное создание карты query-параметров: params("search", s, "categoryId", id). */
    public static Map<String, Object> params(Object... keyValues) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i + 1 < keyValues.length; i += 2) {
            map.put(String.valueOf(keyValues[i]), keyValues[i + 1]);
        }
        return map;
    }

    // ---------- служебное ----------

    /** Передаём в API cookie текущего пользователя, чтобы API видело ту же сессию (и роль). */
    private static ClientHttpResponse forwardSessionCookie(HttpRequest request, byte[] body,
                                                           ClientHttpRequestExecution execution) throws IOException {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            HttpServletRequest current = attributes.getRequest();
            String cookie = current.getHeader(HttpHeaders.COOKIE);
            if (cookie != null) {
                request.getHeaders().add(HttpHeaders.COOKIE, cookie);
            }
        }
        return execution.execute(request, body);
    }

    /** Ответ API с кодом 4xx/5xx превращаем в ApiException с понятным сообщением. */
    private ApiException toApiException(ClientHttpResponse response) throws IOException {
        int status = response.getStatusCode().value();
        ApiError error = null;
        try {
            byte[] bytes = response.getBody().readAllBytes();
            if (bytes.length > 0) {
                error = objectMapper.readValue(bytes, ApiError.class);
            }
        } catch (Exception ignored) {
            // тело не JSON — сообщение сформируем ниже
        }
        if (error == null || error.getMessage() == null) {
            error = new ApiError();
            error.setStatus(status);
            error.setMessage("Ошибка при обращении к API (код " + status + ")");
        }
        return new ApiException(status, error);
    }
}
