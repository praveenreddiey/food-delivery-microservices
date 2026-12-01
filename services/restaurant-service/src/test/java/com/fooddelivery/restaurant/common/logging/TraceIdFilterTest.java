package com.fooddelivery.restaurant.common.logging;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class TraceIdFilterTest {

    private final TraceIdFilter filter = new TraceIdFilter();

    @Test
    void reusesASafeTraceIdFromTheCaller() throws Exception {
        assertThat(traceIdReturnedFor("abc-123")).isEqualTo("abc-123");
    }

    @Test
    void replacesATraceIdThatCouldForgeLogLines() throws Exception {
        String forged = "abc\nERROR something fake";

        assertThat(traceIdReturnedFor(forged)).isNotBlank().doesNotContain("fake");
    }

    private String traceIdReturnedFor(String incoming) throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(TraceIdFilter.HEADER, incoming);
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain());
        return response.getHeader(TraceIdFilter.HEADER);
    }
}
