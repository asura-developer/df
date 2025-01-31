package com.backend.tl1system_fwf_logistics_spring.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.util.Strings;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;
import java.util.TimeZone;

@Component
public class GeneralInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        // CHECK TIMEZONE VALID
        String timezone = request.getHeader("Timezone");
        if ( Strings.isNotBlank(timezone) && !Set.of(TimeZone.getAvailableIDs()).contains(timezone)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Timezone invalid");
        }
        return true;
    }
}
