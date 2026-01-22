package com.voting.session.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "voting_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VotingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agenda_id", nullable = false)
    private Agenda agenda;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private SessionStatus status = SessionStatus.OPEN;

    @OneToMany(mappedBy = "votingSession", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Vote> votes = new ArrayList<>();

    @Column(name = "result_sent", nullable = false)
    @Builder.Default
    private Boolean resultSent = false;

    @PrePersist
    protected void onCreate() {
        if (startTime == null) {
            startTime = LocalDateTime.now();
        }
        if (durationMinutes == null) {
            durationMinutes = 1;
        }
        if (endTime == null) {
            endTime = startTime.plusMinutes(durationMinutes);
        }
    }

    public boolean isOpen() {
        return status == SessionStatus.OPEN && LocalDateTime.now().isBefore(endTime);
    }

    public boolean isClosed() {
        return status == SessionStatus.CLOSED || LocalDateTime.now().isAfter(endTime);
    }

    public enum SessionStatus {
        OPEN,
        CLOSED
    }
}
