package com.backend.tl1system_fwf_logistics_spring.interceptor;

import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;
import java.util.TimeZone;

@Component
public class GeneralInterceptor implements HandlerInterceptor {
    private MsgLocaleUtil msgLocaleUtil;
    private AppUtil appUtil;
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }

    private boolean isVersionOutdated(String clientVersion, String minVersion) {
        return compareVersions(clientVersion, minVersion) < 0;
    }

    private int compareVersions(String v1, String v2) {

        String[] parts1 = v1.split("\\.");
        String[] parts2 = v2.split("\\.");

        for (int i = 0; i < Math.max(parts1.length, parts2.length); i++) {

            if (!appUtil.isNumber(parts1[i])){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "APP_VERSION_INVALID");
            }

            int num1 = i < parts1.length ? Integer.parseInt(parts1[i]) : 0;
            int num2 = i < parts2.length ? Integer.parseInt(parts2[i]) : 0;
            if (num1 != num2) return num1 - num2;
        }

        return 0;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        String timezone = request.getHeader("Timezone");
        String appVersion = Strings.isNotBlank(request.getHeader("App-Version")) ? request.getHeader("App-Version") : null;
        String MIN_SUPPORTED_VERSION = "1.0.0";

        // CHECK APP VERSION
        if (Strings.isBlank(appVersion)){
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(request, "APP_VERSION_REQUIRED");
        }
        if (!errStatus && isVersionOutdated(appVersion, MIN_SUPPORTED_VERSION)){
            errStatus = true;
            errCode = HttpStatus.FORBIDDEN;
            errMessage = msgLocaleUtil.setMessage(request, "APP_VERSION_OUTDATED");
        }

        // CHECK TIMEZONE VALID
        if (!errStatus && Strings.isNotBlank(timezone) && !Set.of(TimeZone.getAvailableIDs()).contains(timezone)){
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(request, "TIMEZONE_INVALID");
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }

        return true;
    }
}
