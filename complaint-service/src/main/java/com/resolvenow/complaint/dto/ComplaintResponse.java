package com.resolvenow.complaint.dto;

import com.resolvenow.complaint.entity.Complaint;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * DTO for outgoing complaint responses, enriched with real-time SLA metrics.
 */
public class ComplaintResponse {

    private Long id;
    private String title;
    private String description;
    private String status;
    private String priority;
    private Long userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Object assignment;

    // SLA & Escalation fields (Domain-relevant advanced feature)
    private LocalDateTime slaDeadline;
    private Long slaRemainingMinutes;
    private String slaStatus; // "HEALTHY", "WARNING", "BREACHED", "RESOLVED"
    private Integer urgencyScore;
    private Boolean escalated;
    private String escalationReason;

    /**
     * Static factory method to create a ComplaintResponse from a Complaint entity.
     *
     * @param complaint the complaint entity
     * @return a populated ComplaintResponse
     */
    public static ComplaintResponse fromEntity(Complaint complaint) {
        ComplaintResponse response = new ComplaintResponse();
        response.setId(complaint.getId());
        response.setTitle(complaint.getTitle());
        response.setDescription(complaint.getDescription());
        response.setStatus(complaint.getStatus());
        response.setPriority(complaint.getPriority());
        response.setUserId(complaint.getUserId());
        response.setCreatedAt(complaint.getCreatedAt());
        response.setUpdatedAt(complaint.getUpdatedAt());
        response.setSlaDeadline(complaint.getSlaDeadline());
        response.setUrgencyScore(complaint.getUrgencyScore());
        response.setEscalated(complaint.getEscalated() != null && complaint.getEscalated());
        response.setEscalationReason(complaint.getEscalationReason());

        // Compute real-time SLA status and remaining minutes
        if ("RESOLVED".equalsIgnoreCase(complaint.getStatus()) || "CLOSED".equalsIgnoreCase(complaint.getStatus())) {
            response.setSlaStatus("RESOLVED");
            response.setSlaRemainingMinutes(0L);
        } else if (complaint.getSlaDeadline() != null) {
            long remaining = Duration.between(LocalDateTime.now(), complaint.getSlaDeadline()).toMinutes();
            response.setSlaRemainingMinutes(remaining);
            if (remaining < 0) {
                response.setSlaStatus("BREACHED");
            } else if (remaining < 120) {
                response.setSlaStatus("WARNING");
            } else {
                response.setSlaStatus("HEALTHY");
            }
        } else {
            response.setSlaStatus("HEALTHY");
            response.setSlaRemainingMinutes(1440L);
        }

        return response;
    }

    // --- Getters and Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Object getAssignment() {
        return assignment;
    }

    public void setAssignment(Object assignment) {
        this.assignment = assignment;
    }

    public LocalDateTime getSlaDeadline() {
        return slaDeadline;
    }

    public void setSlaDeadline(LocalDateTime slaDeadline) {
        this.slaDeadline = slaDeadline;
    }

    public Long getSlaRemainingMinutes() {
        return slaRemainingMinutes;
    }

    public void setSlaRemainingMinutes(Long slaRemainingMinutes) {
        this.slaRemainingMinutes = slaRemainingMinutes;
    }

    public String getSlaStatus() {
        return slaStatus;
    }

    public void setSlaStatus(String slaStatus) {
        this.slaStatus = slaStatus;
    }

    public Integer getUrgencyScore() {
        return urgencyScore;
    }

    public void setUrgencyScore(Integer urgencyScore) {
        this.urgencyScore = urgencyScore;
    }

    public Boolean getEscalated() {
        return escalated;
    }

    public void setEscalated(Boolean escalated) {
        this.escalated = escalated;
    }

    public String getEscalationReason() {
        return escalationReason;
    }

    public void setEscalationReason(String escalationReason) {
        this.escalationReason = escalationReason;
    }
}
