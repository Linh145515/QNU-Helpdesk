package com.qnu.helpdesk.repository;

import com.qnu.helpdesk.entity.RequestLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RequestLogRepository extends JpaRepository<RequestLog, Long> {

    List<RequestLog> findByRequest_IdOrderByCreatedAtAsc(Long requestId);
}
