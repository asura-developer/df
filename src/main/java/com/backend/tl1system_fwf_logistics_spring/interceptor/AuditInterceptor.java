package com.backend.tl1system_fwf_logistics_spring.interceptor;

import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.JsonUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.util.Strings;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Component
public class AuditInterceptor implements HandlerInterceptor {

    private JsonUtil jsonUtil;
    private AppUtil appUtil;

    @Autowired
    public void setJsonUtil(JsonUtil jsonUtil) {
        this.jsonUtil = jsonUtil;
    }
    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }

    @Value("${log-request-file-path}")
    private String logRequestFilePath;


    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        String body = IOUtils.toString(request.getInputStream(), StandardCharsets.UTF_8);

        JSONObject jsonObj = new JSONObject(Strings.isNotBlank(body) ? body : "{}");

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("remoteIp", request.getRemoteAddr());
        data.put("endPoint", request.getRequestURI());
        data.put("method", request.getMethod());
        data.put("bodyRequest", jsonUtil.toMap(jsonObj));
        data.put("requestAt", LocalDateTime.now());


        jsonUtil.replaceJsonNullWithJavaNull(data);

        String directoryPath = logRequestFilePath + "/" + String.format("%04d", LocalDate.now().getYear()) + "/" + String.format("%02d", LocalDate.now().getMonthValue()) + "/" + String.format("%02d", LocalDate.now().getDayOfMonth());
        String fileName = "log_" + String.format("%04d", LocalDate.now().getYear()) + String.format("%02d", LocalDate.now().getMonthValue()) + String.format("%02d", LocalDate.now().getDayOfMonth()) + ".ser";
        File directory = new File(directoryPath);
        String fileDirectory = directory + "/" + fileName;

        if (!directory.exists()) {
            directory.mkdirs();
        }

        File file = new File(directory, fileName);

        List<Object> dataList = new ArrayList<>();

        if (!file.exists()) {

            dataList.add(data);

            serializeEncrypt(dataList, fileDirectory);

        } else {

            dataList = deserializeDecrypt(fileDirectory);
            dataList.add(data);
            serializeEncrypt(dataList, fileDirectory);

        }

        return true;

    }

    private void serializeEncrypt(List<Object> data, String fileName) {

        try (FileOutputStream fileOut = new FileOutputStream(fileName);
             ObjectOutputStream objectOut = new ObjectOutputStream(fileOut)) {

            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.registerModule(new JavaTimeModule());
            objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            objectMapper.configure(com.fasterxml.jackson.databind.SerializationFeature.FAIL_ON_EMPTY_BEANS, false);

            objectOut.writeObject(appUtil.aesEncrypt(objectMapper.writeValueAsString(data)));

        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.toString());
        }
    }

    private List<Object> deserializeDecrypt(String fileName) {

        try (FileInputStream fileIn = new FileInputStream(fileName);
             ObjectInputStream objectIn = new ObjectInputStream(fileIn)) {

            String data = appUtil.aesDecrypt(objectIn.readObject().toString());
            ObjectMapper objectMapper = new ObjectMapper();

            return objectMapper.readValue(data, new TypeReference<>() {});

        } catch (IOException | ClassNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.toString());
        }
    }

}
