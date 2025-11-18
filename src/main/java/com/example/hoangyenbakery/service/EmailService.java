package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.dto.response.ServiceResult;

public interface EmailService {

    ServiceResult<?> sendEmailCommon(String toEmail, String subject, String content);
}
