package com.sqnu.server.system.repository;

import com.sqnu.server.system.entity.SysAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 审计日志 Repository
 *
 * @author 商丘市智能农田管理系统
 */
@Repository
public interface SysAuditLogRepository extends JpaRepository<SysAuditLog, Long>, JpaSpecificationExecutor<SysAuditLog> {

    List<SysAuditLog> findByUserIdOrderByCreateTimeDesc(Long userId);

    List<SysAuditLog> findByOperationOrderByCreateTimeDesc(String operation);

    List<SysAuditLog> findByModuleOrderByCreateTimeDesc(String module);
}
