package com.example.bug_tracking.service;

import java.util.List;

import com.example.bug_tracking.dto.requestDto.LabelRequestDto;
import com.example.bug_tracking.dto.responseDto.LabelResponseDto;

public interface LabelService {

    LabelResponseDto createLabel(LabelRequestDto request);

    List<LabelResponseDto> getAllLabels();

    LabelResponseDto getLabelById(Long id);

    LabelResponseDto updateLabel(Long id, LabelRequestDto request);

    void deleteLabel(Long id);
}
