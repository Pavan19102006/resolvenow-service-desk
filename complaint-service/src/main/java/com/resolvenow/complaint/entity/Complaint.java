package com.resolvenow.complaint.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * JPA entity representing a customer complaint.
 * Enhanced with SLA deadline tracking, Urgency AI scoring, and Escalation flags.
 */
@Entity
@Table(name = "complaints")
public class Complaint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false)
    private String status = "OPEN";

    @Column(nullable = false)
    private String priority = "MEDIUM";

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "sla_deadline")
    private LocalDateTime slaDeadline;

    @Column(name = "urgency_score")
    private Integer urgencyScore = 5;

    @Column(name = "is_escalated")
    private Boolean escalated = false;

    @Column(name = "escalation_reason")
    private String escalationReason;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Sets the createdAt, updatedAt, SLA deadline, and urgency score before initial persistence.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();

        // Calculate SLA deadline based on priority if not already set
        if (this.slaDeadline == null) {
            String p = this.priority != null ? this.priority.toUpperCase() : "MEDIUM";
            this.slaDeadline = switch (p) {
                case "CRITICAL" -> this.createdAt.plusHours(2);
                case "HIGH" -> this.createdAt.plusHours(4);
                case "MEDIUM" -> this.createdAt.plusHours(24);
                default -> this.createdAt.plusHours(48);
            };
        }

        // Urgency NLP Keyword Heuristic
        if (this.urgencyScore == null || this.urgencyScore == 5) {
            int score = 5;
            String text = ((this.title != null ? this.title : "") + " " + (this.description != null ? this.description : "")).toLowerCase();
            if (text.contains("outage") || text.contains("fatal") || text.contains("emergency") || text.contains("crash") || text.contains("down")) {
                score = 10;
            } else if (text.contains("urgent") || text.contains("critical") || text.contains("fail") || text.contains("payment") || text.contains("breach")) {
                score = 8;
            } else if (text.contains("slow") || text.contains("bug") || text.contains("issue") || text.contains("error")) {
                score = 6;
            }
            this.urgencyScore = score;
        }
    }

    /**
     * Updates the updatedAt timestamp before each update.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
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

    public LocalDateTime getSlaDeadline() {
        return slaDeadline;
    }

    public void setSlaDeadline(LocalDateTime slaDeadline) {
        this.slaDeadline = slaDeadline;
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
}
