package com.excusas.api.config;

import com.excusas.service.EmailSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LogEmailSender implements EmailSender {
    private static final Logger LOG = LoggerFactory.getLogger(LogEmailSender.class);

    @Override
    public void enviarEmail(String unEmailDestino, String unEmailOrigen, String unAsunto, String unCuerpo) {
        LOG.info("[EMAIL] De: {} | Para: {} | Asunto: {} | Mensaje: {}", unEmailOrigen, unEmailDestino, unAsunto, unCuerpo);
    }
}
