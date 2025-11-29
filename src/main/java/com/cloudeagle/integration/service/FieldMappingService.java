package com.cloudeagle.integration.service;

import com.cloudeagle.integration.model.entity.ApiEndpoint;
import com.cloudeagle.integration.model.entity.FieldMapping;
import com.cloudeagle.integration.repository.FieldMappingRepository;
import com.cloudeagle.integration.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class FieldMappingService {

    private final FieldMappingRepository fieldMappingRepository;
    private final JsonUtils jsonUtils;

    // Transform external API data using field mappings from DB
    public Map<String, Object> transformData(ApiEndpoint endpoint, Map<String, Object> externalData) {
        List<FieldMapping> mappings = fieldMappingRepository.findByEndpointOrderByIdAsc(endpoint);
        
        Map<String, Object> result = new HashMap<>();
        
        for (FieldMapping mapping : mappings) {
            Object value = jsonUtils.extractValue(externalData, mapping.getSourceField());
            
            if (value == null && mapping.getRequired()) {
                log.warn("Required field {} missing", mapping.getSourceField());
                continue;
            }
            
            if (value != null) {
                Object transformed = applyTransformation(value, mapping);
                result.put(mapping.getTargetField(), transformed);
            }
        }
        
        // Keep raw data for reference
        result.put("rawData", externalData);
        
        return result;
    }

    private Object applyTransformation(Object value, FieldMapping mapping) {
        if (value == null) return null;

        try {
            return switch (mapping.getDataType()) {
                case STRING -> value.toString();
                case INTEGER -> value instanceof Number 
                    ? ((Number) value).intValue() 
                    : Integer.parseInt(value.toString());
                case LONG -> value instanceof Number 
                    ? ((Number) value).longValue() 
                    : Long.parseLong(value.toString());
                case DOUBLE -> value instanceof Number 
                    ? ((Number) value).doubleValue() 
                    : Double.parseDouble(value.toString());
                case BOOLEAN -> value instanceof Boolean 
                    ? (Boolean) value 
                    : Boolean.parseBoolean(value.toString());
                case DATETIME, DATE -> parseDateTime(value.toString());
                default -> value;
            };
        } catch (Exception e) {
            log.error("Error transforming {}: {}", mapping.getTargetField(), value, e);
            return value; // fallback to original
        }
    }

    private LocalDateTime parseDateTime(String dateString) {
        try {
            return LocalDateTime.parse(dateString, DateTimeFormatter.ISO_DATE_TIME);
        } catch (Exception e) {
            log.warn("Can't parse datetime: {}", dateString);
            return null;
        }
    }

    public List<FieldMapping> getFieldMappings(ApiEndpoint endpoint) {
        return fieldMappingRepository.findByEndpointOrderByIdAsc(endpoint);
    }
}
