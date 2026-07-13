package com.sqnu.server.pest.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "t_pest_warning")
public class TPestWarning {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "pest_name", nullable = false, length = 100) private String pestName;
    @Column(name = "warning_level", nullable = false, length = 20) private String warningLevel;
    @Column(name = "warning_scope", length = 50) private String warningScope;
    @Column(name = "scope_code", length = 12) private String scopeCode;
    @Column(name = "title", nullable = false, length = 200) private String title;
    @Lob @Column(name = "content") private String content;
    @Lob @Column(name = "suggestion") private String suggestion;
    @Column(name = "publish_time") private LocalDateTime publishTime;
    @Column(name = "expire_time") private LocalDateTime expireTime;
    @Column(name = "status", length = 20) private String status = "ACTIVE";
    @Column(name = "publish_by") private Long publishBy;
    @Column(name = "create_time") private LocalDateTime createTime;

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getPestName() { return pestName; } public void setPestName(String pestName) { this.pestName = pestName; }
    public String getWarningLevel() { return warningLevel; } public void setWarningLevel(String warningLevel) { this.warningLevel = warningLevel; }
    public String getWarningScope() { return warningScope; } public void setWarningScope(String warningScope) { this.warningScope = warningScope; }
    public String getScopeCode() { return scopeCode; } public void setScopeCode(String scopeCode) { this.scopeCode = scopeCode; }
    public String getTitle() { return title; } public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; } public void setContent(String content) { this.content = content; }
    public String getSuggestion() { return suggestion; } public void setSuggestion(String suggestion) { this.suggestion = suggestion; }
    public LocalDateTime getPublishTime() { return publishTime; } public void setPublishTime(LocalDateTime publishTime) { this.publishTime = publishTime; }
    public LocalDateTime getExpireTime() { return expireTime; } public void setExpireTime(LocalDateTime expireTime) { this.expireTime = expireTime; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public Long getPublishBy() { return publishBy; } public void setPublishBy(Long publishBy) { this.publishBy = publishBy; }
    public LocalDateTime getCreateTime() { return createTime; } public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
