package com.xxmserver.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDetailVO {
    private Integer userCount;
    private Integer wallpaperCount;
    private Integer scoreCount;
    private Integer downloadCount;
    private LocalDate updateDate;
}
