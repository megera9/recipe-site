package com.recipes.web;

import com.recipes.client.ApiException;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice(basePackages = "com.recipes.web")
public class WebExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(WebExceptionHandler.class);

    @ExceptionHandler(ApiException.class)
    public ModelAndView handleApi(ApiException ex, HttpServletResponse response) {
        if (ex.getStatus() == 401) {
            return new ModelAndView("redirect:/login");
        }
        response.setStatus(ex.getStatus());
        if (ex.getStatus() == 403) {
            ModelAndView mav = new ModelAndView("access-denied");
            mav.addObject("message", ex.getMessage());
            return mav;
        }
        return errorPage(ex.getStatus(), ex.getMessage());
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ModelAndView handleApiUnavailable(ResourceAccessException ex, HttpServletResponse response) {
        log.error("API недоступно", ex);
        response.setStatus(503);
        return errorPage(503, "Не удалось связаться с API. Проверьте настройку app.api.base-url.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ModelAndView handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletResponse response) {
        response.setStatus(400);
        return errorPage(400, "Некорректный адрес страницы: параметр «" + ex.getName() + "» имеет неверный формат");
    }

    private ModelAndView errorPage(int status, String message) {
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("status", status);
        mav.addObject("error", status == 404 ? "Не найдено" : "Ошибка");
        mav.addObject("message", message);
        return mav;
    }
}
