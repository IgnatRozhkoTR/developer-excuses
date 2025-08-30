package com.epam.conference.excuses.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class NOAASpaceWeatherResponse {
    
    private List<List<Object>> data;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KIndexData {
        private LocalDateTime time;
        private Double kIndex;
        
        public static KIndexData fromArray(List<Object> array) {
            if (array == null || array.size() < 2) {
                return null;
            }
            
            KIndexData data = new KIndexData();
            
            String timeStr = (String) array.get(0);
            data.time = LocalDateTime.parse(timeStr.replace(" ", "T"));
            
            Object kIndexValue = array.get(1);
            if (kIndexValue instanceof Number) {
                data.kIndex = ((Number) kIndexValue).doubleValue();
            }
            
            return data;
        }
    }
}