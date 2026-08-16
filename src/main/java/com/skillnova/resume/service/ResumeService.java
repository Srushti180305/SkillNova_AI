package com.skillnova.resume.service;

import com.skillnova.auth.entity.User;
import com.skillnova.auth.repository.UserRepository;
import com.skillnova.resume.dto.ResumeResponse;
import com.skillnova.resume.entity.Resume;
import com.skillnova.resume.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;

    // upload folder path
    private static final String UPLOAD_DIR = "uploads/resumes/";

    public ResumeResponse uploadResume(
            MultipartFile file,
            String email) throws IOException {

        // Step 1 - validate file is PDF
        if (!file.getContentType().equals("application/pdf")) {
            throw new RuntimeException("Only PDF files allowed");
        }

        // Step 2 - find user by email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new RuntimeException("User not found"));

        // Step 3 - create upload directory if not exists
        Files.createDirectories(Paths.get(UPLOAD_DIR));

        // Step 4 - create unique file name
        // System.currentTimeMillis() adds timestamp
        // so two files with same name don't overwrite
        String fileName = System.currentTimeMillis()
                + "_" + file.getOriginalFilename();

        // Step 5 - save file to local folder
        Path filePath = Paths.get(UPLOAD_DIR + fileName);
        Files.write(filePath, file.getBytes());

        // Step 6 - extract text from PDF using PDFBox
        String extractedText = extractTextFromPdf(file);

        // Step 7 - build Resume entity and save to DB
        Resume resume = Resume.builder()
                .user(user)
                .fileName(fileName)
                .filePath(filePath.toString())
                .fileSize(file.getSize())
                .extractedText(extractedText)
                .build();

        resumeRepository.save(resume);

        // Step 8 - return response
        return mapToResponse(resume);
    }

    public List<ResumeResponse> getResumesByUser(String email) {

        // Step 1 - find user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new RuntimeException("User not found"));

        // Step 2 - find all resumes by user
        List<Resume> resumes = resumeRepository.findByUser(user);

        // Step 3 - convert to response list
        return resumes.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Helper method - extract text from PDF
    private String extractTextFromPdf(
            MultipartFile file) throws IOException {
        PDDocument document = PDDocument.load(
                file.getInputStream());
        PDFTextStripper stripper = new PDFTextStripper();
        String text = stripper.getText(document);
        document.close();
        return text;
    }

    // Helper method - convert Resume entity to ResumeResponse
    private ResumeResponse mapToResponse(Resume resume) {
        return ResumeResponse.builder()
                .id(resume.getId())
                .fileName(resume.getFileName())
                .filePath(resume.getFilePath())
                .fileSize(resume.getFileSize())
                .extractedText(resume.getExtractedText())
                .uploadedAt(resume.getUploadedAt())
                .build();
    }
}