package com.idrsys.web.resolver;

import com.idrsys.web.annotation.SearchDtoParam;
import com.idrsys.web.utils.SearchParamParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.MethodParameter;
import org.springframework.util.NumberUtils;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.Objects;

public class SearchArgumentResolver implements HandlerMethodArgumentResolver {
    private Logger log = LoggerFactory.getLogger(SearchArgumentResolver.class);

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(SearchDtoParam.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer, NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {
        SearchDtoParam searchDtoParam = Objects.requireNonNull(parameter.getParameterAnnotation(SearchDtoParam.class));
        Object searchDto = SearchParamParser.parseToSearchDto(webRequest.getParameter(searchDtoParam.name()), parameter.getParameterType());

        return searchDto;
    }
}
