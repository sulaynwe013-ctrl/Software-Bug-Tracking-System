package com.example.bug_tracking.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bug_tracking.dto.requestDto.LabelRequestDto;
import com.example.bug_tracking.dto.responseDto.LabelResponseDto;
import com.example.bug_tracking.service.LabelService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("api/labels")
@RequiredArgsConstructor

public class LabelController {
    private final LabelService labelService;

    // Create Label
    @PostMapping
    public ResponseEntity<LabelResponseDto> createLabel(
            @Valid @RequestBody LabelRequestDto request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(labelService.createLabel(request));
    }

    // Get All Labels
    @GetMapping
    public ResponseEntity<List<LabelResponseDto>> getAllLabels() {

        return ResponseEntity.ok(labelService.getAllLabels());
    }

    // Get Label By ID
    @GetMapping("/{id}")
    public ResponseEntity<LabelResponseDto> getLabelById(
            @PathVariable Long id) {

        return ResponseEntity.ok(labelService.getLabelById(id));
    }

    // Update Label
    @PutMapping("/{id}")
    public ResponseEntity<LabelResponseDto> updateLabel(
            @PathVariable Long id,
            @Valid @RequestBody LabelRequestDto request) {

        return ResponseEntity.ok(
                labelService.updateLabel(id, request));
    }

    // Delete Label
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLabel(
            @PathVariable Long id) {

        labelService.deleteLabel(id);

        return ResponseEntity.noContent().build();
    }
}
