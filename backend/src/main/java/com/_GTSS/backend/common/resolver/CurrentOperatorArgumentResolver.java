package com._GTSS.backend.common.resolver;

import com._GTSS.backend.common.annotation.CurrentOperator;
import com._GTSS.backend.entity.Operator;
import com._GTSS.backend.exception.UnauthorizedException;
import com._GTSS.backend.repository.OperatorRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Component
@AllArgsConstructor
public class CurrentOperatorArgumentResolver
        implements HandlerMethodArgumentResolver {

    private final OperatorRepository operatorRepository;

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentOperator.class)
                && Operator.class.isAssignableFrom(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(
            MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest,
            WebDataBinderFactory binderFactory) {

        HttpServletRequest request =
                webRequest.getNativeRequest(HttpServletRequest.class);

        if (request == null) {
            throw new UnauthorizedException("Organization header is required");
        }

        String organization = request.getHeader("organization");

        if (organization == null || organization.isBlank()) {
            throw new UnauthorizedException("Organization header is required");
        }

        return operatorRepository.findByCode(organization.trim().toLowerCase())
                .orElseThrow(() ->
                        new UnauthorizedException("Unknown organization"));
    }
}