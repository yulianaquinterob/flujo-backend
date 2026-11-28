package com.flujo.planner.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(nullable = false, length = 50)
    private String title;

    @Column( nullable = false ,length = 500)
    private String description;

    @Column(nullable = false)
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskStatus status;

    @Column(name = "assignee_name", nullable = false,length = 100)
    private String assigneeName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", referencedColumnName = "id_user", nullable = false)
    private AppUser owner;

    public Task(String title, String description, LocalDate date, TaskStatus status, String assigneeName, AppUser owner) {
        this.title = title;
        this.description = description;
        this.date = date;
        this.status = status;
        this.assigneeName = assigneeName;
        this.owner = owner;
    }
}
