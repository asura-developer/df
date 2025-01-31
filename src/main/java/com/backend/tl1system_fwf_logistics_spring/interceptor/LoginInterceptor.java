package com.backend.tl1system_fwf_logistics_spring.interceptor;

import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.repository.UserAuthRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.HeaderUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.util.Strings;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    private HeaderUtil headerUtil;
    private UserAuthRepository userAuthRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private AppUtil appUtil;

    @Autowired
    public void setHeaderUtil(HeaderUtil headerUtil) {
        this.headerUtil = headerUtil;
    }
    @Autowired
    public void setUserAuthRepository(UserAuthRepository userAuthRepository) {
        this.userAuthRepository = userAuthRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        Headers headers = headerUtil.initHeader(request);

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        String username = null;

        String body;

        body = IOUtils.toString(request.getInputStream(), StandardCharsets.UTF_8);

        JSONObject jsonObj = new JSONObject(body);
        String strData = jsonObj.has("data") ? appUtil.aesDecrypt(jsonObj.getString("data")) : null;

        if (Strings.isNotBlank(strData)) {

            JSONObject jsonData = new JSONObject(strData);

            if (jsonData.has("username") && Strings.isNotBlank(jsonData.getString("username"))) {

                username = jsonData.getString("username");

            } else {

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USERNAME_REQUIRED");

            }
        }
        else {

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DECODE_ERROR");
        }

        if (!errStatus) {

            UserAuth userAuth = userAuthRepository.findByUsername(username);

            if (userAuth != null) {

                // USER AUTH ACTIVE
                UserAuth userActive = userAuthRepository.findUserAuthActive(username);
                if (!errStatus && userActive == null) {

                    errStatus = true;
                    errCode = HttpStatus.UNAUTHORIZED;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ACCOUNT_IS_DISABLED");

                }
            } else {
                errStatus = true;
                errCode = HttpStatus.UNAUTHORIZED;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "UNAUTHORIZED");
            }

        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }

        return true;

    }
}
