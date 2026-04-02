package com.imperialfleet.auditor.domain.port;

import com.imperialfleet.auditor.domain.event.AuditEvent;

public interface AuditLogPort {

    void log(AuditEvent event);
}
