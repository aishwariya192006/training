package com.studentresult.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "settings")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AppSetting {
    @Id @Column(name = "setting_key", length = 100)
    private String settingKey;
    @Column(name = "setting_value")
    private String settingValue;
}
