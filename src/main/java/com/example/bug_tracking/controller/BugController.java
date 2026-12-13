package com.example.bug_tracking.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bug_tracking.dto.requestDto.BugRequestDto;
import com.example.bug_tracking.dto.requestDto.BugStatusRequestDto;
import com.example.bug_tracking.dto.responseDto.BugResponseDto;
import com.example.bug_tracking.enums.BugStatus;
import com.example.bug_tracking.service.BugService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = {
        "http://127.0.0.1:5500",
        "http://localhost:5500"
})
@RestController
@RequestMapping("/api/bugs")
@RequiredArgsConstructor
public class BugController {

    private final BugService bugService;

    // CREATE BUG
    @PostMapping
    public ResponseEntity<BugResponseDto> createBug(
            @Valid @RequestBody BugRequestDto request) {

        BugResponseDto response = bugService.createBug(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET ALL BUGS
    @GetMapping
    public ResponseEntity<List<BugResponseDto>> getAllBugs() {

        return ResponseEntity.ok(bugService.getAllBugs());
    }

    // GET BUG BY ID
    @GetMapping("/{id}")
    public ResponseEntity<BugResponseDto> getBugById(
            @PathVariable Long id) {

        return ResponseEntity.ok(bugService.getBugById(id));
    }

    // GET BUGS BY PROJECT ID
    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<BugResponseDto>> getBugsByProjectId(
            @PathVariable Long projectId) {

        return ResponseEntity.ok(
                bugService.getBugsByProjectId(projectId));
    }

    // GET BUGS BY PROJECT AND STATUS
    @GetMapping("/project/{projectId}/status/{status}")
    public ResponseEntity<List<BugResponseDto>> getBugsByProjectAndStatus(
            @PathVariable Long projectId,
            @PathVariable BugStatus status) {

        return ResponseEntity.ok(
                bugService.getBugsByProjectAndStatus(projectId, status));
    }

    // UPDATE BUG
    @PutMapping("/{id}")
    public ResponseEntity<BugResponseDto> updateBug(
            @PathVariable Long id,
            @Valid @RequestBody BugRequestDto request) {

        return ResponseEntity.ok(
                bugService.updateBug(id, request));
    }

    // UPDATE BUG STATUS
    @PatchMapping("/{id}/status")
    public ResponseEntity<BugResponseDto> updateBugStatus(
            @PathVariable Long id,
            @Valid @RequestBody BugStatusRequestDto request) {

        return ResponseEntity.ok(
                bugService.updateBugStatus(id, request));
    }

    // SOFT DELETE BUG
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBug(
            @PathVariable Long id) {

        bugService.deleteBug(id);

        return ResponseEntity.noContent().build();
    }
}