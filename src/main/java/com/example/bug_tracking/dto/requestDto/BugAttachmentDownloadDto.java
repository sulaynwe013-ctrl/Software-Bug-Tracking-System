package com.example.bug_tracking.dto.requestDto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BugAttachmentDownloadDto {

    private String fileName;

    private String contentType;

    private byte[] fileContent;
}