package com.hirehub.dto.analytics;

import java.util.List;

public record ChartDataDto(List<String> labels, List<Number> values) {
}
