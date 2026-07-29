package com.weatheradvisor.agent.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdvisoryResponse {
    private String cityName;
    private List<String> recommendations;
    private List<String> alerts;
    private String source; // "AI Engine" or "Rule Engine Fallback"
}
