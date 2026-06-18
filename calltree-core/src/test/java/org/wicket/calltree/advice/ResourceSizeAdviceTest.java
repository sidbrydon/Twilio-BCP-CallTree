package org.wicket.calltree.advice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ResourceSizeAdviceTest {

    private ResourceSizeAdvice advice;
    private ServerHttpRequest request;
    private ServerHttpResponse response;
    private HttpHeaders headers;

    @BeforeEach
    void setUp() {
        advice = new ResourceSizeAdvice();
        request = mock(ServerHttpRequest.class);
        response = mock(ServerHttpResponse.class);
        headers = new HttpHeaders();
        when(response.getHeaders()).thenReturn(headers);
    }

    @Test
    void supports_collectionReturnType_returnsTrue() throws NoSuchMethodException {
        Method method = TestController.class.getMethod("getList");
        MethodParameter param = new MethodParameter(method, -1);

        boolean result = advice.supports(param, MappingJackson2HttpMessageConverter.class);

        assertThat(result).isTrue();
    }

    @Test
    void supports_nonCollectionReturnType_returnsFalse() throws NoSuchMethodException {
        Method method = TestController.class.getMethod("getString");
        MethodParameter param = new MethodParameter(method, -1);

        boolean result = advice.supports(param, MappingJackson2HttpMessageConverter.class);

        assertThat(result).isFalse();
    }

    @Test
    void beforeBodyWrite_setsXTotalCountHeader() throws NoSuchMethodException {
        List<String> body = new ArrayList<>();
        body.add("item1");
        body.add("item2");
        body.add("item3");

        Method method = TestController.class.getMethod("getList");
        MethodParameter param = new MethodParameter(method, -1);

        Collection<?> result = advice.beforeBodyWrite(
                body, param, MediaType.APPLICATION_JSON,
                MappingJackson2HttpMessageConverter.class, request, response
        );

        assertThat(result).hasSize(3);
        assertThat(headers.getFirst("X-Total-Count")).isEqualTo("3");
    }

    @Test
    void beforeBodyWrite_emptyCollection_setsZeroCount() throws NoSuchMethodException {
        List<String> body = new ArrayList<>();

        Method method = TestController.class.getMethod("getList");
        MethodParameter param = new MethodParameter(method, -1);

        Collection<?> result = advice.beforeBodyWrite(
                body, param, MediaType.APPLICATION_JSON,
                MappingJackson2HttpMessageConverter.class, request, response
        );

        assertThat(result).isEmpty();
        assertThat(headers.getFirst("X-Total-Count")).isEqualTo("0");
    }

    static class TestController {
        public List<String> getList() { return null; }
        public String getString() { return null; }
    }
}
