package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "user_status")
public class UserStatus {
    @Id
    @Column(name = "status_id")
    private Integer id;

    @NotNull
    @Column(name = "status_name", length = 50)
    private String statusName;

    @Override
    public String toString() {
        return statusName;
    }
}